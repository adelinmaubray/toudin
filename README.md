# TouDin

Toudin is a Kotlin Multiplatform project with shared Compose UI for Android, iOS, desktop (JVM), and the browser (WebAssembly), alongside a Ktor server.

### Project modules

- [`app:shared`](./app/shared/src) contains the Compose UI shared by the client applications. Its targets are Android, iOS, JVM, and WebAssembly; platform-specific code belongs in the corresponding source set, such as [`iosMain`](./app/shared/src/iosMain/kotlin) or [`jvmMain`](./app/shared/src/jvmMain/kotlin).
- [`app:androidApp`](./app/androidApp) is the Android application entry point, and [`app:desktopApp`](./app/desktopApp) and [`app:webApp`](./app/webApp) launch the shared UI on desktop and in a browser.
- [`app/iosApp`](./app/iosApp) is the native iOS host application and Xcode entry point for the shared UI.
- [`core`](./core/src) contains multiplatform data shared by the client and server, including serializable task and user DTOs. Its targets are Android, iOS, JVM, and WebAssembly.
- [`server`](./server/src/main/kotlin) is the JVM backend. It provides task and health endpoints, dependency injection, and database access. It defaults to an in-memory H2 database; PostgreSQL R2DBC is also available.

### Main libraries

- **Compose Multiplatform** provides the shared UI, including Material 3: [GitHub README](https://github.com/JetBrains/compose-multiplatform).
- **kotlinx.serialization** handles JSON and DTO serialization: [GitHub README](https://github.com/Kotlin/kotlinx.serialization).
- **kotlinx-datetime** provides multiplatform date and time types: [GitHub README](https://github.com/Kotlin/kotlinx-datetime).
- **kMapper** generates type-safe mappings between data classes: [GitHub README](https://github.com/s0nicyouth/kmapper).
- **Ktor** provides the HTTP server and JSON content negotiation: [GitHub README](https://github.com/ktorio/ktor).
- **Koin** provides server dependency injection: [GitHub README](https://github.com/InsertKoinIO/koin).
- **Exposed** provides database access, with R2DBC drivers for PostgreSQL and H2: [Exposed README](https://github.com/JetBrains/Exposed), [PostgreSQL R2DBC README](https://github.com/pgjdbc/r2dbc-postgresql), [H2 R2DBC README](https://github.com/r2dbc/r2dbc-h2).
- **Kotlin Logging** and **Logback** provide server logging: [Kotlin Logging README](https://github.com/oshai/kotlin-logging), [Logback README](https://github.com/qos-ch/logback).

Dependency versions are maintained in [`gradle/libs.versions.toml`](./gradle/libs.versions.toml).

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :app:androidApp:assembleDebug`
- Desktop app:
	- Hot reload: `./gradlew :app:desktopApp:hotRun --auto`
	- Standard run: `./gradlew :app:desktopApp:run`
- Server: `./gradlew :server:run`
- Web app:
	- Wasm target (faster, modern browsers): `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- iOS app: open the [/app/iosApp](./app/iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :app:shared:testAndroidHostTest`
- Desktop tests: `./gradlew :app:shared:jvmTest`
- Server tests: `./gradlew :server:test`
- Web tests:
	- Wasm target: `./gradlew :app:shared:wasmJsTest`
- iOS tests: `./gradlew :app:shared:iosSimulatorArm64Test`

### Task API datasource

The server exposes task CRUD at `/tasks` and `/tasks/{id}` using UUID task IDs. Task objects include a numeric `userId`; tasks are stored in normalized columns, with `parent_task` referencing the parent row to represent subtasks. It uses Exposed DAO with R2DBC for non-blocking database access. To use PostgreSQL, set `DATABASE_URL` to an R2DBC URL and provide credentials if required:

```sh
DATABASE_URL="r2dbc:postgresql://localhost:5432/toudin" \
DATABASE_USER="postgres" \
DATABASE_PASSWORD="password" \
./gradlew :server:run
```

`DATABASE_USER` and `DATABASE_PASSWORD` are optional. If `DATABASE_URL` is unset, the server uses an in-memory H2 database for local development.
Existing databases need a migration that adds and backfills the non-null `user_id` column before deploying this schema change.
