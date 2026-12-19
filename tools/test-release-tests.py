#!/usr/bin/env python3
# Copyright (c) 2026 valo.media GmbH.
# All rights reserved.

"""Exercise the manual runner with mocked adb/Gradle, without building or using a device."""

import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest


MOCK_ADB = r'''#!/usr/bin/env python3
import json
import os
from pathlib import Path
import shutil
import sys

state = Path(os.environ["MOCK_STATE"])
mode = os.environ["MOCK_MODE"]
args = sys.argv[1:]
assert args[:2] == ["-s", "emulator-5554"], args
cmd = args[2:]
with (state / "calls.jsonl").open("a") as log:
    log.write(json.dumps(cmd) + "\n")
calls = [json.loads(line) for line in (state / "calls.jsonl").read_text().splitlines()]
device = state / "device-evidence"
if cmd[:1] == ["shell"]:
    cmd = cmd[1:]
if cmd == ["getprop", "ro.kernel.qemu"]:
    print("1")
elif cmd == ["getprop", "ro.build.version.sdk"]:
    print("34")
elif cmd == ["getprop", "ro.build.fingerprint"]:
    print("stock-emulator-fixture")
elif cmd == ["wm", "size"]:
    print("Physical size: 1080x1920\nOverride size: 900x1600")
elif cmd == ["wm", "density"]:
    print("Physical density: 420\nOverride density: 360")
elif cmd[:3] == ["settings", "get", "system"]:
    print({"font_scale": "1.2", "user_rotation": "3", "accelerometer_rotation": "1"}[cmd[3]])
elif cmd == ["cmd", "uimode", "night"]:
    print("Night mode: custom_schedule")
elif cmd == ["pm", "clear", "com.example.jetnews"]:
    if device.exists():
        shutil.rmtree(device)
    print("Success")
elif cmd[:2] == ["am", "instrument"]:
    device.mkdir()
    (device / "release-scene.png").write_text("screenshot fixture")
    (device / "release-scene.txt").write_text("contrast/layout report fixture")
    if mode == "junit-failure":
        print("FAILURES!!!\nTests run: 5, Failures: 1\nINSTRUMENTATION_CODE: -1")
    elif mode == "crash":
        print("INSTRUMENTATION_RESULT: shortMsg=Process crashed.\nINSTRUMENTATION_CODE: 0")
    else:
        print("OK (5 tests)\nINSTRUMENTATION_CODE: -1")
elif cmd[:1] == ["pull"]:
    assert cmd[1] == "/sdcard/Android/data/com.example.jetnews/files/test-screenshots", cmd
    destination = Path(cmd[2]) / "test-screenshots"
    attempt = calls.count(cmd)
    fail = (
        mode in {"pull-failure", "partial-pull-failure"}
        or (mode == "retry-success" and attempt < 3)
        or (mode == "later-pull-failure" and "portrait-dark" in cmd[2])
    )
    if mode == "partial-pull-failure":
        destination.mkdir(exist_ok=True)
        shutil.copy2(device / "release-scene.png", destination)
    if fail:
        sys.exit(1)
    shutil.copytree(device, destination, dirs_exist_ok=True)
elif cmd == ["wm", "size", "900x1600"] and mode == "restore-failure":
    sys.exit(1)
elif cmd[:1] == ["install"] or cmd[:1] == ["wm"] or cmd[:1] == ["settings"]:
    pass
elif cmd[:3] == ["cmd", "uimode", "night"] or cmd == ["am", "force-stop", "com.example.jetnews"]:
    pass
else:
    raise AssertionError(cmd)
'''


class ReleaseRunnerTests(unittest.TestCase):
    """Verify collection retries, failure propagation and non-destructive cleanup."""

    def test_matrix_and_collection_failures(self):
        """A failed pull must stop the matrix before the next app-data clear."""
        scenarios = [
            ("success", 0, 4, 4),
            ("junit-failure", 1, 4, 4),
            ("crash", 1, 4, 4),
            ("restore-failure", 1, 4, 4),
            ("retry-success", 0, 4, 12),
            ("pull-failure", 1, 1, 3),
            ("partial-pull-failure", 1, 1, 3),
            ("later-pull-failure", 1, 2, 4),
        ]
        source = Path(__file__).with_name("release-tests.sh")
        for mode, expected_status, expected_cells, expected_pulls in scenarios:
            with self.subTest(mode=mode), tempfile.TemporaryDirectory(prefix="jetnews-runner-") as tmp:
                root = Path(tmp)
                (root / "tools").mkdir()
                script = root / "tools" / source.name
                shutil.copy2(source, script)
                # Execute the unchanged runner; isolate both its tools and generated evidence.
                for path, content in [
                    (root / "gradlew", "#!/usr/bin/env bash\nexit 0\n"),
                    (root / "adb", MOCK_ADB),
                ]:
                    path.write_text(content)
                    path.chmod(0o755)
                env = dict(os.environ, PATH=f"{root}:{os.environ['PATH']}",
                           MOCK_STATE=str(root), MOCK_MODE=mode)
                result = subprocess.run(
                    ["bash", str(script), "--disposable-emulator", "emulator-5554"],
                    env=env, capture_output=True, text=True, timeout=30,
                )
                self.assertEqual(result.returncode, expected_status, result.stdout + result.stderr)
                calls = [json.loads(line) for line in (root / "calls.jsonl").read_text().splitlines()]
                runs = [call for call in calls if call[:3] == ["shell", "am", "instrument"]]
                pulls = [call for call in calls if call[:1] == ["pull"]]
                clears = [call for call in calls if call == ["shell", "pm", "clear", "com.example.jetnews"]]
                self.assertEqual(len(pulls), expected_pulls)
                self.assertEqual(len(clears), expected_cells)
                self.assertEqual([
                    (run[run.index("releaseOrientation") + 1], run[run.index("releaseAppearance") + 1])
                    for run in runs
                ], [("portrait", "light"), ("portrait", "dark"),
                    ("landscape", "light"), ("landscape", "dark")][:expected_cells])
                self.assertEqual(calls[-7:], [
                    ["shell", "am", "force-stop", "com.example.jetnews"],
                    ["shell", "wm", "size", "900x1600"],
                    ["shell", "wm", "density", "360"],
                    ["shell", "settings", "put", "system", "font_scale", "1.2"],
                    ["shell", "settings", "put", "system", "user_rotation", "3"],
                    ["shell", "settings", "put", "system", "accelerometer_rotation", "1"],
                    ["shell", "cmd", "uimode", "night", "custom_schedule"],
                ])
                if expected_cells < 4:
                    # The final failed collection is followed only by restoration, never a clear.
                    self.assertEqual(calls[-8], pulls[-1])
                    self.assertTrue((root / "device-evidence" / "release-scene.txt").is_file())
                    self.assertIn("Stopping before clearing app data", result.stderr)
                    self.assertIn(pulls[-1][1], result.stderr)
                    self.assertIn(pulls[-1][2].rstrip("/"), result.stderr)
                    self.assertIn("Do not rerun", result.stderr)
                else:
                    for pull in pulls:
                        self.assertTrue((Path(pull[2]) / "test-screenshots" / "release-scene.txt").is_file())
                if mode == "partial-pull-failure":
                    partial = Path(pulls[-1][2]) / "test-screenshots"
                    self.assertTrue((partial / "release-scene.png").is_file())
                    self.assertFalse((partial / "release-scene.txt").exists())


if __name__ == "__main__":
    unittest.main()
