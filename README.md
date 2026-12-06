# Multi-Channel Notification Dispatcher

[![CI](https://github.com/ifraas2007/notification-dispatcher/actions/workflows/ci.yml/badge.svg)](https://github.com/ifraas2007/notification-dispatcher/actions/workflows/ci.yml)

A small Java project that routes notifications to **email**, **SMS**, and
**push** channels through a common `Notifier` interface. It builds with the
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
- **JUnit 5 test suite** — 18 tests covering registration, every channel,
  multi-channel dispatch, failure isolation, and payload validation.
- **GitHub Actions CI** — builds with Temurin JDK 26 and Maven 3.10.2 on every
  push and pull request, running all 18 tests.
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
│   │   └── Main.java                    # runnable demo
│   └── test/java/com/example/notify
│       └── DispatcherTest.java          # JUnit 5 suite (18 tests)
├── mvnw                             # Maven Wrapper (Unix)
├── mvnw.cmd                         # Maven Wrapper (Windows)
├── pom.xml                          # Maven build (test / exec / package)
├── .gitattributes                   # keeps mvnw LF for Linux CI
├── build.ps1                        # compile main sources to out/
├── run.ps1                          # compile and run the demo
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

`verify` compiles, runs all 18 tests, and packages
`target/notification-dispatcher-1.0.0.jar`.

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

`DispatcherTest` uses JUnit 5 and is organized into nested groups:

| Group | Covers |
| --- | --- |
| `registration` | channel registration, duplicates, `supports()` |
| `single-channel delivery` | email, SMS, push plus invalid-address rejection |
| `multi-channel delivery` | broadcast, targeted subset, failure isolation |
| `error reporting` | unregistered channels and missing recipients |
| `Notification builder` | body/recipient requirements, blank addresses, per-channel recipients |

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
| Tests | all 18 JUnit tests (Surefire) |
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
4. Check the job log for `Tests run: 18, Failures: 0, Errors: 0, Skipped: 0`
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

## Notes

Delivery is **simulated** by printing to the console — this project focuses on
the routing and interface design. To go to production, replace the `deliver`
bodies with real providers (SMTP/SES, Twilio, FCM/APNs) and keep the same
`Notifier` contract.
