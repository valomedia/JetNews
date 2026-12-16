# AGENTS.md – JetNews

## Commands

- `gradle :wrapper` - install gradle wrapper.
- `./gradlew build` - build the project.

## Testing

- `./gradlew :app:testDebugUnitTest` - run normal test suite.
- `./gradlew connectedCheck` - run instrumented test

## Architecture

- `app/src/` - implementation and tests.
- `gradle/` - dependency configuration.
- `tools/api-docs/` - doc generation.
- `app/src/main/java/com/example/jetnews/ui/MainActivity.kt` - the Compose UI.
- `app/src/main/java/com/example/jetnews/ui/JetnewsApp.kt` - app scaffold and navigation drawer.
- `app/src/main/java/com/example/jetnews/ui/JetnewsNavGraph.kt` - navigation routes.
- `app/src/main/java/com/example/jetnews/data` - data repositories.
- `app/src/main/java/com/example/jetnews/glance` - Glance app widget.

## Working rules

- `docs/api/` contains generated api docs,
  do not hand-edit them.
