# Request Module Coverage

Last updated: 2026-05-12

## Module Summary

- Module: `Request`
- Main page: `/request/`
- Core sections observed in code:
  - `HAUL`
  - `MAINTENANCE`
- Primary source files:
  - [RequestPage.java](/Users/ditsdev/novaassure-automation/src/main/java/com/dits/novaassure/pages/RequestPage.java:1)
  - [RequestPageTest.java](/Users/ditsdev/novaassure-automation/src/test/java/com/dits/novaassure/request/tests/RequestPageTest.java:1)
  - [testng-request.xml](/Users/ditsdev/novaassure-automation/testng-request.xml:1)

## Current Automation Snapshot

- Dedicated module suite exists: `testng-request.xml`
- Included in UI suite: `testng-ui.xml`
- Not currently included in full regression: `testng-all.xml`
- Test class present: `RequestPageTest`
- Page object present: `RequestPage`
- Total test methods defined in `RequestPageTest`: `38`
- Enabled tests: `35`
- Disabled tests: `3`
- Disabled area:
  - inline status update for HAUL and MAINTENANCE depends on guaranteed `PENDING` rows in dev data

### Coverage Readout

- Strong coverage:
  - page navigation
  - section visibility
  - modal smoke checks
  - basic submit smoke for HAUL and MAINTENANCE
  - basic data/header presence
- Partial coverage:
  - request status edit flows
  - negative validation
  - resiliency after refresh/navigation
- Weak or missing coverage:
  - actual column filter behavior
  - sorting behavior
  - date field behavior
  - notify user selection behavior
  - confirmation/toast content validation
  - request creation result verification in table after submit

Approximate functional automation coverage: `~60%`

This estimate is based on current business scope visible in the module, not only raw test count.

## Manual Test Cases

| ID | Scenario | Preconditions | Steps | Expected Result | Priority |
|---|---|---|---|---|---|
| REQ-MAN-001 | Open Request page from sidebar | User logged in | Click `Request` in sidebar | `/request/` opens and page loads correctly | P1 |
| REQ-MAN-002 | Direct URL access to Request page | User session valid | Open `/request/` directly | HAUL and MAINTENANCE sections load | P1 |
| REQ-MAN-003 | Breadcrumb visibility | Request page loaded | Observe breadcrumb/page label | `Request` label is visible | P3 |
| REQ-MAN-004 | HAUL section layout | Request page loaded | Observe HAUL grid | HAUL section and expected columns are shown | P1 |
| REQ-MAN-005 | MAINTENANCE section layout | Request page loaded | Observe MAINTENANCE grid | MAINTENANCE section and expected columns are shown | P1 |
| REQ-MAN-006 | HAUL data presence | Test data available | Check HAUL table rows | At least one row is displayed or valid empty state shown | P2 |
| REQ-MAN-007 | MAINTENANCE data presence | Test data available | Check MAINTENANCE table rows | At least one row is displayed or valid empty state shown | P2 |
| REQ-MAN-008 | HAUL Add button opens modal | Request page loaded | Click HAUL `+` button | Shared Request modal opens | P1 |
| REQ-MAN-009 | MAINTENANCE Add button opens modal | Request page loaded | Click MAINTENANCE `+` button | Shared Request modal opens | P1 |
| REQ-MAN-010 | Request modal field visibility | Modal open | Verify Type, Asset, Request Date, Notify User(s), Submit | All required fields are visible | P1 |
| REQ-MAN-011 | Close modal without submit | Modal open | Click close icon | Modal closes and listing remains stable | P2 |
| REQ-MAN-012 | Submit valid HAUL request | Valid asset and user data available | Open HAUL modal, choose asset, submit | Request is accepted without error | P1 |
| REQ-MAN-013 | Submit valid MAINTENANCE request | Valid asset and user data available | Open MAINTENANCE modal, choose asset, submit | Request is accepted without error | P1 |
| REQ-MAN-014 | Submit without asset | Modal open | Click submit without selecting asset | Validation blocks submit or error is shown | P1 |
| REQ-MAN-015 | Notify User(s) selection | Modal open and users available | Select one or more users, submit | Selection is accepted and request submits correctly | P2 |
| REQ-MAN-016 | Request date input behavior | Modal open | Open date input and choose date | Date field accepts valid value and reflects selection | P2 |
| REQ-MAN-017 | HAUL status update to CANCELED | A HAUL row is `PENDING` | Click status chip, select `CANCELED` | Status updates and no error occurs | P1 |
| REQ-MAN-018 | HAUL status update to COMPLETED | A HAUL row is `PENDING` | Click status chip, select `COMPLETED` | Status updates and no error occurs | P1 |
| REQ-MAN-019 | MAINTENANCE status update to CANCELED | A MAINTENANCE row is `PENDING` | Click status chip, select `CANCELED` | Status updates and no error occurs | P1 |
| REQ-MAN-020 | Status option list integrity | At least one `PENDING` row exists | Open status dropdown | Allowed values appear correctly | P2 |
| REQ-MAN-021 | HAUL column filter application | Filterable data present | Open filter on a HAUL column, select value, apply | Table updates according to filter | P2 |
| REQ-MAN-022 | MAINTENANCE column filter application | Filterable data present | Open filter on a MAINTENANCE column, select value, apply | Table updates according to filter | P2 |
| REQ-MAN-023 | Column sorting | Sortable data present | Click column sort/header actions | Data order changes correctly | P3 |
| REQ-MAN-024 | Page stability after browser refresh | Request page loaded | Refresh browser | Both sections reload without error | P2 |
| REQ-MAN-025 | Page stability after leaving and returning | Request page loaded | Navigate away and return | Page remains usable and sections load | P2 |
| REQ-MAN-026 | Error toast handling | Invalid action performed | Trigger failure path | Meaningful error feedback appears when expected | P2 |

## Automation Coverage

### Already Automated

Navigation and page structure:

- URL verification
- HAUL section visibility
- MAINTENANCE section visibility
- breadcrumb visibility
- direct URL navigation
- no error toast on initial load

HAUL table smoke:

- row count > 0
- known asset visibility
- status chips present
- status values belong to allowed set
- at least one `CANCELED` row visible

MAINTENANCE table smoke:

- row count > 0
- status chips present
- status values belong to allowed set
- at least one `CANCELED` row visible

Add-Request modal smoke:

- HAUL add button opens modal
- MAINTENANCE add button opens modal
- modal field visibility
- modal close behavior
- submit with first available asset for both HAUL and MAINTENANCE
- negative submit without asset

Resiliency/basic structure:

- expected HAUL headers present
- expected MAINTENANCE headers present
- page remains stable after navigating away and back
- both section add buttons open modal
- page remains stable after refresh

### Present In Code But Not Reliably Active Yet

- HAUL inline status update to `CANCELED`
- HAUL inline status update to `COMPLETED`
- MAINTENANCE inline status update to `CANCELED`

These tests exist but are disabled because current dev data does not guarantee a usable `PENDING` row.

### Good Candidates For Automation Next

- verify request creation actually adds/updates a row in the correct section
- validate selected request type in the modal
- validate request date field interaction and persistence
- validate Notify User(s) selection behavior
- validate confirmation dialog behavior when status changes
- validate success toast text/content, not only absence of error toast
- validate HAUL and MAINTENANCE column filter behavior using existing page helpers
- validate sorting behavior for key columns
- validate empty-state behavior when environment has no records
- validate duplicate/rapid repeated submit handling

### Lower Priority Or More Environment-Dependent

- cross-user notification delivery verification
- exact backend side effects beyond UI confirmation
- deep date edge cases if the widget behavior is unstable across environments

## Current Automated vs Pending Coverage

### Automated Now

- `35` enabled tests are currently defined in `RequestPageTest`
- Coverage is strongest around smoke/regression confidence for page load and modal presence

### Pending / Partial

- `3` status-edit tests are defined but disabled
- filter methods exist in `RequestPage`, but no actual filter-behavior assertions currently use them
- sort behavior is not automated
- submit flows do not yet verify the resulting record in-table after creation
- modal field interactions are mostly visibility-level, not full business validation

## Reuse Opportunities

### Common Methods Already Reused Well

From `RequestPage`:

- `openRequestPageFromSidebar()`
- `navigateToRequestPage()`
- `clickAddHaulRequest()`
- `clickAddMaintenanceRequest()`
- `selectFirstAvailableAsset()`
- `submitRequestModal()`
- `closeRequestModal()`
- `updateLatestPendingHaulRequestStatus(...)`
- `updateLatestPendingMaintenanceRequestStatus(...)`

Shared framework reuse:

- `BaseTest` for setup/teardown
- `DriverFactory` for browser/config bootstrapping
- `ElementUtils` for safe click/waits
- `ExtentReportListener` for reporting

### Good Refactor Candidates

- repeated status-chip lookup logic for HAUL and MAINTENANCE can be reduced further into one internal helper
- repeated header-verification logic in the test can move into a reusable page method
- repeated raw sleeps in Request module flows should gradually move toward wait helpers or `Constants.Waits`

### Keep In Page Object

- request module table row locators
- request modal business interactions
- status change business flows
- request-specific filter helpers

## Risks, Assumptions, and Dependencies

- Current tests rely on dev data such as asset `radar 1`
- Status-change automation depends on guaranteed `PENDING` rows
- `selectFirstAvailableAsset()` is convenient but can make tests data-dependent and less deterministic
- Request creation tests currently prove smoke success mainly via no error toast, not end-state table validation
- Page object still uses several `sleep(...)` pauses, which may affect stability across slower environments
- Full regression suite currently does not include the Request module, so full-suite visibility is lower than UI-suite visibility

## Suggested Next Automation Priorities

1. Enable the status-edit tests by creating or controlling `PENDING` request data in setup.
2. Add end-state verification after HAUL and MAINTENANCE request creation.
3. Convert column filter helpers into real filter-behavior tests.
4. Add sorting coverage for key columns.
5. Replace the most fragile raw waits in `RequestPage` with stronger explicit synchronization.
6. Add Request module to `testng-all.xml` once the unstable parts are hardened.

## Recommended Artifact Usage

Use this file when the Request module is discussed for:

- QA coverage review
- regression planning
- automation gap tracking
- Jira story handoff
- identifying reuse/refactor work before extending the module
