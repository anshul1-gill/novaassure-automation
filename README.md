# NovaAssure Automation

NovaAssure Automation is a Maven-based UI and API test framework built using Selenium, TestNG, and REST Assured.

```bash
mvn clean test
```

The above command runs the default `testng-all.xml` suite.

## Prerequisites

- Java 17
- Maven 3.9+
- Google Chrome or Microsoft Edge (for UI execution)
- Access to the target NovaAssure environment

## Project Structure

- `pom.xml` - Maven build configuration and default suite setup
- `testng-all.xml` - Default regression suite
- `testng-api.xml` - API test suite
- `testng-ui.xml` - UI test suite
- `src/test/resources/config/config.properties.example` - sample runtime configuration
- `reports/TestExecutionReport.html` - Execution report generated after test run
- `docs/AUTOMATION_STANDARDS.md` - framework authoring standards
- `docs/STORY_TO_TEST_GUIDE.md` - Jira story to automation workflow
- `docs/REUSE_RULES.md` - shared code placement rules
- `docs/MODULE_COMPLETION_TEMPLATE.md` - standard module QA coverage output template

## Quick Start

1. Clone the repository and navigate to the project root.
2. Create a local config file:

```bash
mkdir -p src/test/resources/config
cp src/test/resources/config/config.properties.example src/test/resources/config/config.properties
```

3. Update `src/test/resources/config/config.properties` with required environment details (URL, credentials, etc.).
4. Run the test suite:

```bash
mvn clean test
```

If running from outside the project root:

```bash
mvn -f /absolute/path/to/pom.xml clean test
```

## Runtime Configuration (Command Line)

Configuration values can be passed directly during execution:

```bash
mvn clean test -Durl=https://fleet.your-environment.com/ -Demail=user@example.com -Dpassword=your-password -Dbrowser=chrome -Dheadless=true
```

### Supported Runtime Parameters

- `-Durl`
- `-Demail`
- `-Dpassword`
- `-Dbrowser`
- `-Dheadless`
- `-Dapi.baseUrl`
- `-Dsmtp.password`
- `-Djira.enabled`
- `-Djira.baseUrl`
- `-Djira.email`
- `-Djira.apiToken`
- `-Djira.issueKey`
- `-Dconfig.file=/absolute/path/to/config.properties`

### Environment Variable Support

- `NOVAASSURE_URL`
- `NOVAASSURE_EMAIL`
- `NOVAASSURE_PASSWORD`
- `NOVAASSURE_BROWSER`
- `NOVAASSURE_HEADLESS`
- `NOVAASSURE_API_BASE_URL`
- `NOVAASSURE_SMTP_PASSWORD`
- `NOVAASSURE_JIRA_ENABLED`
- `NOVAASSURE_JIRA_BASE_URL`
- `NOVAASSURE_JIRA_EMAIL`
- `NOVAASSURE_JIRA_API_TOKEN`
- `NOVAASSURE_JIRA_ISSUE_KEY`
- `NOVAASSURE_CONFIG_FILE`

### Optional `.env` (Local Only)

If you prefer `.env` files locally, you can use the provided `.env.example` as a template and export variables from it (or load it via your IDE/tooling). Do not commit `.env`.

## Suite Execution

Run all tests:

```bash
mvn clean test
```

Run API tests only:

```bash
mvn clean test -DsuiteXmlFile=testng-api.xml
```

Run UI tests only:

```bash
mvn clean test -DsuiteXmlFile=testng-ui.xml
```

Run Manage Alert Revamp API tests:

```bash
mvn clean test -DsuiteXmlFile=testng-api.xml -Drun.manageAlertRevamp=true
```

## Execution Notes

- Run commands from the project root where `pom.xml` is located.
- UI tests require valid application URL and credentials.
- API tests require the target environment to be accessible.
- `ManageAlertRevampApiTest` is disabled by default due to current server-side (`500`) responses.
- When `headless=true` is enabled, browser execution runs without UI.

## Reports

After execution, reports are available at:

- `reports/TestExecutionReport.html`
- `target/surefire-reports/`
- `test-output/`

## Authoring Standards

For new automation work, use the repo standards:

- `docs/AUTOMATION_STANDARDS.md`
- `docs/STORY_TO_TEST_GUIDE.md`
- `docs/REUSE_RULES.md`
- `docs/MODULE_COMPLETION_TEMPLATE.md`

These documents define how new Jira stories should be converted into tests, how to keep the same code architecture, and when to reuse logic through page objects, utilities, or constants.

## Jira Integration

Phase 1 Jira integration is optional and disabled by default.

Current Phase 1 capabilities:

- publish per-test result comments to a Jira issue
- attach failure screenshots
- attach the final Extent report at suite finish

Ways to map a test to Jira:

- set a global `jira.issueKey` in config for the whole run
- or annotate a test class/method with `@JiraIssue("PROJECT-123")`

When `jira.enabled=true`, the listener publishes through Jira automatically after each test result.

## Docker (One-Command Execution)

This project can be run in a standardized Docker environment so the client can execute the suite without installing Java/Maven/Chrome locally.

### Prerequisites

- Docker Desktop (or Docker Engine + Compose)

### Setup

1. Create a local `.env` file (do not commit it):

```bash
cp .env.example .env
```

2. Update `.env` with the correct environment URL/credentials.

### Run (UI + API)

```bash
docker compose up --build --abort-on-container-exit
```

By default this runs `testng-all.xml`. To run a specific suite:

```bash
SUITE_XML_FILE=testng-ui.xml docker compose up --build --abort-on-container-exit
```

Notes:
- Docker UI execution uses a Selenium Standalone Chrome container and RemoteWebDriver.
- Reports will be written to `reports/`, `test-output/`, and `target/` on your machine via volume mounts.
