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
- `-Dconfig.file=/absolute/path/to/config.properties`

### Environment Variable Support

- `NOVAASSURE_URL`
- `NOVAASSURE_EMAIL`
- `NOVAASSURE_PASSWORD`
- `NOVAASSURE_BROWSER`
- `NOVAASSURE_HEADLESS`
- `NOVAASSURE_API_BASE_URL`
- `NOVAASSURE_SMTP_PASSWORD`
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
