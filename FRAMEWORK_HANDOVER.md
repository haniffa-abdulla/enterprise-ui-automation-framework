# Framework Handover Guide

This guide explains how the Enterprise UI Automation Framework works and how to run, maintain, and extend it. It needs no particular editor or AI tool: a JDK, a browser, and Git are enough.

**Contents**

1. [Project overview and objectives](#1-project-overview-and-objectives)
2. [Architecture and design](#2-architecture-and-design)
3. [Technology stack and versions](#3-technology-stack-and-versions)
4. [Folder structure](#4-folder-structure)
5. [Execution lifecycle](#5-execution-lifecycle)
6. [Page Object Model](#6-page-object-model)
7. [Driver and browser management](#7-driver-and-browser-management)
8. [Configuration and environments](#8-configuration-and-environments)
9. [Cucumber features, tags and steps](#9-cucumber-features-tags-and-steps)
10. [Test data](#10-test-data)
11. [Waits and synchronization](#11-waits-and-synchronization)
12. [Logging and exception handling](#12-logging-and-exception-handling)
13. [Screenshots and failure handling](#13-screenshots-and-failure-handling)
14. [Unit and integration tests](#14-unit-and-integration-tests)
15. [Local setup prerequisites](#15-local-setup-prerequisites)
16. [Maven commands](#16-maven-commands)
17. [Repository and branch](#17-repository-and-branch)
18. [GitHub Actions workflow](#18-github-actions-workflow)
19. [Secrets and variables](#19-secrets-and-variables)
20. [Manual tag-based runs](#20-manual-tag-based-runs)
21. [Execution summary and reports](#21-execution-summary-and-reports)
22. [Troubleshooting](#22-troubleshooting)
23. [Adding a page, feature and scenario](#23-adding-a-page-feature-and-scenario)
24. [Known limitations and future improvements](#24-known-limitations-and-future-improvements)
25. [Clean-clone setup and verification](#25-clean-clone-setup-and-verification)

---

## 1. Project overview and objectives

The framework automates browser tests with Java, Selenium, and Cucumber. Its objectives are to:

- keep reusable browser code separate from application-specific code;
- describe tests in readable Gherkin;
- run the same way on a laptop and in GitHub Actions;
- keep credentials out of the source code;
- produce reports that help explain a failure.

The reference application is the public [OrangeHRM demo](https://opensource-demo.orangehrmlive.com). The suite has 24 unit tests and 29 Cucumber scenarios: 28 for OrangeHRM and one framework check that needs no login.

## 2. Architecture and design

```mermaid
flowchart TD
    F[Feature files] --> S[Step definitions]
    R[TestRunner - JUnit 4] --> F
    H[Hooks] --> D[DriverFactory]
    S --> P[Page Objects]
    S --> C[TestContext]
    P --> B[BasePage]
    B --> U[WaitUtils and ElementUtils]
    D --> M[BrowserManager]
    M --> W[Selenium WebDriver]
    U --> W
    G[ConfigManager] --> M
    G --> H
    G --> U
```

| Layer | Package | Responsibility |
| :--- | :--- | :--- |
| Core | `com.automation.core` | Browser, configuration, waits, reporting, and utilities. Knows nothing about OrangeHRM. |
| Application | `com.automation.apps.orangehrm` | OrangeHRM configuration and Page Objects |
| Tests | `com.automation.stepdefinitions`, `hooks`, `runners` | Gherkin steps, assertions, setup, and cleanup |

Main design rules:

- Page Objects contain locators and actions. Assertions stay in step definitions.
- `core` never depends on `apps`.
- Each scenario gets its own browser and its own `TestContext`.

## 3. Technology stack and versions

| Component | Version |
| :--- | :--- |
| Java | 17 |
| Maven / Maven Wrapper | 3.9.16 / 3.4.0 |
| Selenium | 4.55.0 (includes Selenium Manager) |
| Cucumber JVM | 7.34.9 |
| JUnit | 4.13.2 |
| Surefire / Failsafe | 3.7.0 |
| Maven Compiler Plugin | 3.16.0 |
| ExtentReports Cucumber 7 adapter | 1.14.0 |
| Masterthought reporting plugin | 5.7.0 |
| SLF4J / Logback | 2.0.20 / 1.5.38 |
| Apache POI | 5.5.1 |

Versions are set in the `<properties>` section of `pom.xml`. TestNG is not used.

## 4. Folder structure

```text
.github/
  workflows/ui-automation-ci.yml     CI workflow
  scripts/test_summary.py            Writes the GitHub run summary
.mvn/wrapper/, mvnw, mvnw.cmd        Maven Wrapper
docker-compose.yaml                  Optional Selenium Grid
pom.xml                              Dependencies and build
src/main/java/com/automation/
  core/base/                         BasePage
  core/config/                       ConfigManager
  core/context/                      TestContext
  core/driver/                       DriverFactory, BrowserManager
  core/reporting/                    ExtentReportManager
  core/utils/                        Waits, elements, screenshots, data, Excel
  apps/orangehrm/                    OrangeHRM config and Page Objects
src/main/resources/logback.xml       Logging
src/test/java/com/automation/
  core/, apps/                       Unit tests (*Test.java)
  hooks/                             CoreHooks, OrangeHrmCleanupHooks
  runners/TestRunner.java            Cucumber entry point
  stepdefinitions/                   Gherkin steps
src/test/resources/
  config/                            Default and per-environment settings
  features/                          Gherkin features
target/                              Generated output, not in Git
```

## 5. Execution lifecycle

```mermaid
sequenceDiagram
    participant M as Maven
    participant T as TestRunner
    participant H as CoreHooks
    participant S as Steps and pages
    participant C as Cleanup hook
    M->>M: Compile and run unit tests (Surefire)
    M->>T: Start Cucumber (Failsafe)
    loop Each scenario
        T->>H: Before - start browser
        H->>S: Run steps
        S->>C: After, order 10 - delete test records
        C->>H: After, order 0 - screenshot on failure, close browser
    end
    M->>M: Generate Masterthought report
    M->>M: Fail the build if any scenario failed
```

If a unit test fails, Maven stops before the browser tests. The Masterthought report is configured to run before Failsafe fails the build, so it exists even when scenarios fail.

## 6. Page Object Model

Every page extends `BasePage`, which provides `driver`, `waitUtils`, `elementUtils`, and `logger`. Conventions:

- locators are `private static final By`, preferring stable CSS selectors;
- public methods describe user actions, such as `login(username, password)`;
- methods return values for steps to assert on;
- no Cucumber imports, assertions, or direct `WebDriver` creation.

`OrangeHrmLoginPage` is the simplest example. `OrangeHrmSideMenu` is a shared component used by several modules.

## 7. Driver and browser management

- `BrowserManager` builds browser options and creates the local or remote driver.
- `DriverFactory` stores one driver per thread and closes it safely.
- **Selenium Manager**, part of Selenium, finds a matching driver or downloads and caches it. No driver setup code is needed.

| Setting | Values | Default |
| :--- | :--- | :--- |
| `browser` | `chrome`, `edge`, `firefox` | `chrome` |
| `headless` | `true`, `false` | `false` |
| `execution.mode` | `local`, `grid` | `local` |
| `grid.url` | Grid address | `http://localhost:4444/wd/hub` |

If a network blocks driver downloads, install the driver yourself and put it on the `PATH`, or pass `-Dwebdriver.chrome.driver=<path>`.

The driver is stored per thread, but the suite runs one scenario at a time. Parallel runs have not been configured or tested.

## 8. Configuration and environments

`ConfigManager` uses the first value it finds:

1. `-Dkey=value`
2. an environment variable (`app.password` becomes `APP_PASSWORD`)
3. `config/environments/<env>.properties`
4. `config/config.properties`

To add an environment, create `config/environments/<name>.properties` and run with `-Denv=<name>`.

Use `-Dheadless=true` rather than a `HEADLESS` environment variable. A unit test checks the default value and would fail if that variable were set to `true`.

## 9. Cucumber features, tags and steps

| Module | Tag | Scenarios | Of which `@Smoke` |
| :--- | :--- | :--- | :--- |
| Login | `@Login` | 5 | 2 |
| Dashboard | `@Dashboard` | 3 | 1 |
| PIM | `@PIM` | 4 | 2 |
| Admin | `@Admin` | 6 | 3 |
| Leave | `@Leave` | 5 | 1 |
| Recruitment | `@Recruitment` | 5 | 2 |
| **All OrangeHRM** | `@Regression` | **28** | **11** |
| Framework check | `@Framework` | 1 | 1 |

- Tags are case-sensitive. Lowercase versions of these tags also exist and select the same scenarios.
- Module tags and `@Regression` are set on the Feature and inherited, so do not repeat them on scenarios.
- `@demo-data-dependent` marks two Leave scenarios that need existing demo records.
- Steps receive `TestContext` through their constructor (PicoContainer) and use it to share data within a scenario.

## 10. Test data

- `DataGeneratorUtils` creates unique synthetic names, IDs, and `example.com` email addresses.
- Created records use recognisable prefixes: `qaadmin_`, `QACand`, and `AutoFirst`.
- `OrangeHrmCleanupHooks` deletes only records that the scenario registered and that have those prefixes. Cleanup is best effort: it logs the result and never fails the scenario.
- `ExcelUtils` is an optional helper for spreadsheet data. No current scenario uses it.

## 11. Waits and synchronization

- `WaitUtils` wraps Selenium explicit waits. The default timeout is 15 seconds (`explicit.wait.timeout`).
- `ElementUtils` waits before each click or entry and retries stale elements up to twice.
- `waitForLoaderToDisappear` handles the OrangeHRM loading spinner.
- `Thread.sleep` and implicit waits are not used. Please keep it that way.

## 12. Logging and exception handling

- Logs go to the console and `target/logs/automation.log`, configured in `logback.xml`.
- Passwords are never logged.
- Missing configuration fails early with a message naming the setting to supply.
- `ElementUtils` adds the locator to Selenium errors so failures are easier to trace.

## 13. Screenshots and failure handling

When a scenario fails, `CoreHooks` takes a screenshot, attaches it to the Cucumber report, and saves it in `target/screenshots/`. If test records must be cleaned up first, `OrangeHrmCleanupHooks` captures the failure page before leaving it. The browser is closed in a `finally` block, so it closes even if the screenshot fails. Set `screenshot.on.failure=false` to turn screenshots off.

## 14. Unit and integration tests

| Type | Plugin | Files | Browser |
| :--- | :--- | :--- | :--- |
| Unit | Surefire | `**/*Test.java` | No |
| Cucumber | Failsafe | `**/TestRunner.java` | Yes |

Only classes with runnable tests should have names ending in `Test.java`. The run summary expects a report for each one, so an abstract or empty class with that name makes a good run show `UNDETERMINED`. Use a name such as `BaseTestSupport` instead.

## 15. Local setup prerequisites

- JDK 17, with `JAVA_HOME` pointing to it
- Git
- Google Chrome
- Internet access for the first run and for the demo site
- Python 3, only if you want to run the summary script locally
- Docker, only for Selenium Grid

Maven does not need to be installed. The wrapper downloads version 3.9.16 and checks it against a recorded checksum.

## 16. Maven commands

Linux or macOS:

```bash
export APP_USERNAME="<username>"
export APP_PASSWORD="<password>"

./mvnw clean test
./mvnw clean verify -Dheadless=true -Dcucumber.filter.tags="@Framework"
./mvnw clean verify -Dheadless=true -Dcucumber.filter.tags="@Regression"
./mvnw clean verify -Dheadless=true -Dcucumber.filter.tags="@Regression and @PIM"
```

Windows PowerShell:

```powershell
$env:APP_USERNAME = "<username>"
$env:APP_PASSWORD = "<password>"

.\mvnw.cmd clean test
.\mvnw.cmd clean verify "-Dheadless=true" "-Dcucumber.filter.tags=@Regression"
```

The first two bash commands need no login. The demo login is shown on the [demo login page](https://opensource-demo.orangehrmlive.com). Prefer environment variables over `-Dapp.password`, because `-D` values are written to the test report XML.

Useful extras:

- `-DfailIfNoTests=true` fails the run if a tag matches nothing.
- `-Dcucumber.execution.dry-run=true` checks that steps match without opening a browser.

## 17. Repository and branch

| Item | Value |
| :--- | :--- |
| Repository | `https://github.com/haniffa-abdulla/enterprise-ui-automation-framework` |
| Default branch | `sanitized-main` |
| CI workflow | `UI Automation CI` |

## 18. GitHub Actions workflow

```mermaid
flowchart LR
    A[Push, pull request or manual run] --> B{Pull request from a fork?}
    B -- Yes --> X[Skipped]
    B -- No --> C[Set up JDK 17 and check Chrome]
    C --> D[Check login is configured]
    D --> E[Run unit and Cucumber tests]
    E --> F[Upload reports]
    F --> G[Write summary]
```

- Runs on `ubuntu-latest` with headless Chrome.
- Runs wait for each other because they share one demo site.
- The job has read-only repository access.
- Reports and the summary are produced even when tests fail, and a failed test step still fails the job.
- Forks are skipped because GitHub does not give them the secret.
- The workflow uses the Maven installed on the runner, not the wrapper.

## 19. Secrets and variables

In GitHub, open **Settings > Secrets and variables > Actions** and add these at repository level:

| Name | Type |
| :--- | :--- |
| `APP_USERNAME` | Variable |
| `APP_PASSWORD` | Secret |

Never put the values in code, feature files, or documentation. Variables are not masked in logs; secrets are.

## 20. Manual tag-based runs

1. Open **Actions > UI Automation CI > Run workflow**.
2. Choose the branch.
3. Enter a tag expression without quotes, such as `@Login` or `@Regression and not @Smoke`.
4. Select **Run workflow**.

An empty field runs `@Regression`, as do pushes and pull requests. An expression that matches nothing fails the run.

## 21. Execution summary and reports

The run's **Summary** page shows scenario and unit test counts and an overall status:

| Status | Meaning |
| :--- | :--- |
| `SUCCESS` | Maven succeeded, at least one scenario passed, and the reports are complete |
| `FAILURE` | Maven failed, was cancelled, or did not run, or a test did not pass |
| `UNDETERMINED` | Maven succeeded, but the results could not be confirmed |

The downloadable artifact is kept for 14 days and contains `surefire-reports`, `failsafe-reports`, and `cucumber-reports`. Open `cucumber-reports/masterthought/cucumber-html-reports/overview-features.html` first.

These are created locally but not uploaded by CI: `target/extent-reports/`, `target/screenshots/`, and `target/logs/`. Failure screenshots are still included in the uploaded Cucumber reports.

## 22. Troubleshooting

| Problem | What to check |
| :--- | :--- |
| `OrangeHRM username is not configured` | Set `APP_USERNAME` and `APP_PASSWORD` in the same terminal |
| CI stops at "Check demo login is configured" | The variable or secret is missing, misspelled, or under the wrong tab |
| Login scenarios fail with "Invalid credentials" | Whether the demo login page now shows a different login |
| Timeouts or missing records | Whether the demo site is up; then rerun. Other people share its data. |
| Driver cannot be found or downloaded | Internet or proxy access; see section 7 |
| `No tests were executed` | The tag's spelling and letter case |
| PowerShell reports an unknown lifecycle phase | Quote the flag: `"-Dcucumber.filter.tags=@Login"` |
| `release version 17 not supported` | `JAVA_HOME` must point to JDK 17 |
| `Permission denied` for `./mvnw` | Run `chmod +x mvnw` |
| Summary shows `UNDETERMINED` | Read its Notes section; see section 14 |

## 23. Adding a page, feature and scenario

**1. Page Object** in `apps/orangehrm/pages/`. The selectors here are examples:

```java
public class OrangeHrmBuzzPage extends BasePage {

    private static final By POST_BUTTON = By.cssSelector("button[type='submit']");

    public OrangeHrmBuzzPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return elementUtils.isDisplayed(POST_BUTTON, Duration.ofSeconds(10));
    }
}
```

**2. Feature** in `src/test/resources/features/orangehrm/buzz.feature`:

```gherkin
@orangehrm @buzz @Buzz @Regression
Feature: OrangeHRM Buzz

  @smoke @Smoke @regression
  Scenario: Buzz page opens
    Given the user is logged in to OrangeHRM
    When the user opens the Buzz page
    Then the Buzz page should be displayed
```

**3. Steps** in `stepdefinitions/orangehrm/`. The login step already exists:

```java
public class OrangeHrmBuzzSteps {

    private final TestContext testContext;

    public OrangeHrmBuzzSteps(TestContext testContext) {
        this.testContext = testContext;
    }

    @Then("the Buzz page should be displayed")
    public void theBuzzPageShouldBeDisplayed() {
        assertTrue("Expected Buzz page", new OrangeHrmBuzzPage(testContext.getDriver()).isDisplayed());
    }
}
```

**4. Navigation:** add a method to `OrangeHrmSideMenu` and call it from the `When` step.

**5. Check and run:** use a dry run first, then `@Buzz`, then `@Regression`.

If the scenario creates records, use a recognisable prefix and register them for cleanup, as the PIM steps do.

To support another application, create `apps/<name>/` and matching steps, features, and an environment file. Do not change `core` for one application's needs.

## 24. Known limitations and future improvements

### Security advisories

Checked against the [OSV database](https://osv.dev) on 31 December 2026. The December 2026 upgrade reduced advisories from 52 to 4:

| Library | Advisory | Severity | Fixed in | Dependency path |
| :--- | :--- | :--- | :--- | :--- |
| `freemarker` 2.3.32 | CVE-2026-84939 | Critical | 2.3.35 | `extentreports-cucumber7-adapter` 1.14.0 → `extentreports` 5.1.0 → `freemarker` |
| `jsoup` 1.15.3 | CVE-2026-75140 | High | 1.23.2 | `extentreports-cucumber7-adapter` 1.14.0 → `extent-pdf-report` 2.12.0 → `jsoup` |
| `jsoup` 1.15.3 | CVE-2026-71497 | Moderate | 1.23.1 | Same as above |
| `log4j-api` 2.24.3 | CVE-2026-49844 | Moderate | 2.25.5 | `poi` 5.5.1 → `log4j-api` |

The practical risk is judged low, not zero. The FreeMarker issue needs an attacker-controlled locale, the jsoup issues need hostile XML or a custom HTML allow-list, and the Log4j issue affects JSON log messages. This project uses the libraries only to write its own reports and read its own test files. Do not use it to process untrusted files.

The versions were not overridden because the ExtentReports adapter has not been tested with newer ones. Its latest release dates from August 2023. Recheck these when a new adapter or POI version is adopted.

### Other limitations

- The demo site is public and shared, so its speed, data, and login can change.
- Edge, Firefox, Selenium Grid, macOS, and JDKs newer than 17 have not been tested with the current versions.
- `docker-compose.yaml` uses `latest` images, so Grid behaviour can change over time.
- `@Regression` is the default in both the workflow and `test_summary.py`. Change both together.
- The summary script does not support Surefire `<excludes>`.
- Cucumber's JUnit 4 runner is deprecated. It works, but shows a compiler warning.
- The repository has no licence, so others have no stated permission to reuse the code.

### Possible future work

1. Move to the JUnit Platform and Cucumber 8 together, and choose a replacement for the ExtentReports adapter.
2. Test on a newer Java LTS version.
3. Pin the Selenium Grid image versions.
4. Host a private OrangeHRM instance for stable data and parallel runs.

## 25. Clean-clone setup and verification

```bash
git clone -b sanitized-main https://github.com/haniffa-abdulla/enterprise-ui-automation-framework.git
cd enterprise-ui-automation-framework
./mvnw --version
./mvnw clean test
./mvnw clean verify -Dheadless=true -DfailIfNoTests=true -Dcucumber.filter.tags="@Framework"
```

On Windows, use `.\mvnw.cmd` and quote the `-D` flags. If the repository is private, sign in to GitHub when Git asks.

Expected results:

| Step | Result |
| :--- | :--- |
| `--version` | Maven 3.9.16 and Java 17 |
| `clean test` | 24 tests, 0 failures |
| `@Framework` | 1 scenario passed |
| `@Login`, with the login set | 5 scenarios passed |
| `@Regression`, with the login set | 28 scenarios passed |

### Verification record

Checked on 31 December 2026 on Windows 11 with JDK 17.0.7 and headless Chrome 159.

| Check | Result |
| :--- | :--- |
| Unit tests | 24 of 24 passed in every run |
| `@Framework` | 1 of 1 passed, with no login set |
| `@Regression`, upgraded versions, run 1 | **27 of 28 passed** |
| `@Regression`, upgraded versions, run 2 (fresh clone) | **26 of 28 passed** |
| `@Regression`, original versions, for comparison | 28 of 28 passed |
| `@Regression`, upgraded versions, run 3 | 28 of 28 passed |
| HTML, Extent and Masterthought reports | Generated |
| Execution summary script | Counts matched the test results, including the failed runs |
| Workflow lint (actionlint 1.7.12) | Clean, apart from the `queue: max` line, which that version does not recognise and which was left out of the check |

The three failures were in different scenarios, and each passed in run 3:

| Scenario | What the screenshot showed |
| :--- | :--- |
| Logged-in user information is visible on the dashboard | The demo site returned HTTP 500 after login |
| Open a test-created user record, update account status | The page's loading spinner never finished after Save |
| Open an available leave record | An empty Leave List and an "Unexpected Error" message from the site |

These point to the shared demo site rather than the upgrades, but they show that a
full regression can fail intermittently. Check the failure screenshot before
changing code.

The fresh-clone check used a new clone plus the upgrade changes, which were not yet
committed. It started with empty Maven and driver caches and no installed Maven or
ChromeDriver on the `PATH`.

**Not tested with the upgraded versions:** GitHub Actions or any Linux machine,
macOS, Edge, Firefox, Selenium Grid, a visible (non-headless) browser, and JDKs
newer than 17.
