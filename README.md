# 🎭 PlaywrightJunit5

A Java test automation framework combining **Playwright**, **JUnit 5**, and **Allure Reporting**, built with Maven. Designed for scalable, parallel, thread-safe UI (and API) test execution across multiple browsers.

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Playwright](https://img.shields.io/badge/Playwright-1.55.0-2EAD33?logo=playwright)
![JUnit5](https://img.shields.io/badge/JUnit-5.11.4-25A162?logo=junit5)
![Allure](https://img.shields.io/badge/Allure-2.30.0-FF6D00?logo=qameta)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven)

---

## 🧰 Tech Stack

| Tool / Library | Version | Purpose |
|---|---|---|
| ☕ Java | 17 | Language / runtime |
| 🎭 Playwright | 1.55.0 | Browser automation |
| ✅ JUnit 5 (Jupiter) | 5.11.4 | Test engine |
| 🔍 AssertJ | 3.27.6 | Fluent assertions |
| 🎲 Datafaker | 2.5.2 | Test data generation |
| 📊 Allure JUnit5 | 2.30.0 | Test reporting |
| 🧵 AspectJ Weaver | 1.9.24 | Allure step/attachment instrumentation |
| 📦 Maven Failsafe / Compiler | 3.5.4 / 3.14.1 | Build & integration test execution |

---

## 📁 Project Structure

```
PlaywrightJunit5/
├── src/test/java/com/playwright/
│   ├── api/
│   │   ├── filter/
│   │   ├── login/
│   │   ├── mock/
│   │   ├── register/
│   │   └── search/
│   ├── cart/
│   ├── catalog/
│   ├── contact/
│   ├── fixtures/
│   │   ├── HeadlessChromeOptions.java   # Browser launch configuration
│   │   ├── PlaywrightTestRunner.java    # Base test class (thread-safe browser/context lifecycle)
│   │   └── ScreenshotManager.java       # Full-page screenshots attached to Allure
│   ├── forms/
│   ├── locators/
│   └── products/
├── src/test/resources/
│   ├── data/
│   │   └── sample-data.txt
│   ├── allure.properties
│   └── junit-platform.properties
├── pom.xml
└── target/
    └── allure-results/
```

---

## 🧩 Key Framework Components

### 🏗️ `PlaywrightTestRunner`
Abstract base class all test classes extend. Handles the Playwright lifecycle using `ThreadLocal` instances so tests can run safely in parallel:

- 🧵 Spins up a single `Playwright` and `Browser` instance per thread.
- 🌐 Reads the target browser from the `browser` system property or `BROWSER` environment variable (`chromium` (default), `firefox`, or `webkit`).
- 👻 Launches the browser headless by default (`headless=true`), configurable via the `headless` system property.
- ⚙️ Applies Chromium launch args: `--no-sandbox`, `--disable-extensions`, `--disable-gpu`.
- 🆕 Creates a fresh `BrowserContext` and `Page` before each test (`@BeforeEach`).
- 🎥 Starts Playwright tracing (screenshots, snapshots, sources) for every test and saves a `.zip` trace file per test under `target/traces/` on teardown (`@AfterEach`).
- 🧹 Cleans up the browser and Playwright instance once per thread after all tests complete (`@AfterAll`).

### ⚙️ `HeadlessChromeOptions`
Implements Playwright JUnit's `OptionsFactory` to centrally configure browser launch options (headless mode, launch args, and the `data-test` attribute used for `getByTestId` locators).

### 📸 `ScreenshotManager`
Utility for capturing full-page screenshots during a test and attaching them directly to the Allure report via `Allure.addAttachment`.

---

## ⚡ Configuration

### 🔀 Parallel Execution (`junit-platform.properties`)
Tests run in parallel using a fixed thread pool:

```properties
junit.jupiter.execution.parallel.enabled=true
junit.jupiter.execution.parallel.mode.default=concurrent
junit.jupiter.execution.parallel.mode.classes.default=concurrent
junit.jupiter.execution.parallel.config.strategy=fixed
junit.jupiter.execution.parallel.config.fixed.parallelism=5
```

Adjust `fixed.parallelism` to control how many tests run concurrently.

### 📊 Allure Reporting (`allure.properties`)
```properties
allure.results.directory=target/allure-results
```

---

## ✅ Prerequisites

- ☕ JDK 17+
- 📦 Maven 3.8+
- 🌐 Playwright browser binaries (installed automatically on first run, or manually via the command below)

```bash
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"
```

---

## 🚀 Running Tests

Tests are executed via the Maven Failsafe plugin (naming convention: `*Test.java` / `*Tests.java`) during the `integration-test` phase, with the AspectJ weaver attached as a Java agent for Allure step/annotation support.

```bash
# Run the full integration test suite and generate an Allure report
mvn clean verify

# Run against a specific browser
mvn clean verify -Dbrowser=firefox

# Run in headed mode
mvn clean verify -Dheadless=false
```

> 💡 Note: `maven-surefire-plugin` has `skipTests` set to `true` — tests are run exclusively through Failsafe, not Surefire.

---

## 📊 Viewing the Allure Report

The `allure-maven` plugin generates the report automatically after the `post-integration-test` phase:

```bash
mvn allure:report
```

Or serve it directly:

```bash
mvn allure:serve
```

Report output is generated from results in `target/allure-results` and rendered into `target/site/allure-maven-plugin`.

---

## 🎲 Test Data

Sample/reference data used by tests lives under `src/test/resources/data/` (e.g. `sample-data.txt`). Datafaker is available on the classpath for generating dynamic test data (names, emails, addresses, etc.) at runtime.

---

## 🗒️ Notes

- 🏷️ Locators use the `data-test` attribute convention, configured both globally (`selectors().setTestIdAttribute`) and per-browser-context (`OptionsFactory`).
- 🔒 Each test gets an isolated `BrowserContext`/`Page`, so tests are independent and safe to parallelize.
- 🎬 Traces are saved per test to `target/traces/<sanitized-test-name>.zip` and can be opened with [Playwright Trace Viewer](https://trace.playwright.dev/).

---

## 🤝 Contributing

Contributions, issues, and suggestions are welcome. Feel free to open a PR or raise an issue.

---

## 📄 License

This project is for demonstration and learning purposes.
