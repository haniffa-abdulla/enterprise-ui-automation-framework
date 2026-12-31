# Enterprise UI Automation Framework

[![UI Automation CI](https://github.com/haniffa-abdulla/enterprise-ui-automation-framework/actions/workflows/ui-automation-ci.yml/badge.svg?branch=sanitized-main)](https://github.com/haniffa-abdulla/enterprise-ui-automation-framework/actions/workflows/ui-automation-ci.yml)

A modular, reusable Java 17, Selenium WebDriver 4, and Cucumber 7 BDD UI automation framework designed for scalable, application-independent enterprise test automation.

The framework cleanly separates **generic core infrastructure** (`com.automation.core.*`) from **application-specific modules** (`com.automation.apps.<app>.*`), using **OrangeHRM Demo** (`https://opensource-demo.orangehrmlive.com`) as its initial reference application.

For the full design, setup, and maintenance guide, see [FRAMEWORK_HANDOVER.md](FRAMEWORK_HANDOVER.md).

---

## Architecture & Directory Structure

```text
.
├── pom.xml                                  # Maven build, Surefire (unit) & Failsafe (BDD) plugins
├── mvnw, mvnw.cmd, .mvn/                    # Maven Wrapper (downloads Maven 3.9.16 on first use)
├── FRAMEWORK_HANDOVER.md                   # Design, setup, and maintenance guide
├── .github/                                # CI workflow and test summary script
├── docker-compose.yaml                      # Local Selenium Grid 4 Hub + Chrome/Edge nodes
├── .gitignore                               # Build, report, log, and local secret-override ignores
└── src/
    ├── main/
    │   ├── java/com/automation/
    │   │   ├── core/                        # Application-independent reusable core framework
    │   │   │   ├── base/                    # BasePage
    │   │   │   ├── config/                  # ConfigManager (precedence: -D > ENV > env.props > default)
    │   │   │   ├── context/                 # Scenario-scoped TestContext (PicoContainer DI)
    │   │   │   ├── driver/                  # ThreadLocal DriverFactory & BrowserManager
    │   │   │   ├── reporting/               # ExtentReportManager
    │   │   │   └── utils/                   # WaitUtils, ElementUtils, ScreenshotUtils, ExcelUtils, DataGeneratorUtils
    │   │   └── apps/orangehrm/              # Reference target application (isolated from core)
    │   │       ├── config/                  # OrangeHrmConfig
    │   │       └── pages/                   # Login, Dashboard, SideMenu, PIM, Admin, Leave, Recruitment Page Objects
    │   └── resources/
    │       └── logback.xml                  # Structured console + rolling file logging
    └── test/
        ├── java/com/automation/
        │   ├── core/                        # Unit tests for core utilities & config
        │   ├── apps/orangehrm/config/       # Unit tests for OrangeHRM config resolution
        │   ├── hooks/                       # Generic CoreHooks (browser lifecycle & failure screenshots)
        │   ├── runners/                     # JUnit 4 Cucumber TestRunner
        │   └── stepdefinitions/
        │       ├── framework/               # Application-independent smoke verification steps
        │       └── orangehrm/               # Login, Dashboard, PIM, Admin, Leave, Recruitment steps
        └── resources/
            ├── config/
            │   ├── config.properties        # Default browser, timeout, Grid, and reporting config
            │   └── environments/            # Environment-specific properties (credentials intentionally blank)
            ├── features/
            │   ├── framework/               # Generic framework smoke feature
            │   └── orangehrm/               # OrangeHRM BDD feature files
            ├── cucumber.properties          # Cucumber runtime properties
            ├── extent.properties            # ExtentReports Spark configuration
            ├── spark-config.xml             # Extent Spark visual theme configuration
            └── testdata/                    # Optional external Excel/data files
```

---

## Technology Stack

| Component | Technology / Version |
| :--- | :--- |
| Language | Java 17 (`maven-compiler-plugin` `<release>17</release>`) |
| Build Tool | Maven Wrapper `3.4.0` with Apache Maven `3.9.16` |
| UI Automation | Selenium WebDriver `4.55.0`, with built-in Selenium Manager for browser drivers |
| BDD & DI | Cucumber `7.34.9` (`cucumber-java`, `cucumber-junit`, `cucumber-picocontainer`) |
| Test Execution | JUnit `4.13.2` + Maven Surefire `3.7.0` (unit) + Maven Failsafe `3.7.0` (BDD) |
| Reporting | Cucumber HTML/JSON/JUnit XML + Masterthought `5.7.0` + ExtentReports Cucumber 7 adapter `1.14.0` |
| Logging | SLF4J `2.0.20` + Logback `1.5.38` |
| Test Data | `DataGeneratorUtils` + optional Apache POI `5.5.1` (`ExcelUtils`) |

---

## Prerequisites & Setup

1. **JDK 17**. This is the tested version; newer JDKs have not been tested.
2. **Maven**: no installation needed. Use the included wrapper, `./mvnw` (Linux/macOS) or `.\mvnw.cmd` (Windows). An installed Maven 3.9+ also works.
3. **Browser**: Google Chrome is the tested browser. Microsoft Edge, Mozilla Firefox, and Selenium Grid (Docker) are supported in code but were not tested with the current versions.
4. **Internet access** on first run, to download Maven, dependencies, and, if needed, the browser driver.

### Quick Start

```bash
git clone -b sanitized-main https://github.com/haniffa-abdulla/enterprise-ui-automation-framework.git
cd enterprise-ui-automation-framework

# Unit tests; no browser or login needed
./mvnw clean test

# One browser scenario; no login needed
./mvnw clean verify -Dheadless=true -Dcucumber.filter.tags="@Framework"
```

On Windows PowerShell, use `.\mvnw.cmd` and quote dotted flags: `.\mvnw.cmd clean verify "-Dheadless=true" "-Dcucumber.filter.tags=@Framework"`. In every `mvn` command below, you can replace `mvn` with the wrapper.

Configure `JAVA_HOME` to point to your JDK 17 installation and verify your toolchain:

```bash
# Linux / macOS
export JAVA_HOME=/path/to/jdk-17
export PATH="$JAVA_HOME/bin:$PATH"

# Windows PowerShell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

java -version
./mvnw --version    # Windows: .\mvnw.cmd --version
```

---

## Configuration & Externalized Credentials

`ConfigManager` resolves configuration using strict precedence (highest to lowest):

1. JVM system properties (`-Dkey=value`)
2. OS environment variables (`APP_USERNAME`, `APP_PASSWORD`, `BROWSER`, `HEADLESS`, `EXECUTION_MODE`, `GRID_URL`, `ENV`)
3. Environment properties file (`src/test/resources/config/environments/<env>.properties`)
4. Default properties file (`src/test/resources/config/config.properties`)

### Supplying Application Credentials Securely

Committed environment files (`orangehrm-demo.properties`) intentionally leave credential fields blank. Always supply credentials externally at runtime—**never commit credentials to Git or feature files**.

**Option 1 — JVM System Properties (CLI):**

```bash
mvn verify -Dcucumber.filter.tags="@orangehrm" \
  -Dapp.username="<username>" \
  -Dapp.password="<password>"
```

*(In PowerShell, wrap dotted `-D` flags in double quotes: `"-Dcucumber.filter.tags=@orangehrm"`.)*

**Option 2 — Environment Variables (recommended for CI/CD):**

```bash
export APP_USERNAME="<username>"
export APP_PASSWORD="<password>"
mvn verify -Dcucumber.filter.tags="@orangehrm"
```

---

## Browser, Headless & Selenium Grid Execution

### Local Browser Selection

Supported browsers: `chrome` (default), `edge`, `firefox`.

```bash
mvn verify -Dcucumber.filter.tags="@smoke" -Dbrowser=chrome
mvn verify -Dcucumber.filter.tags="@smoke" -Dbrowser=edge
mvn verify -Dcucumber.filter.tags="@smoke" -Dbrowser=firefox
```

### Headless Execution

```bash
mvn verify -Dcucumber.filter.tags="@orangehrm" -Dbrowser=chrome -Dheadless=true
```

### Selenium Grid Execution (Docker)

1. Start the local Selenium Grid 4 hub and browser nodes:

```bash
docker compose up -d
```

2. Run tests targeting the Grid hub (`http://localhost:4444/wd/hub` by default):

```bash
mvn verify -Dcucumber.filter.tags="@smoke" \
  -Dexecution.mode=grid \
  -Dgrid.url=http://localhost:4444/wd/hub \
  -Dbrowser=chrome \
  -Dheadless=true
```

3. Stop the Grid when finished:

```bash
docker compose down
```

---

## Maven Commands & Cucumber Tag Filtering

Surefire (`mvn test`) runs fast unit tests (`**/*Test.java`), while Failsafe (`mvn verify`) runs unit tests followed by the Cucumber BDD `TestRunner` and generates all reports (including Masterthought even when scenarios fail).

| Command | Description |
| :--- | :--- |
| `mvn clean test` | Compile and run all JUnit unit tests (no browser launched) |
| `mvn verify -Dcucumber.filter.tags="@framework"` | Run generic framework lifecycle smoke test |
| `mvn verify -Dcucumber.filter.tags="@smoke"` | Run smoke scenarios across all modules |
| `mvn verify -Dcucumber.filter.tags="@login"` | Run OrangeHRM Login scenarios |
| `mvn verify -Dcucumber.filter.tags="@dashboard"` | Run OrangeHRM Dashboard scenarios |
| `mvn verify -Dcucumber.filter.tags="@pim"` | Run OrangeHRM PIM Employee Management scenarios |
| `mvn verify -Dcucumber.filter.tags="@admin"` | Run OrangeHRM Admin System User Management scenarios |
| `mvn verify -Dcucumber.filter.tags="@leave"` | Run OrangeHRM Leave List & Details scenarios |
| `mvn verify -Dcucumber.filter.tags="@recruitment"` | Run OrangeHRM Recruitment Candidate scenarios |
| `mvn verify -Dcucumber.filter.tags="@orangehrm"` | Run all OrangeHRM application scenarios |
| `mvn verify -Dcucumber.filter.tags="@Regression"` | Run the regression suite (all OrangeHRM modules) |
| `mvn verify -Dcucumber.filter.tags="@framework or @orangehrm"` | Run every scenario: the regression suite plus the framework check |
| `mvn verify -Dcucumber.filter.tags="@smoke"` | Recommended PR smoke check: validates key flows and excludes `@demo-data-dependent` scenarios, but still depends on the shared demo site |
| `mvn verify -Dcucumber.filter.tags="@orangehrm and not @demo-data-dependent"` | OrangeHRM regression excluding Leave scenarios that need existing demo records |

> **Shared demo environment:** OrangeHRM scenarios run against a public site. Results can be affected by site availability, response times, shared test data, and other users, so a failure does not always indicate a framework defect.

### Regression Tag Strategy

| Tag | Level | Meaning |
| :--- | :--- | :--- |
| `@Regression` | Feature | Every scenario in the OrangeHRM feature files |
| `@Login`, `@Dashboard`, `@PIM`, `@Admin`, `@Leave`, `@Recruitment` | Feature | One module |
| `@Smoke` | Scenario (Feature for the framework check) | Key flows |
| `@Framework` | Feature | Browser lifecycle check with no application coverage, so it is not part of `@Regression` |
| `@demo-data-dependent` | Scenario | Needs existing records on the demo site |

- Scenarios inherit Feature tags, so do not repeat `@Regression` or a module tag on a scenario.
- Put experimental or non-regression scenarios in a separate feature file without `@Regression`; an inherited tag cannot be removed from one scenario.
- Tags are case-sensitive. The original lowercase tags (`@regression`, `@smoke`, `@login`, and so on) still work and select the same scenarios. When adding a scenario, include both `@smoke` and `@Smoke` if it is a smoke test, and `@regression` to match the existing ones.

Combine tags with `and`, `or`, `not`, and parentheses:

```bash
mvn clean verify -Dheadless=true -Dcucumber.filter.tags="@Regression"
mvn clean verify -Dheadless=true -Dcucumber.filter.tags="@Regression and @PIM"
mvn clean verify -Dheadless=true -Dcucumber.filter.tags="@Regression and not @Smoke"
```

Locally, leaving out `cucumber.filter.tags` runs every scenario, including the framework check.

---

## Test Data Strategy & Optional Excel Utilities

- **Synthetic Data Generation**: Use `DataGeneratorUtils` (`uniqueId`, `uniqueUsername`, `uniqueEmployeeId`, `uniqueEmail`) to create collision-resistant, clearly identifiable test records (`AutoFirst*`, `qaadmin_*`, `QACand*`, `@example.com`) without real personal information.
- **Scenario-Scoped Sharing**: Share generated identifiers between steps exclusively via PicoContainer-injected `TestContext` (zero static mutable state).
- **Read-Only Discovery**: For shared-demo read-only modules (such as Leave List), records are discovered dynamically rather than assuming hardcoded IDs or names; existing demo records are never modified, approved, rejected, or deleted.
- **Best-Effort Cleanup**: Explicit steps and the application-specific `OrangeHrmCleanupHooks` (`@After(value = "@orangehrm", order = 10)`) attempt to remove the Admin users (`qaadmin_*`), Recruitment candidates (`QACand*`), and PIM employees (`AutoFirst*`) created during execution, including after most mid-scenario failures. Prefix guards protect existing demo records. Success depends on the application's response and the shared environment, so some test records may remain; the hook logs each outcome without failing the scenario.

### Practical Example: Using `ExcelUtils` for Data-Driven Applications

`ExcelUtils` (`com.automation.core.utils.ExcelUtils`) is a stateless, thread-safe Apache POI utility supporting `.xlsx` and `.xls` workbooks, formula evaluation, blank-row skipping, and header-based column lookup. Excel is optional—use it only for workflows that genuinely benefit from spreadsheet-driven test data:

```java
import com.automation.core.utils.ExcelUtils;
import java.util.List;
import java.util.Map;

// Place workbooks under src/test/resources/testdata/
String workbookPath = "src/test/resources/testdata/orders.xlsx";

// 1. Read all non-empty data rows as List<Map<Header, Value>>
List<Map<String, String>> rows = ExcelUtils.getSheetDataAsMapList(workbookPath, "Orders");
for (Map<String, String> row : rows) {
    String customer = row.get("CustomerName");
    String total = row.get("CalculatedTotal"); // Excel formulas are evaluated automatically
}

// 2. Or read a single cell by row index and case-insensitive column header
String status = ExcelUtils.getCellDataByColumnName(workbookPath, "Orders", 1, "Status");
```

---

## Reports, Screenshots & Logs

All generated artifacts are written under `target/` (excluded from Git via `.gitignore`):

| Artifact | Location |
| :--- | :--- |
| Cucumber Built-in HTML | `target/cucumber-reports/cucumber.html` |
| Cucumber JSON | `target/cucumber-reports/Cucumber.json` |
| Cucumber JUnit XML | `target/cucumber-reports/cucumber.xml` |
| Masterthought HTML Report | `target/cucumber-reports/masterthought/cucumber-html-reports/overview-features.html` |
| ExtentReports Spark HTML | `target/extent-reports/ExtentSparkReport.html` |
| Failure Screenshots (PNG) | `target/screenshots/` (also embedded in Cucumber & Extent reports) |
| Execution Logs | `target/logs/automation.log` |

---

## GitHub Actions CI

The [`UI Automation CI`](.github/workflows/ui-automation-ci.yml) workflow compiles the project, runs the unit tests and the selected Cucumber scenarios (`@Regression` by default), uploads the reports, and writes a test execution summary.

**When it runs:** on pushes to `sanitized-main`, on pull requests targeting `sanitized-main`, and on demand. Runs queue one at a time because they share the public demo site.

**Environment:** `ubuntu-latest` with JDK 17 (Temurin), the runner's Maven, and Google Chrome stable in headless mode. Selenium Manager resolves the matching ChromeDriver. The workflow runs:

```bash
mvn --batch-mode --no-transfer-progress clean verify -Denv=orangehrm-demo -Dbrowser=chrome -Dheadless=true -DfailIfNoTests=true "-Dcucumber.filter.tags=<tag expression>"
```

### One-Time Setup

The OrangeHRM scenarios need the demo login, which is shown on the [demo login page](https://opensource-demo.orangehrmlive.com). In **Settings > Secrets and variables > Actions**, add:

| Name | Type | Notes |
| :--- | :--- | :--- |
| `APP_USERNAME` | Repository **variable** | Repository variables are not automatically masked like secrets. Never print `APP_USERNAME` or `APP_PASSWORD` in workflow logs. |
| `APP_PASSWORD` | Repository **secret** | Must remain in GitHub Secrets so GitHub masks its value and restricts access. |

**Fork pull requests:** GitHub does not provide repository secrets to pull requests opened from forks. To avoid failing on missing secrets without exposing credentials, the `ui-tests` job is skipped automatically for fork-originated pull requests. Pushes to `sanitized-main`, same-repository pull requests, and manual `workflow_dispatch` runs execute normally.

### Running It Manually

1. Open the **Actions** tab, select **UI Automation CI**, choose **Run workflow**, and pick the branch. GitHub shows this button only when the workflow file is on the repository's default branch.
2. In **Cucumber tag expression to execute**, enter an expression without surrounding quotes, or keep `@Regression`.
3. Choose **Run workflow**.

| Expression | Runs |
| :--- | :--- |
| `@Regression` | All OrangeHRM modules |
| `@Smoke` | Key flows and the framework check |
| `@Login` | Login scenarios |
| `@Regression and @PIM` | PIM regression scenarios |
| `@Regression and not @Smoke` | Regression scenarios that are not smoke tests |

| How the run starts | Scenarios selected |
| :--- | :--- |
| Push or pull request | Always `@Regression` |
| Manual, expression entered | The expression you entered |
| Manual, field empty | `@Regression` |

Unit tests run every time. If an expression matches no scenarios, for example because of a typo or the wrong letter case, the run fails instead of passing with nothing tested.

### Test Execution Summary

The job normally ends with a **Test Execution Summary**, even when tests fail. It may be missing if checkout fails or if GitHub cancels or stops the job before the summary step finishes. To see it, open the run in the **Actions** tab and scroll down its **Summary** page. It shows the branch, commit, tag expression, start time, Cucumber and unit test counts, duration, and overall status.

[`test_summary.py`](.github/scripts/test_summary.py) reads the reports Maven already creates:

| Result | Source |
| :--- | :--- |
| Scenario counts | `target/cucumber-reports/Cucumber.json` |
| Cucumber duration, and a check on the scenario total | `target/failsafe-reports/TEST-*.xml` |
| Unit test counts | `target/surefire-reports/TEST-*.xml` |
| Check that every unit test class has a report | Surefire `<includes>` in `pom.xml`, matched against `src/test/java` |

**How scenarios are counted:** each scenario counts once, using the most serious result among its hooks, background steps, and steps. A scenario with one failed step and several skipped steps counts as failed. Each example row of a Scenario Outline counts as one scenario.

| Overall status | Meaning |
| :--- | :--- |
| `SUCCESS` | Maven succeeded, at least one scenario passed, and every expected report was read and agrees |
| `FAILURE` | Maven failed, was cancelled, or did not run, or a report contains a failed, pending, or undefined test |
| `UNDETERMINED` | Maven succeeded, but no scenario passed, or a report, start time, or duration is missing, unreadable, or inconsistent |

Missing or unreadable reports normally show as **Not determined**. A report that can be read but is empty may show zero counts. In both cases the summary adds a warning, and the status is `UNDETERMINED` if Maven succeeded or `FAILURE` if it did not. The summary does not change the result of the job.

### Finding Reports and Investigating Failures

1. Open the run in the **Actions** tab, read the summary, and check which step failed.
2. Download `ui-test-reports-run-<number>-attempt-<attempt>` from the **Artifacts** section (kept for 14 days).
3. Open `cucumber-reports/masterthought/cucumber-html-reports/overview-features.html` for the failed scenario, its error, and its screenshot. Unit test results are in `surefire-reports/`.
4. If the error is a timeout or unexpected data, check that the demo site is up, then use **Re-run jobs**. A failure that repeats is more likely to be a framework or application change.

---

## Extending the Framework for a New Application

Follow these conventions to onboard a new application without modifying `com.automation.core.*`:

1. **Add Environment Configuration**: Create `src/test/resources/config/environments/<newapp>-qa.properties` with `app.base.url` and blank credential placeholders (`app.username=`, `app.password=`).
2. **Create Application Config Helper**: Add `src/main/java/com/automation/apps/<newapp>/config/<NewApp>Config.java` delegating to `ConfigManager`.
3. **Create Page Objects**: Place under `src/main/java/com/automation/apps/<newapp>/pages/`.
   - Extend `BasePage`.
   - Use `elementUtils` and `waitUtils` (no `Thread.sleep`).
   - Keep locators `private static final`; prefer stable CSS/accessible selectors.
   - Keep Page Objects free of Cucumber imports, JUnit assertions, and direct `WebDriver` creation.
4. **Create Step Definitions**: Place under `src/test/java/com/automation/stepdefinitions/<newapp>/`.
   - Inject `TestContext` via constructor (PicoContainer).
   - Keep all assertions in step definitions.
   - Retrieve the active browser via `DriverFactory.getDriver()` managed by `CoreHooks`.
5. **Create Feature Files**: Place under `src/test/resources/features/<newapp>/` with clear tags (`@<newapp>`, `@<module>`, `@Smoke`, `@Regression`).
6. **Execute**: Run `mvn verify -Denv=<newapp>-qa -Dcucumber.filter.tags="@<newapp>"`.

---

## Security Practices

- **No Hardcoded Secrets**: Never store passwords, API keys, tokens, or connection strings in source code, feature files, or committed `.properties` files.
- **No Password Logging**: Never log password fields or secret environment variables; keep `automation.log` free of sensitive values.
- **Synthetic Test Identities**: Use RFC 2606 domains (`example.com`) and synthetic identifiers for test data.
- **Known Advisories**: Four advisories remain in transitive reporting and Excel dependencies. See [section 24 of the handover guide](FRAMEWORK_HANDOVER.md#24-known-limitations-and-future-improvements).
- **Local Overrides Ignored**: `.gitignore` excludes `.env`, `*.local.properties`, `target/`, `screenshots/`, and `*.log`.
