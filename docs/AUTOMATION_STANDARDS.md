# NovaAssure Automation Standards

This document defines the default implementation rules for new automation work in this repository.

## Purpose

The goal is to make new UI and API stories follow the same structure every time:

- same package layout
- same naming style
- same reuse rules
- same reporting and suite registration
- same environment-driven execution

If a Jira story does not explicitly require a different approach, follow this document.

## Current Framework Baseline

The repository already uses these core building blocks:

- Maven + TestNG execution
- Selenium UI automation
- REST Assured API automation
- Page Object Model for UI modules
- shared config via `ConfigManager`
- shared driver setup via `DriverFactory`
- shared test bootstrap via `BaseTest`
- shared UI helpers via `ElementUtils`
- shared constants via `Constants`
- Extent reporting via `ExtentReportListener`

## Standard Project Structure

Use the existing package organization unless there is a strong reason to change it.

- UI pages: `src/main/java/com/dits/novaassure/pages`
- utilities: `src/main/java/com/dits/novaassure/utilities`
- constants: `src/main/java/com/dits/novaassure/constants`
- listeners: `src/main/java/com/dits/novaassure/listener`
- driver/config support: `src/main/java/com/dits/novaassure/driverfactory`, `config`
- UI tests: `src/test/java/com/dits/novaassure/<module>/tests`
- shared base test: `src/test/java/com/dits/novaassure/base`
- suite XML files: project root
- documentation: `docs/`

## Default Rules For New UI Stories

For every new UI story:

1. Add or update a page object in `pages`.
2. Put module behavior in the page class, not directly in the test.
3. Keep locators close to the page logic they support.
4. Add a test class under the correct module package.
5. Reuse existing helpers before creating new ones.
6. Add the test to the proper TestNG suite when it is stable enough to run there.

## Default Rules For New API Stories

For every new API story:

1. Keep request setup and common auth handling reusable.
2. Keep endpoint-specific assertions inside the relevant test class or a focused helper.
3. Use environment-driven base URLs and credentials.
4. Document coverage in `docs/api-test-matrix.md` when endpoint automation is added.

## Test Class Standards

Each new test class should:

- extend `BaseTest`
- keep environment and fixture setup in `@BeforeClass`
- use readable `@Test` descriptions
- fail with clear messages
- keep assertions in the test, but move page interactions into page objects
- capture screenshots on failure for UI flows when appropriate

## Page Object Standards

Page objects should:

- model one page or one tightly related page area
- expose business-level actions such as `openRequestPageFromSidebar()` rather than low-level raw click sequences in tests
- keep helper methods `private` unless reused externally
- avoid returning Selenium details to tests unless needed
- use shared waits and common utilities where possible

## Locator Standards

- Prefer stable locators based on visible text, unique attributes, role, title, or semantic structure.
- Avoid brittle absolute XPaths.
- If a locator is module-specific, keep it in that page class.
- If a locator pattern is reused broadly, consider a shared helper rather than copying it.

## Wait Strategy

Preferred order:

1. explicit waits
2. utility-based wait helpers
3. short, named sleep constants only when UI animation or third-party behavior makes it necessary

Rules:

- do not hardcode new raw `Thread.sleep(...)` values when a wait helper or `Constants.Waits` value can be used
- always wait for page/panel state changes around PrimeNG interactions
- keep synchronization logic in page objects or utilities, not spread through tests

## Configuration Standards

All environment-sensitive values should come from configuration, not hardcoded secrets.

Supported sources already include:

- `src/test/resources/config/config.properties`
- `-D...` system properties
- `NOVAASSURE_...` environment variables
- `.env` for local-only execution

Do not commit real credentials.

## Reporting Standards

- keep `@Test(description = "...")` meaningful because Extent report uses it
- maintain readable test names
- keep failure messages specific enough to identify what broke

## Suite Standards

Use the existing suite layout:

- `testng-all.xml` for broad/default coverage
- `testng-ui.xml` for UI regression
- `testng-api.xml` for API coverage
- module-specific suites when needed, such as request or tracking

Only add unstable work to a suite when it is ready to run repeatedly.

## Definition Of Done For A New Story

A story is considered automation-ready when:

- page object changes are added or updated
- tests are added with clear assertions
- common logic is reused or extracted
- configuration remains environment-safe
- suite registration is handled if needed
- execution is compile-safe
- documentation is updated if the story changes framework conventions or adds new endpoint coverage

## Review Checklist

Before considering automation complete, verify:

- no duplicated locators or helpers without a reason
- no hardcoded secrets
- no unnecessary sleeps
- no business flow buried directly in tests
- test names and descriptions are readable
- assertions validate behavior, not only visibility
- common methods are extracted when reused across modules
