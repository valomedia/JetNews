#!/usr/bin/env python3
# Copyright (c) 2026 valo.media GmbH.
# All rights reserved.

"""Exercise the real shell hook in disposable repositories, without Android.

Run from any directory: python3 scripts/test-docs-hook.py
Only temporary repositories receive commits or Git configuration changes.
"""

import os
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
import time
import unittest


PROJECT = Path(__file__).resolve().parents[1]
HOOK = PROJECT / ".githooks/pre-commit"
GENERATOR = PROJECT / "scripts/generate-api-docs"
INSTALLER = PROJECT / "scripts/install-git-hooks"
GIT = shutil.which("git")
CMP = shutil.which("cmp")
PIN = (
    b"# Keep every byte, not just the version.\n"
    b"distributionUrl=https\\://example.invalid/gradle-9.2.1-bin.zip\n"
    b"distributionSha256Sum=exact-pinned-checksum\n"
    b"networkTimeout=12345\n"
)
FAKE_GENERATOR = """#!/bin/sh
set -eu
[ -z "${GIT_INDEX_FILE+x}" ]
[ -z "${GIT_DIR+x}" ]
[ -z "${GIT_WORK_TREE+x}" ]
[ ! -e local.properties ]
[ ! -e untracked-source.txt ]
[ ! -e intent.txt ]
if [ -n "${DOCS_READY:-}" ]; then
    : > "$DOCS_READY"
    while [ ! -e "$DOCS_CONTINUE" ]; do sleep 0.01; done
fi
rm -rf docs/api
mkdir -p docs/api
cp source.txt "docs/api/${DOCS_FILENAME:-source.md}"
# Neither generator edits nor newly created files outside docs/api may stage.
printf 'generator edit\\n' > unrelated.txt
printf 'generator artifact\\n' > artifact.txt
if grep -q MISSING source.txt; then
    echo 'Missing KDoc in staged source' >&2
    exit 17
fi
if [ -f delete-docs ]; then rm -rf docs/api; fi
"""
FAKE_WRAPPER = """#!/bin/sh
set -eu
[ "$1" = :app:apiDocs ]
[ "$2" = -x ] && [ "$3" = :wrapper ]
cmp gradle/wrapper/gradle-wrapper.properties "$EXPECTED_PIN"
if [ -n "${DOCS_READY:-}" ]; then
    : > "$DOCS_READY"
    while [ ! -e "$DOCS_CONTINUE" ]; do sleep 0.01; done
fi
printf '%s\\n' "$@" > "$DOCS_ARGUMENTS"
printf '%s|%s\\n' "${ANDROID_HOME:-}" "${ANDROID_SDK_ROOT:-}" > "$SDK_ARGUMENTS"
mkdir -p docs/api
cp source.txt docs/api/source.md
exit "${GRADLE_DOCS_EXIT:-0}"
"""


class DocsHookTests(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory(prefix="jetnews hook tests ")
        self.addCleanup(self.temporary.cleanup)
        self.base = Path(self.temporary.name)
        self.repo = self.base / "repository with spaces"
        self.repo.mkdir()
        self.tmp = self.base / "temporary trees"
        self.tmp.mkdir()
        self.bin = self.base / "bin"
        self.bin.mkdir()
        self.env = {
            key: value
            for key, value in os.environ.items()
            if not key.startswith(("GIT_", "DOCS_", "ANDROID_"))
        }
        self.env.update(
            GIT_CONFIG_NOSYSTEM="1",
            GIT_CONFIG_GLOBAL=os.devnull,
            GIT_TERMINAL_PROMPT="0",
            LC_ALL="C",
            TMPDIR=str(self.tmp),
            ANDROID_HOME=str(self.base / "fake SDK"),
            PATH=str(self.bin) + os.pathsep + os.environ.get("PATH", os.defpath),
        )
        self.git("init", "--quiet")
        self.git("config", "user.name", "Docs hook test")
        self.git("config", "user.email", "docs-hook@example.invalid")
        self.git("config", "commit.gpgSign", "false")
        self.git("config", "core.autocrlf", "false")
        self.git("config", "core.fileMode", "true")
        self.copy(HOOK, ".githooks/pre-commit")
        self.copy(INSTALLER, "scripts/install-git-hooks")
        self.copy(PROJECT / ".gitattributes", ".gitattributes")
        self.write("scripts/generate-api-docs", FAKE_GENERATOR, executable=True)
        self.write("source.txt", "staged source\n")
        self.write("unrelated.txt", "original unrelated\n")
        self.write(
            ".gitignore",
            "/gradlew\n/gradlew.bat\n/gradle/wrapper/*.jar\n"
            "/local.properties\n/docs/api/*.ignored\n",
        )
        self.git("add", ".")
        self.index = self.repo / ".git/index"

    def run_command(self, args, *, check=True, env=None, cwd=None):
        result = subprocess.run(
            [str(arg) for arg in args],
            cwd=cwd or self.repo,
            env=env or self.env,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            timeout=20,
        )
        if check and result.returncode:
            self.fail(
                f"Command failed ({result.returncode}): {args}\n"
                f"stdout: {result.stdout.decode(errors='replace')}\n"
                f"stderr: {result.stderr.decode(errors='replace')}"
            )
        return result

    def git(self, *args, **kwargs):
        return self.run_command([GIT, *args], **kwargs)

    def write(self, relative, content, *, executable=False):
        path = self.repo / relative
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(content.encode() if isinstance(content, str) else content)
        if executable:
            path.chmod(0o755)
        return path

    def copy(self, source, relative):
        destination = self.repo / relative
        destination.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(source, destination)
        return destination

    def hook(self, **kwargs):
        return self.run_command([self.repo / ".githooks/pre-commit"], **kwargs)

    def install(self, **kwargs):
        return self.run_command([self.repo / "scripts/install-git-hooks"], **kwargs)

    def baseline(self):
        self.git("-c", "core.hooksPath=/dev/null", "commit", "--quiet", "-m", "fixture")

    def staged(self, path, **kwargs):
        return self.git("show", ":" + path, **kwargs).stdout

    def assert_no_temporary_files(self):
        self.assertEqual(list(self.tmp.iterdir()), [])
        self.assertFalse(Path(str(self.index) + ".lock").exists())

    def assert_absent_from_index(self, path, **kwargs):
        self.assertNotEqual(self.git("show", ":" + path, check=False, **kwargs).returncode, 0)

    def start_paused_hook(self, *, env=None):
        return self.start_paused_command([self.repo / ".githooks/pre-commit"], env=env)

    def start_paused_command(self, args, *, env=None):
        ready = self.base / "generator ready"
        proceed = self.base / "generator continue"
        # A test can use multiple barriers sequentially.
        ready.unlink(missing_ok=True)
        proceed.unlink(missing_ok=True)
        paused_env = dict(env or self.env, DOCS_READY=str(ready), DOCS_CONTINUE=str(proceed))
        process = subprocess.Popen(
            [str(arg) for arg in args],
            cwd=self.repo,
            env=paused_env,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
        )

        def stop():
            proceed.touch()
            if process.poll() is None:
                process.communicate(timeout=10)

        self.addCleanup(stop)
        self.wait_for(ready, process)
        return process, proceed

    def wait_for(self, path, process):
        deadline = time.monotonic() + 10
        while not path.exists():
            if process.poll() is not None:
                stdout, stderr = process.communicate()
                self.fail(f"Process exited before barrier: {stdout!r} {stderr!r}")
            if time.monotonic() > deadline:
                process.kill()
                stdout, stderr = process.communicate()
                self.fail(f"Process barrier timed out: {stdout!r} {stderr!r}")
            time.sleep(0.01)

    def test_initial_commit_generates_docs_without_touching_worktree(self):
        self.install()
        result = self.git("commit", "--quiet", "-m", "initial")
        self.assertIn(b"working tree left unchanged", result.stdout + result.stderr)
        self.assertEqual(self.git("show", "HEAD:docs/api/source.md").stdout, b"staged source\n")
        self.assertFalse((self.repo / "docs/api").exists())
        self.assertEqual(self.staged("unrelated.txt"), b"original unrelated\n")
        self.assert_absent_from_index("artifact.txt")
        self.assert_no_temporary_files()

    def test_partial_staging_uses_staged_generator_and_excludes_untracked_and_ita(self):
        self.baseline()
        self.write("source.txt", "selected source\n")
        self.git("add", "source.txt")
        self.write("source.txt", "MISSING unstaged source\n")
        self.write("unrelated.txt", "dirty unrelated\n")
        self.write("untracked-source.txt", "MISSING untracked\n")
        self.write("intent.txt", "MISSING intent-to-add\n")
        self.git("add", "--intent-to-add", "intent.txt")
        self.write("local.properties", "sdk.dir=unstaged SDK\nsecret=do not copy\n")
        self.write("scripts/generate-api-docs", "#!/bin/sh\nexit 99\n", executable=True)
        before = self.git("ls-files", "--debug", "--", "intent.txt", "unrelated.txt").stdout
        self.hook()
        self.assertEqual(self.staged("docs/api/source.md"), b"selected source\n")
        self.assertEqual(self.staged("source.txt"), b"selected source\n")
        self.assertEqual((self.repo / "source.txt").read_bytes(), b"MISSING unstaged source\n")
        self.assertEqual((self.repo / "unrelated.txt").read_bytes(), b"dirty unrelated\n")
        self.assertEqual(
            self.git("ls-files", "--debug", "--", "intent.txt", "unrelated.txt").stdout, before
        )
        self.assert_absent_from_index("untracked-source.txt")
        self.assert_absent_from_index("local.properties")
        self.assert_no_temporary_files()

    def test_commit_all_uses_gits_proposed_index(self):
        self.baseline()
        self.install()
        self.write("source.txt", "commit all source\n")
        self.write("unrelated.txt", "commit all unrelated\n")
        self.git("commit", "--all", "--quiet", "-m", "all tracked changes")
        self.assertEqual(self.git("show", "HEAD:docs/api/source.md").stdout, b"commit all source\n")
        self.assertEqual(self.git("show", "HEAD:source.txt").stdout, b"commit all source\n")
        self.assertEqual(self.git("show", "HEAD:unrelated.txt").stdout, b"commit all unrelated\n")
        self.assert_no_temporary_files()

    def test_missing_documentation_blocks_commit_and_preserves_index(self):
        self.baseline()
        self.install()
        self.write("source.txt", "MISSING staged KDoc\n")
        self.git("add", "source.txt")
        self.write("source.txt", "fixed only in worktree\n")
        self.write("docs/api/source.md", "dirty docs\n")
        before = self.index.read_bytes()
        head = self.git("rev-parse", "HEAD").stdout
        result = self.hook(check=False)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn(b"Missing KDoc", result.stderr)
        self.assertEqual(self.index.read_bytes(), before)
        self.assertNotEqual(self.git("commit", "--quiet", "-m", "must fail", check=False).returncode, 0)
        self.assertEqual(self.git("rev-parse", "HEAD").stdout, head)
        self.assertEqual((self.repo / "docs/api/source.md").read_bytes(), b"dirty docs\n")
        self.assert_no_temporary_files()

    def test_alternate_relative_index_from_subdirectory(self):
        self.baseline()
        alternate = self.repo / "alternate index"
        shutil.copy2(self.index, alternate)
        # Git resolves a relative index against the repository root,
        # even when the command is launched from a subdirectory.
        env = dict(self.env, GIT_INDEX_FILE="alternate index")
        cwd = self.repo / "scripts"
        self.write("source.txt", "alternate staged\n")
        self.git("add", "../source.txt", env=env, cwd=cwd)
        self.write("source.txt", "dirty source\n")
        original = self.index.read_bytes()
        self.hook(env=env, cwd=cwd)
        self.assertEqual(self.index.read_bytes(), original)
        self.assertEqual(self.staged("docs/api/source.md", env=env, cwd=cwd), b"alternate staged\n")
        self.assertFalse(Path(str(alternate) + ".lock").exists())
        self.assert_no_temporary_files()

    def test_real_commit_with_alternate_index(self):
        self.baseline()
        self.install()
        alternate = self.base / "alternate index"
        shutil.copy2(self.index, alternate)
        env = dict(self.env, GIT_INDEX_FILE=str(alternate))
        original = self.index.read_bytes()
        self.write("source.txt", "alternate commit\n")
        self.git("add", "source.txt", env=env)
        self.git("commit", "--quiet", "-m", "alternate", env=env)
        self.assertEqual(self.index.read_bytes(), original)
        self.assertEqual(self.git("show", "HEAD:docs/api/source.md").stdout, b"alternate commit\n")
        self.assertFalse(Path(str(alternate) + ".lock").exists())

    def test_dirty_untracked_ignored_and_deleted_worktree_docs_survive(self):
        self.write("docs/api/source.md", "old generated\n")
        self.write("docs/api/deleted.md", "old deleted\n")
        self.git("add", "docs/api")
        self.baseline()
        self.write("docs/api/source.md", "staged manual docs\n")
        self.git("add", "docs/api/source.md")
        self.write("docs/api/source.md", "dirty manual docs\n")
        (self.repo / "docs/api/deleted.md").unlink()
        self.write("docs/api/untracked.md", "untracked draft\n")
        self.write("docs/api/notes.ignored", "ignored draft\n")
        before = {path.name: path.read_bytes() for path in (self.repo / "docs/api").iterdir()}
        self.hook()
        self.assertEqual(self.staged("docs/api/source.md"), b"staged source\n")
        self.assert_absent_from_index("docs/api/deleted.md")
        self.assert_absent_from_index("docs/api/untracked.md")
        self.assert_absent_from_index("docs/api/notes.ignored")
        after = {path.name: path.read_bytes() for path in (self.repo / "docs/api").iterdir()}
        self.assertEqual(after, before)

    def test_untracked_output_name_collision_is_not_overwritten(self):
        self.write("docs/api/source.md", "untracked collision\n")
        self.hook()
        self.assertEqual(self.staged("docs/api/source.md"), b"staged source\n")
        self.assertEqual((self.repo / "docs/api/source.md").read_bytes(), b"untracked collision\n")

    def test_intent_to_add_docs_are_staged_only_when_generated(self):
        self.write("docs/api/source.md", "intent-to-add collision\n")
        self.write("docs/api/draft.md", "intent-to-add draft\n")
        self.git("add", "--intent-to-add", "docs/api")
        before = self.git("ls-files", "--debug", "--", "docs/api/draft.md").stdout
        self.hook()
        self.assertEqual(self.staged("docs/api/source.md"), b"staged source\n")
        self.assertEqual((self.repo / "docs/api/source.md").read_bytes(), b"intent-to-add collision\n")
        self.assertEqual(self.git("ls-files", "--debug", "--", "docs/api/draft.md").stdout, before)

    def test_generator_can_delete_entire_docs_directory(self):
        self.write("docs/api/obsolete.md", "obsolete docs\n")
        self.write("delete-docs", "yes\n")
        self.git("add", "docs/api", "delete-docs")
        self.hook()
        self.assertEqual(self.git("ls-files", "--", "docs/api").stdout, b"")
        self.assertEqual((self.repo / "docs/api/obsolete.md").read_bytes(), b"obsolete docs\n")

    def test_no_existing_or_generated_docs_is_a_noop(self):
        self.write("delete-docs", "yes\n")
        self.git("add", "delete-docs")
        before = self.index.read_bytes()
        self.hook()
        self.assertEqual(self.index.read_bytes(), before)
        self.assert_no_temporary_files()

    def test_unusual_doc_names(self):
        name = "space and\nnewline-\u00e9.md"
        self.hook(env=dict(self.env, DOCS_FILENAME=name))
        self.assertEqual(self.staged("docs/api/" + name), b"staged source\n")

    def test_colored_git_diff_configuration_does_not_corrupt_patch(self):
        self.git("config", "color.diff", "always")
        self.git("config", "color.ui", "always")
        self.hook()
        self.assertEqual(self.staged("docs/api/source.md"), b"staged source\n")

    def test_zero_context_diff_preferences_do_not_break_doc_updates(self):
        original = "first\nsecond\nold interior\nfourth\nfifth\n"
        generated = original.replace("old interior", "new interior")
        self.write("source.txt", generated)
        self.git("add", "source.txt")
        self.git("config", "diff.context", "0")
        for options in (None, "-u0", "--unified=0"):
            with self.subTest(git_diff_opts=options):
                self.write("docs/api/source.md", original)
                self.git("add", "docs/api/source.md")
                env = dict(self.env)
                if options is not None:
                    env["GIT_DIFF_OPTS"] = options
                self.hook(env=env)
                self.assertEqual(self.staged("docs/api/source.md"), generated.encode())
                self.assertEqual((self.repo / "docs/api/source.md").read_text(), original)
                self.assert_no_temporary_files()

    def test_autocrlf_checkout_preserves_executable_scripts_and_docs(self):
        self.copy(PROJECT / "scripts/test-docs-hook.py", "scripts/test-docs-hook.py")
        docs = ("docs/api/source.md", "docs/api/package-list")
        for path in docs:
            self.write(path, "staged source\n")
        self.git("add", ".")
        self.git("config", "core.autocrlf", "true")
        # Remove files first: checkout-index may skip stat-clean files even
        # with --force, which would not exercise checkout conversion.
        for path in self.git("ls-files", "-z").stdout.decode().split("\0"):
            if path:
                (self.repo / path).unlink()
        self.git("checkout-index", "--all")
        for path in (
            ".githooks/pre-commit", "scripts/generate-api-docs",
            "scripts/install-git-hooks", "scripts/test-docs-hook.py", *docs,
        ):
            self.assertNotIn(b"\r", (self.repo / path).read_bytes(), path)
        self.assertIn(b"\r\n", (self.repo / "source.txt").read_bytes())
        self.install()
        self.git("commit", "--quiet", "-m", "autocrlf checkout")
        self.assertEqual(self.git("show", "HEAD:docs/api/source.md").stdout, b"staged source\n")
        (self.repo / "docs/api/source.md").unlink()
        self.git("checkout-index", "--", "docs/api/source.md")
        self.assertEqual((self.repo / "docs/api/source.md").read_bytes(), b"staged source\n")
        self.assert_no_temporary_files()

    def test_index_entry_metadata_survives_including_split_index(self):
        self.write("assumed.txt", "assumed\n")
        self.write("skipped.txt", "skipped\n")
        self.write("intent.txt", "not staged\n")
        self.git("add", "assumed.txt", "skipped.txt")
        self.git("add", "--intent-to-add", "intent.txt")
        self.git("update-index", "--assume-unchanged", "assumed.txt")
        self.git("update-index", "--skip-worktree", "skipped.txt")
        for split in (False, True):
            with self.subTest(split_index=split):
                if split:
                    self.git("update-index", "--split-index")
                    self.write("source.txt", "split index generation\n")
                    self.git("add", "source.txt")
                paths = ("assumed.txt", "skipped.txt", "intent.txt", "unrelated.txt")
                def metadata():
                    output = self.git("ls-files", "--debug", "--", *paths).stdout
                    # CE_UPDATE_IN_BASE is a transient split-index bookkeeping
                    # bit, not entry metadata; the candidate may be unsplit.
                    return re.sub(
                        rb"flags: ([0-9a-f]+)",
                        lambda match: b"flags: " + format(
                            int(match[1], 16) & ~0x08000000, "x"
                        ).encode(),
                        output,
                    )

                before = metadata()
                self.hook()
                self.assertEqual(metadata(), before)
                self.assertIn(b"h assumed.txt", self.git("ls-files", "-v").stdout)
                self.assertIn(b"S skipped.txt", self.git("ls-files", "-v").stdout)
                self.assertEqual(self.staged("intent.txt"), b"")

    def test_content_race_preserves_concurrent_index(self):
        process, proceed = self.start_paused_hook()
        self.write("unrelated.txt", "concurrent staged edit\n")
        self.git("add", "unrelated.txt")
        concurrent = self.index.read_bytes()
        proceed.touch()
        _, stderr = process.communicate(timeout=10)
        self.assertNotEqual(process.returncode, 0)
        self.assertIn(b"index changed", stderr)
        self.assertEqual(self.index.read_bytes(), concurrent)
        self.assert_absent_from_index("docs/api/source.md")
        self.assert_no_temporary_files()

    def test_same_tree_metadata_race_is_detected(self):
        process, proceed = self.start_paused_hook()
        self.git("update-index", "--assume-unchanged", "unrelated.txt")
        concurrent = self.index.read_bytes()
        proceed.touch()
        _, stderr = process.communicate(timeout=10)
        self.assertNotEqual(process.returncode, 0)
        self.assertIn(b"index changed", stderr)
        self.assertEqual(self.index.read_bytes(), concurrent)
        self.assert_no_temporary_files()

    def test_publishing_holds_actual_alternate_index_lock(self):
        alternate = self.base / "alternate index"
        shutil.copy2(self.index, alternate)
        ready = self.base / "comparison ready"
        proceed = self.base / "comparison continue"
        cmp_wrapper = self.bin / "cmp"
        cmp_wrapper.write_text(
            '#!/bin/sh\nset -eu\n[ -f "$ACTIVE_INDEX.lock" ]\n'
            ': > "$COMPARE_READY"\n'
            'while [ ! -e "$COMPARE_CONTINUE" ]; do sleep 0.01; done\n'
            'exec "$REAL_CMP" "$@"\n'
        )
        cmp_wrapper.chmod(0o755)
        env = dict(
            self.env,
            GIT_INDEX_FILE=str(alternate),
            ACTIVE_INDEX=str(alternate),
            COMPARE_READY=str(ready),
            COMPARE_CONTINUE=str(proceed),
            REAL_CMP=CMP,
        )
        process = subprocess.Popen(
            [str(self.repo / ".githooks/pre-commit")],
            cwd=self.repo,
            env=env,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
        )
        try:
            self.wait_for(ready, process)
            self.assertTrue(Path(str(alternate) + ".lock").exists())
            self.write("unrelated.txt", "would race with publication\n")
            result = self.git("add", "unrelated.txt", env=env, check=False)
            self.assertNotEqual(result.returncode, 0)
            self.assertIn(b"index.lock", result.stderr)
        finally:
            proceed.touch()
            stdout, stderr = process.communicate(timeout=10)
        self.assertEqual(process.returncode, 0, (stdout, stderr))
        self.assertEqual(self.staged("docs/api/source.md", env=env), b"staged source\n")
        self.assertEqual(self.staged("unrelated.txt", env=env), b"original unrelated\n")
        self.assertFalse(Path(str(alternate) + ".lock").exists())

    def test_existing_lock_is_not_removed(self):
        lock = Path(str(self.index) + ".lock")
        lock.write_bytes(b"another process owns this\n")
        before = self.index.read_bytes()
        result = self.hook(check=False)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn(b"cannot acquire", result.stderr)
        self.assertEqual(self.index.read_bytes(), before)
        self.assertEqual(lock.read_bytes(), b"another process owns this\n")
        self.assertEqual(list(self.tmp.iterdir()), [])

    def test_docs_edited_during_generation_are_not_overwritten(self):
        self.write("docs/api/source.md", "old docs\n")
        self.git("add", "docs/api")
        process, proceed = self.start_paused_hook()
        self.write("docs/api/source.md", "concurrent doc edit\n")
        self.write("docs/api/untracked.md", "concurrent draft\n")
        proceed.touch()
        stdout, stderr = process.communicate(timeout=10)
        self.assertEqual(process.returncode, 0, (stdout, stderr))
        self.assertEqual((self.repo / "docs/api/source.md").read_bytes(), b"concurrent doc edit\n")
        self.assertEqual((self.repo / "docs/api/untracked.md").read_bytes(), b"concurrent draft\n")

    def test_unmerged_index_is_rejected(self):
        blob = self.git("hash-object", "source.txt").stdout.decode().strip()
        self.git("update-index", "--force-remove", "source.txt")
        for stage in (1, 2, 3):
            subprocess.run(
                [GIT, "update-index", "--index-info"],
                input=f"100644 {blob} {stage}\tsource.txt\n".encode(),
                cwd=self.repo,
                env=self.env,
                check=True,
                timeout=10,
            )
        before = self.index.read_bytes()
        self.assertNotEqual(self.hook(check=False).returncode, 0)
        self.assertEqual(self.index.read_bytes(), before)
        self.assert_no_temporary_files()

    def test_snapshot_symlink_output_boundary_is_rejected(self):
        outside = self.base / "outside docs"
        outside.mkdir()
        (self.repo / "docs").symlink_to(outside, target_is_directory=True)
        self.git("add", "docs")
        before = self.index.read_bytes()
        result = self.hook(check=False)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn(b"must not be a symlink", result.stderr)
        self.assertEqual(list(outside.iterdir()), [])
        self.assertEqual(self.index.read_bytes(), before)

    def test_staged_launcher_symlink_is_rejected(self):
        target = self.base / "outside wrapper"
        target.write_text("#!/bin/sh\nexit 99\n")
        target.chmod(0o644)
        (self.repo / "gradlew").symlink_to(target)
        self.git("add", "--force", "gradlew")
        before = self.index.read_bytes()
        result = self.hook(check=False)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn(b"gradlew must not be a symlink", result.stderr)
        self.assertEqual(target.stat().st_mode & 0o777, 0o644)
        self.assertEqual(self.index.read_bytes(), before)

    def test_hook_reports_sdk_environment_prerequisite(self):
        self.write("local.properties", "sdk.dir=ignored SDK\n")
        env = dict(self.env)
        del env["ANDROID_HOME"]
        before = self.index.read_bytes()
        result = self.hook(env=env, check=False)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn(b"ANDROID_HOME or ANDROID_SDK_ROOT", result.stderr)
        self.assertIn(b"local.properties is not copied", result.stderr)
        self.assertEqual(self.index.read_bytes(), before)

    def prepare_real_generator(self):
        self.copy(GENERATOR, "scripts/generate-api-docs")
        self.write("gradle/wrapper/gradle-wrapper.properties", PIN)
        expected = self.base / "expected properties"
        expected.write_bytes(PIN)
        self.env.update(
            EXPECTED_PIN=str(expected),
            DOCS_ARGUMENTS=str(self.base / "gradle arguments"),
            SDK_ARGUMENTS=str(self.base / "sdk arguments"),
        )

    def fake_system_gradle(self):
        template = self.base / "wrapper template"
        template.write_text(FAKE_WRAPPER)
        self.env["WRAPPER_TEMPLATE"] = str(template)
        gradle = self.bin / "gradle"
        gradle.write_text(
            '#!/bin/sh\nset -eu\n'
            '[ "$#" -eq 3 ] && [ "$1" = -p ] && [ "$3" = :wrapper ]\n'
            'cd "$2"\n'
            '[ -f settings.gradle ] && [ -f build.gradle ]\n'
            'if [ "${PAUSE_BOOTSTRAP:-false}" = true ]; then\n'
            '    : > "$DOCS_READY"\n'
            '    while [ ! -e "$DOCS_CONTINUE" ]; do sleep 0.01; done\n'
            'fi\n'
            'mkdir -p gradle/wrapper\n'
            "printf 'overwritten by old system Gradle\\n' > gradle/wrapper/gradle-wrapper.properties\n"
            'cp "$WRAPPER_TEMPLATE" gradlew\n'
            ': > gradlew.bat\n'
            ': > gradle/wrapper/gradle-wrapper.jar\n'
            'exit "${BOOTSTRAP_EXIT:-0}"\n'
        )
        gradle.chmod(0o755)

    def test_hook_copies_ignored_launchers_but_uses_staged_properties(self):
        self.prepare_real_generator()
        self.git("add", "scripts/generate-api-docs", "gradle/wrapper/gradle-wrapper.properties")
        self.write("gradlew", FAKE_WRAPPER, executable=True)
        self.write("gradlew.bat", "ignored Windows launcher\n")
        self.write("gradle/wrapper/gradle-wrapper.jar", b"fake jar")
        self.write("gradle/wrapper/gradle-wrapper.properties", "unstaged wrong pin\n")
        self.write("local.properties", "sdk.dir=unstaged SDK\n")
        self.hook()
        self.assertEqual(self.staged("docs/api/source.md"), b"staged source\n")
        self.assertEqual(self.staged("gradle/wrapper/gradle-wrapper.properties"), PIN)
        self.assertEqual((self.repo / "gradle/wrapper/gradle-wrapper.properties").read_bytes(), b"unstaged wrong pin\n")
        self.assertEqual(Path(self.env["DOCS_ARGUMENTS"]).read_bytes(), b":app:apiDocs\n-x\n:wrapper\n")
        self.assertEqual(Path(self.env["SDK_ARGUMENTS"]).read_text(), self.env["ANDROID_HOME"] + "|\n")
        self.assert_absent_from_index("gradlew")
        self.assert_absent_from_index("gradle/wrapper/gradle-wrapper.jar")
        self.assert_no_temporary_files()

    def test_standalone_generator_bootstraps_without_changing_exact_pin(self):
        self.prepare_real_generator()
        self.fake_system_gradle()
        self.run_command([self.repo / "scripts/generate-api-docs"], cwd=self.base)
        self.assertEqual((self.repo / "gradle/wrapper/gradle-wrapper.properties").read_bytes(), PIN)
        self.assertEqual(Path(self.env["DOCS_ARGUMENTS"]).read_bytes(), b":app:apiDocs\n-x\n:wrapper\n")
        self.assertEqual((self.repo / "docs/api/source.md").read_bytes(), b"staged source\n")
        self.assert_no_temporary_files()

    def test_standalone_generator_can_use_local_sdk_properties(self):
        self.prepare_real_generator()
        self.fake_system_gradle()
        self.write("local.properties", "sdk.dir=local SDK\n")
        env = dict(self.env)
        del env["ANDROID_HOME"]
        self.run_command([self.repo / "scripts/generate-api-docs"], env=env)
        self.assertEqual((self.repo / "local.properties").read_bytes(), b"sdk.dir=local SDK\n")
        self.assertEqual(Path(self.env["SDK_ARGUMENTS"]).read_text(), "|\n")
        self.assert_no_temporary_files()

    def test_standalone_generator_propagates_docs_exit_status(self):
        self.prepare_real_generator()
        self.fake_system_gradle()
        result = self.run_command(
            [self.repo / "scripts/generate-api-docs"],
            env=dict(self.env, GRADLE_DOCS_EXIT="29"),
            check=False,
        )
        self.assertEqual(result.returncode, 29)
        self.assertEqual((self.repo / "gradle/wrapper/gradle-wrapper.properties").read_bytes(), PIN)
        self.assert_no_temporary_files()

    def test_bootstrap_with_launcher_present_but_missing_jar(self):
        self.prepare_real_generator()
        self.write("gradlew", "#!/bin/sh\nexit 99\n", executable=True)
        self.fake_system_gradle()
        self.run_command([self.repo / "scripts/generate-api-docs"])
        self.assertEqual((self.repo / "gradle/wrapper/gradle-wrapper.properties").read_bytes(), PIN)
        self.assertTrue((self.repo / "gradle/wrapper/gradle-wrapper.jar").exists())

    def test_bootstrap_failure_preserves_pin_and_propagates_exit(self):
        self.prepare_real_generator()
        self.fake_system_gradle()
        result = self.run_command(
            [self.repo / "scripts/generate-api-docs"],
            env=dict(self.env, BOOTSTRAP_EXIT="23"),
            check=False,
        )
        self.assertEqual(result.returncode, 23)
        self.assertEqual((self.repo / "gradle/wrapper/gradle-wrapper.properties").read_bytes(), PIN)
        self.assertFalse(Path(self.env["DOCS_ARGUMENTS"]).exists())
        self.assert_no_temporary_files()

    def test_generation_preserves_concurrent_pin_edits_with_or_without_bootstrap(self):
        for bootstrap in (False, True):
            for exit_code in (0, 29):
                with self.subTest(bootstrap=bootstrap, exit_code=exit_code):
                    self.prepare_real_generator()
                    if bootstrap:
                        for launcher in ("gradlew", "gradle/wrapper/gradle-wrapper.jar"):
                            (self.repo / launcher).unlink(missing_ok=True)
                        self.fake_system_gradle()
                    else:
                        self.write("gradlew", FAKE_WRAPPER, executable=True)
                        self.write("gradle/wrapper/gradle-wrapper.jar", b"fake jar")
                    process, proceed = self.start_paused_command(
                        [self.repo / "scripts/generate-api-docs"],
                        env=dict(self.env, GRADLE_DOCS_EXIT=str(exit_code)),
                    )
                    concurrent = PIN + b"# concurrent edit during generation\n"
                    pin = self.write("gradle/wrapper/gradle-wrapper.properties", concurrent)
                    proceed.touch()
                    stdout, stderr = process.communicate(timeout=10)
                    self.assertEqual(process.returncode, exit_code, (stdout, stderr))
                    self.assertEqual(pin.read_bytes(), concurrent)
                    self.assert_no_temporary_files()

    def test_bootstrap_preserves_concurrent_pin_edits_on_success_and_failure(self):
        for exit_code in (0, 23):
            with self.subTest(exit_code=exit_code):
                self.prepare_real_generator()
                self.fake_system_gradle()
                for launcher in ("gradlew", "gradle/wrapper/gradle-wrapper.jar"):
                    (self.repo / launcher).unlink(missing_ok=True)
                process, proceed = self.start_paused_command(
                    [self.repo / "scripts/generate-api-docs"],
                    env=dict(self.env, BOOTSTRAP_EXIT=str(exit_code), PAUSE_BOOTSTRAP="true"),
                )
                concurrent = PIN + b"# concurrent edit during bootstrap\n"
                pin = self.write("gradle/wrapper/gradle-wrapper.properties", concurrent)
                # A successful bootstrap must launch using the current live pin.
                Path(self.env["EXPECTED_PIN"]).write_bytes(concurrent)
                proceed.touch()
                stdout, stderr = process.communicate(timeout=10)
                self.assertEqual(process.returncode, exit_code, (stdout, stderr))
                self.assertEqual(pin.read_bytes(), concurrent)
                self.assert_no_temporary_files()

    def test_real_generator_failure_blocks_hook(self):
        self.prepare_real_generator()
        self.fake_system_gradle()
        self.git("add", "scripts/generate-api-docs", "gradle/wrapper/gradle-wrapper.properties")
        before = self.index.read_bytes()
        result = self.hook(env=dict(self.env, GRADLE_DOCS_EXIT="29"), check=False)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn(b"generation failed", result.stderr)
        self.assertEqual(self.index.read_bytes(), before)
        self.assertFalse((self.repo / "gradlew").exists())
        self.assert_no_temporary_files()

    def test_sdk_root_is_forwarded_without_android_home(self):
        self.prepare_real_generator()
        self.fake_system_gradle()
        self.git("add", "scripts/generate-api-docs", "gradle/wrapper/gradle-wrapper.properties")
        env = dict(self.env, ANDROID_SDK_ROOT=str(self.base / "other fake SDK"))
        del env["ANDROID_HOME"]
        self.hook(env=env)
        self.assertEqual(Path(self.env["SDK_ARGUMENTS"]).read_text(), "|" + env["ANDROID_SDK_ROOT"] + "\n")
        self.assert_no_temporary_files()

    def test_installer_is_explicit_and_idempotent(self):
        self.assertNotEqual(self.git("config", "--get", "core.hooksPath", check=False).returncode, 0)
        self.install()
        first = (self.repo / ".git/config").read_bytes()
        self.install()
        self.assertEqual((self.repo / ".git/config").read_bytes(), first)
        self.assertEqual(self.git("config", "--local", "--get", "core.hooksPath").stdout, b".githooks\n")

    def test_installer_refuses_conflicting_local_and_inherited_hookspath(self):
        for inherited in (False, True):
            with self.subTest(inherited=inherited):
                env = dict(self.env)
                if inherited:
                    self.git("config", "--local", "--unset-all", "core.hooksPath", check=False)
                    config = self.base / "temporary global config"
                    config.write_text('[core]\n\thooksPath = /other/hooks\n')
                    env["GIT_CONFIG_GLOBAL"] = str(config)
                else:
                    self.git("config", "--local", "core.hooksPath", "other-hooks")
                before = (self.repo / ".git/config").read_bytes()
                result = self.install(env=env, check=False)
                self.assertNotEqual(result.returncode, 0)
                self.assertIn(b"refusing conflicting", result.stderr)
                self.assertEqual((self.repo / ".git/config").read_bytes(), before)

    def test_installer_refuses_active_default_hooks_including_symlinks(self):
        target = self.base / "existing hook"
        target.write_text("#!/bin/sh\nexit 0\n")
        target.chmod(0o755)
        for name in ("pre-commit", "commit-msg", "pre-push"):
            for symlink in (False, True):
                with self.subTest(name=name, symlink=symlink):
                    active = self.repo / ".git/hooks" / name
                    if symlink:
                        active.symlink_to(target)
                    else:
                        shutil.copy2(target, active)
                    before = (self.repo / ".git/config").read_bytes()
                    result = self.install(check=False)
                    self.assertNotEqual(result.returncode, 0)
                    self.assertIn(b"existing active hook", result.stderr)
                    self.assertIn(str(active).encode(), result.stderr)
                    self.assertEqual((self.repo / ".git/config").read_bytes(), before)
                    self.assertEqual(active.read_bytes(), target.read_bytes())
                    active.unlink()

    def test_installer_ignores_samples_nonexecutable_files_and_directories(self):
        self.write(".git/hooks/pre-push.sample", "#!/bin/sh\nexit 1\n", executable=True)
        self.write(".git/hooks/commit-msg", "not executable\n")
        (self.repo / ".git/hooks/pre-commit").mkdir()
        self.install()
        self.assertEqual(self.git("config", "--local", "--get", "core.hooksPath").stdout, b".githooks\n")

    def test_installer_refuses_shared_hooks_from_linked_worktree(self):
        self.baseline()
        linked = self.base / "linked worktree"
        self.git("worktree", "add", "--quiet", "--detach", linked)
        active = self.write(".git/hooks/pre-push", "#!/bin/sh\nexit 0\n", executable=True)
        before = (self.repo / ".git/config").read_bytes()
        result = self.run_command([linked / "scripts/install-git-hooks"], cwd=linked, check=False)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn(str(active).encode(), result.stderr)
        self.assertEqual((self.repo / ".git/config").read_bytes(), before)


if __name__ == "__main__":
    unittest.main(verbosity=2)
