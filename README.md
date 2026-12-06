# Multi-Channel Notification Dispatcher

[![CI](https://github.com/ifraas2007/notification-dispatcher/actions/workflows/ci.yml/badge.svg)](https://github.com/ifraas2007/notification-dispatcher/actions/workflows/ci.yml)

A small Java project that routes notifications to **email**, **SMS**, and
**push** channels through a common `Notifier` interface. It ships with a
dependency-free web UI, a console demo, and a JUnit suite. It builds with the
included Maven Wrapper (Maven 3.10.2), plain `javac`, or a local Maven install.

Each channel implements the same contract, while `NotificationDispatcher`
decides which channels receive a given notification and reports the outcome of
every attempt independently.

## Highlights

- **`Notifier` interface** implemented by `EmailNotifier`, `SmsNotifier`, and `PushNotifier`.
- **Per-channel recipients** — one notification can carry an email address, a
  phone number, and a device token, so a single broadcast reaches every channel
  with the correct destination.
- **Failure isolation** — a bad address on one channel never blocks the others;
  each result is reported separately.
- **Explicit registration** — duplicate or missing channel registrations fail fast.
- **Web UI** — compose a message in the browser, pick channels, and see each
  delivery result; served by the JDK's built-in `HttpServer`, no extra dependencies.
- **JUnit 5 test suite** — 26 tests covering registration, every channel,
  multi-channel dispatch, failure isolation, payload validation, and the web API.
- **GitHub Actions CI** — builds with Temurin JDK 26 and Maven 3.10.2 on every
  push and pull request, running all 26 tests.
- **No local Maven install required** — the Maven Wrapper downloads 3.10.2
  automatically; the `javac` scripts also work.

## Project layout

```
.
├── .github/workflows/ci.yml     # GitHub Actions: JDK 26 + Maven 3.10.2
├── .mvn/wrapper
│   └── maven-wrapper.properties
├── src
│   ├── main/java/com/example/notify
│   │   ├── Channel.java                 # EMAIL, SMS, PUSH
│   │   ├── Notifier.java                # the core interface
│   │   ├── AbstractNotifier.java        # template method: resolve + validate + deliver
│   │   ├── EmailNotifier.java
│   │   ├── SmsNotifier.java
│   │   ├── PushNotifier.java
│   │   ├── Notification.java            # immutable payload with per-channel recipients
│   │   ├── NotificationException.java
│   │   ├── Delivery.java                # one channel outcome
│   │   ├── DispatchResult.java          # aggregated outcome
│   │   ├── NotificationDispatcher.java  # routing + failure isolation
│   │   ├── Main.java                    # runnable console demo
│   │   └── web
│   │       ├── WebServer.java           # built-in HttpServer + JSON endpoints
│   │       ├── WebApi.java              # form -> Notification -> DispatchResult
│   │       └── WebUi.java               # embedded single-page front end
│   └── test/java/com/example/notify
│       ├── DispatcherTest.java          # JUnit 5 suite (18 tests)
│       └── web
│           ├── WebApiTest.java          # 7 request-handling tests
│           └── WebServerTest.java       # 1 HTTP integration test
├── mvnw                             # Maven Wrapper (Unix)
├── mvnw.cmd                         # Maven Wrapper (Windows)
├── pom.xml                          # Maven build (test / exec / package)
├── .gitattributes                   # keeps mvnw LF for Linux CI
├── build.ps1                        # compile main sources to out/
├── run.ps1                          # compile and run the demo
├── run-web.ps1                      # compile and serve the web UI
├── run-tests.ps1                    # compile and run the JUnit suite
├── get-deps.ps1                     # download the JUnit standalone jar into lib/
├── lib/                             # downloaded dependencies (git-ignored)
└── README.md
```

## Requirements

- JDK 17 or newer (CI uses **Temurin JDK 26**; tested locally with Oracle JDK 26).
- No local Maven install needed — `mvnw` / `mvnw.cmd` downloads **Maven 3.10.2**.
- Internet access on the first run (to fetch Maven, JUnit, and plugins).
- PowerShell only if you use the optional `*.ps1` helper scripts.

## Build and run

### Maven Wrapper (recommended)

The wrapper pins Maven 3.10.2, so local builds match CI:

```powershell
# Windows
.\mvnw.cmd -B verify

# macOS / Linux
./mvnw -B verify

# Run the demo
.\mvnw.cmd exec:java
```

`verify` compiles, runs all 26 tests, and packages
`target/notification-dispatcher-1.0.0.jar`.

### Web UI (browser)

Start the built-in server, then open <http://127.0.0.1:8080>:

```powershell
# Windows, via Maven
.\mvnw.cmd -B -ntp exec:java "-Dexec.mainClass=com.example.notify.web.WebServer"

# Windows, no Maven required
.\run-web.ps1

# macOS / Linux
./mvnw -B -ntp exec:java "-Dexec.mainClass=com.example.notify.web.WebServer"
```

The page lets you enter a subject and message, tick the channels, and fill in
one address per channel. Each dispatch shows an OK/FAIL row per channel, so a
bad email address demonstrates failure isolation while SMS and push still pass.

- Port: pass it as an argument (`.\run-web.ps1 9090`) or set `PORT`.
- Bind address: defaults to `127.0.0.1`; set `HOST=0.0.0.0` to expose it on your LAN.
- From the packaged jar:

  ```powershell
  java -cp target\notification-dispatcher-1.0.0.jar com.example.notify.web.WebServer
  ```

HTTP endpoints: `GET /` (the page), `GET /api/health`, and `POST /api/dispatch`
using `application/x-www-form-urlencoded` fields `subject`, `body`, repeated
`channels` (`EMAIL`, `SMS`, `PUSH`), and the matching `email`, `phone`, `token`.

### Helper scripts (no Maven required)

```powershell
# Compile
.\build.ps1

# Run the demo
.\run.ps1

# Run the test suite
.\run-tests.ps1
```

`run-tests.ps1` exits with a non-zero code if any test fails. On the first run
it downloads `junit-platform-console-standalone-1.14.5.jar` (**JUnit 5.14.5**)
into `lib/`; later runs reuse it.

### With an existing Maven install

If `mvn` is already on your PATH:

```powershell
mvn test        # compile and run the JUnit suite
mvn exec:java   # run the demo
mvn package     # build target/notification-dispatcher-1.0.0.jar
java -jar target/notification-dispatcher-1.0.0.jar
```

All three routes compile for Java 17 (CI uses JDK 26) and run JUnit 5.14.5, so
they produce the same results.

## Testing

The suite has **26 JUnit 5 tests** across three classes. `DispatcherTest` is
organized into nested groups:

| Group | Covers |
| --- | --- |
| `registration` | channel registration, duplicates, `supports()` |
| `single-channel delivery` | email, SMS, push plus invalid-address rejection |
| `multi-channel delivery` | broadcast, targeted subset, failure isolation |
| `error reporting` | unregistered channels and missing recipients |
| `Notification builder` | body/recipient requirements, blank addresses, per-channel recipients |

`WebApiTest` covers form parsing, validation errors, JSON output, and failure
isolation. `WebServerTest` starts the server on an ephemeral port and exercises
the real HTTP endpoints.

Delivery logs are muted during tests so the JUnit report stays clean.

## Continuous integration

The workflow lives at [`.github/workflows/ci.yml`](.github/workflows/ci.yml) and
runs on every push, every pull request, and on demand via
**Actions → CI → Run workflow**.

| Setting | Value |
| --- | --- |
| Runner | `ubuntu-latest` |
| JDK | Temurin **26** (`actions/setup-java`) |
| Maven | **3.10.2**, pinned by the Maven Wrapper (`./mvnw`) |
| Build command | `./mvnw -B -ntp verify` |
| Tests | all 26 JUnit tests (Surefire) |
| Artifacts | `surefire-reports` and `notification-dispatcher-jar` |

The job:

1. Checks out the repository.
2. Installs Temurin JDK 26 and enables the Maven dependency cache.
3. Makes `mvnw` executable (it is committed with LF endings via `.gitattributes`).
4. Prints the Java and Maven versions (`java -version`, `./mvnw -version`).
5. Runs `./mvnw -B -ntp verify`, which compiles, runs all tests, and packages the jar.
6. Uploads the Surefire reports (always) and the jar.

Run the exact CI command locally:

```powershell
# Windows
.\mvnw.cmd -B -ntp verify

# macOS / Linux
./mvnw -B -ntp verify
```

The badge at the top of this file points at
`ifraas2007/notification-dispatcher`. If you rename the repository, update the
badge URL to match.

## Publishing to GitHub

This workspace is already a Git repository on `main` with the first commit and
the `origin` remote configured:

```
origin  https://github.com/ifraas2007/notification-dispatcher.git
```

1. Create an **empty** repository on GitHub named `notification-dispatcher`
   (do not initialize it with a README — this project already has one).
2. Push the existing commit:

```bash
git push -u origin main
```

### Starting from a fresh copy

If you copied the files without the `.git` directory:

```bash
git init -b main
git add .
git commit -m "Multi-channel notification dispatcher with CI"
git remote add origin https://github.com/ifraas2007/notification-dispatcher.git
git push -u origin main
```

Or create the repository and push in one step with the GitHub CLI:

```bash
gh repo create notification-dispatcher --public --source=. --remote=origin --push
```

### Verifying the pipeline

1. Open the repository on GitHub and go to the **Actions** tab.
2. Select the **CI** workflow. A run named after your commit should appear
   within a few seconds (the `push` trigger).
3. Open the run and confirm the **Build and test (JDK 26)** job is green.
4. Check the job log for `Tests run: 26, Failures: 0, Errors: 0, Skipped: 0`
   and `BUILD SUCCESS`.
5. In the run summary, download the `surefire-reports` and
   `notification-dispatcher-jar` artifacts to confirm they were produced.
6. Optional: use **Run workflow** (`workflow_dispatch`) for a manual run, or
   open a pull request to confirm the `pull_request` trigger.

If a run fails, the failing step is shown in the run view; download
`surefire-reports` for the full test output.

## Usage

```java
NotificationDispatcher dispatcher = new NotificationDispatcher()
        .registerAll(new EmailNotifier(), new SmsNotifier(), new PushNotifier());

// Send to one channel
dispatcher.dispatch(Channel.EMAIL, Notification.builder()
        .subject("Welcome")
        .body("Thanks for signing up!")
        .to(Channel.EMAIL, "alice@example.com")
        .build());

// Broadcast to every registered channel
dispatcher.dispatchAll(Notification.builder()
        .subject("Maintenance")
        .body("Tonight at 22:00 UTC.")
        .to(Channel.EMAIL, "bob@example.com")
        .to(Channel.SMS, "+1 (555) 010-2030")
        .to(Channel.PUSH, "device-token-abc123")
        .build());

// Send to a specific subset
dispatcher.dispatchTo(List.of(Channel.SMS, Channel.PUSH), Notification.builder()
        .body("Your code is 4821.")
        .to(Channel.SMS, "+1 (555) 010-2030")
        .to(Channel.PUSH, "device-token-abc123")
        .build());
```

Every dispatch returns a `DispatchResult`:

```java
DispatchResult result = dispatcher.dispatchAll(notification);
result.allSucceeded();   // every channel delivered
result.anySucceeded();   // at least one delivered
result.failures();       // List<Delivery> for the channels that failed
result.printSummary();   // prints one line per channel
```

## How it works

1. **Register** one notifier per channel. Duplicate registration throws
   `IllegalStateException`.
2. **Build** a `Notification` with the addresses for the channels you care about.
3. **Dispatch** to one channel (`dispatch`), several (`dispatchTo`), or all
   (`dispatchAll`).
4. **Inspect** the `DispatchResult`. A `NotificationException` from any notifier
   is captured per channel and does not abort the batch.

### Adding a channel

1. Add a value to `Channel`.
2. Extend `AbstractNotifier`, implementing `validate` and `deliver`.
3. Register an instance with the dispatcher.

No changes to the dispatcher are required.

## Project report

A full mini-project report describing the design, implementation, tests and
results is included:

- [`report/Notification_Dispatcher_Mini_Project_Report.pdf`](report/Notification_Dispatcher_Mini_Project_Report.pdf)

To regenerate it, install ReportLab and run the generator from the repository
root:

```powershell
python -m pip install reportlab
python report/generate_report.py
```

The generator reads the screenshots in `report/assets/` and writes the PDF next
to itself.

## Notes

Delivery is **simulated** by printing to the console; the web UI renders the
same per-channel results. This project focuses on the routing and interface
design. To go to production, replace the `deliver` bodies with real providers
(SMTP/SES, Twilio, FCM/APNs) and keep the same `Notifier` contract.
