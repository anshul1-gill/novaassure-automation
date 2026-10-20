# Republic Angular end-to-end automation

The Republic suite extends the existing Java 17 / Selenium / TestNG project. Every browser starts at `https://app.dev.novaassure.com/login`. Credentials are loaded by the existing `ConfigManager`; no credentials are embedded in Republic test sources.

## Run

From the automation repository:

```sh
mvn test -DsuiteXmlFile=testng-republic.xml -Dheadless=true -Djira.enabled=false
```

Only CRUD and its related validation:

```sh
mvn test -DsuiteXmlFile=testng-republic-crud.xml -Dheadless=true -Djira.enabled=false
```

Only assets:

```sh
mvn test -DsuiteXmlFile=testng-republic-assets.xml -Dheadless=true -Djira.enabled=false
```

`-o` may be added when Maven dependencies are already cached. Existing `-Dconfig.file`, account environment overrides, browser and Selenium Grid configuration remain available. Republic tests deliberately pin the dev application origin rather than inheriting the older fleet URL in the existing local configuration.

## Coverage boundaries

| Area | Implemented checks |
| --- | --- |
| Authentication | Login controls, required credentials, nonexistent account, successful login, protected routes, logout/session removal, recovery navigation, password visibility |
| Customer modules | 20 distinct module routes, expected routed component/content, no unexpected redirect, no visible error toast |
| Admin modules | 14 distinct routes after switching through the user menu |
| Create forms | 12 customer/admin form routes; required controls and locator metadata, without saving or sending invitations |
| Groups | Asset and Geofence types: create, detail reload, edit cancellation, rename/reload, search, delete cancellation, deletion/reload; required-name and dialog cancellation checks |
| Custom fields | Duplicate-label validation; create, read, rename and delete one uniquely named Assets custom field while preserving existing labels |
| Assets | Customer Vehicle/Mobile/Fixed CRUD and name validation; admin adds edit/delete cancellation, stored Type/Tracking Class checks, otherwise-valid name validation and identifier/fuel bounds; no devices/drivers/schedules assigned |
| Asset bulk import (customer) | Empty/rejected files, template headers, cancellation, empty workbook, all-invalid and partial-result workbooks; standalone Vehicle/Mobile/Fixed import, persisted type/class and cleanup |
| Maintenance templates | Required-field and service-row validation; CRUD, reload and delete cancellation for an unassigned template using an existing classification |
| Roles and Customer Profiles | Customer Role, Admin Role and Customer Profile CRUD with read permission selection/persistence; unassigned definitions only |
| Organizations | Required fields/logos; disposable organization CRUD with generated logos and user-approved dummy SMTP |
| Customers | Required fields; create own profile/customer, verify profile, status and unit changes, delete customer before its profile |
| Device models | Required name and command-row checks; CRUD for unattached model/command definitions, without transmitting commands |
| Alert definitions (customer) | Inactive geofence alert CRUD, reload/cancellation/validation; no notification actions, assets, groups or recipients |
| Saved reports (customer/admin) | Asset and Custom manual report definitions, own asset criteria, reload/edit cancellation/rename/preview, delete cancellation and category-list deletion; separate detail-delete regression |
| Saved views (customer/admin Assets) | Inactive definition CRUD and rename regression; isolated Apply/Default/reload, cross-portal selection, unsaved filtering and active-view delete fallback |
| Import templates (admin) | Assets/Device definition CRUD, field updates/reload/Preview, delete cancellation, ordinary Reuse, schema selection and actual XLSX headers; three enabled Reuse regressions |
| Map Markers | Customer palette/color/Clear/unsaved checks; admin shape/icon/color persistence and two-customer/two-row bulk updates using disposable fixtures; cancellation-target regression |
| Admin automated reports | Read-only controls; unsaved time/email drafts, Cancel/reload/tab-switch, required/format/trim validation and existing-chip Cancel regression across three tabs; no valid Save or Trigger |
| Activity (customer) | Grouping/drill-down/persistence, search/clear, calendar date bounds and a downloaded CSV matched against UI records |
| Exceptions (customer/admin) | Quick-filter status/time constraints, search/clear, summary matching/cancel, date reset interaction; no Resolve/Reopen action |
| Support (customer) | Prefilled identity; required fields, email and whitespace validation; Reset, Cancel and unsaved reload; no ticket submission |
| Requests (customer/admin) | Haul/Maintenance empty-asset validation, required Maintenance Type and dialog cancellation only |
| Standalone Devices (admin) | Required fields, three invalid IMEI cases, duplicate IMEI rejection, CRUD/reload/cancel checks; own customer/profile/model dependencies, processing disabled and integrations off |

Roles, Users and saved reports run in both portals; Assets saved-view definitions are also tested in both portals. Organizations, Customers, Customer Profiles, Device Models and standalone Devices use admin. Assets now has customer and admin lifecycle coverage. Other shared workflow variants still need their own verification.

Module rendering and opening a create form are **not** CRUD coverage. Saved report execution and its detail-delete regression are documented below; saved-view definition execution is documented below. Standalone Device CRUD has passed; All 4 inactive Alert definition scenarios have passed. Geofences, Users and Sites have additional suites whose execution status is recorded below. Tracking and device commands still need supported workflows rather than an invented CRUD lifecycle; Activity and Exceptions read checks are described below. An implemented check is not verified until its recorded execution passes.

## Fixtures and evidence

- Each mutable fixture has a UUID-based `E2E-Republic-...` name.
- Groups and Assets record create intent, returned detail path, verified steps and deletion in `reports/republic/*-fixtures.txt`.
- Cleanup only targets a detail path and name owned by the current run. Existing application records are not selected for edits/deletion.
- Custom-field lifecycle requires an existing baseline field because the current UI disables removal of the last row. Without one it is explicitly skipped before creating a record. The duplicate-label test remains available without saving.
- TestNG/Surefire results are in `target/surefire-reports/`.
- Failure screenshots are in `reports/republic/failures/`.
- Form metadata is in `reports/republic/forms/`; it excludes field values, passwords and session tokens.
- The suite registers only its progress listener. It does not publish Jira comments or send report emails.
- `python3 scripts/record-republic-run.py` archives the latest Republic TestNG XML plus a JSON summary and source hashes under `reports/republic/runs/`. The JSON excludes parameter values and exception text.

## Source reference and remaining inputs

Locators were checked against frontend commit `13ff97eb76` on `feature/NOV-2289-fe-angular-routing` and the deployed dev UI. The frontend was updated using a fast-forward-only pull; pre-existing IDE configuration changes were retained.

The configured account matches the user-supplied dev email and successfully exposes both customer and admin views. Per the user's clarification, Roles and Customer Profiles are tested directly using temporary, unassigned definitions. This does not prove denied access for a separately authenticated restricted user. Approved simulator/dev device IDs are still needed before command, telemetry, video and hardware-dependent workflow tests can be executed; standalone record CRUD continues without them.

The user approved dummy SMTP settings and generated logos for disposable organizations. No real mail account is configured for those fixtures. The user approved unique plus aliases of `anshul.gill@ditstek.com` for invitation tests. Users CRUD uses `anshul.gill+nova-e2e-<run-id>-<panel>@ditstek.com`, creates its own minimal read role and removes the invited user before the role. Each lifecycle sends one invitation; mailbox delivery and accepting the invitation are not verified. Existing account credentials/roles are not modified.

Control Center is not an execution dependency for this suite. Its existing runner launches a sample Playwright script; the new tests run directly through the existing Selenium Maven project.

## Additional verified suites

`testng-republic-geofences.xml` adds synthetic coordinate Geofence CRUD and validation without alert links; all 7 cases passed in the extension run. `testng-republic-users.xml` adds customer/admin invitation-based User CRUD and required-field validation. Both customer and admin User lifecycles subsequently passed with the repaired edit wait and toast-safe cleanup. The admin list exposes and verifies INVITED status; the customer list has no status column.

`testng-republic-sites.xml` adds standalone Site CRUD with an own home geofence and coordinate/required-field validation. No compactors, bins or kiosk tokens are assigned/generated. All 6 Site scenarios have passed across the extension and focused runs.

Site detail pages include visitors found inside the home geofence, independently of explicit assignments. Site tests verify saved Compactor/Bin assignment controls, not an assumed empty detail dashboard. No action is performed on visitor assets.

User cleanup waits for toast messages to disappear before switching panels. An exact prior run-owned UserRole can be reconciled with `-Drepublic.cleanupRole=<recorded E2E-Republic-UserRole-name>`; only names matching the fixture pattern are accepted. Always use the exact name from the fixture ledger.

Site fixtures use `(1, 1)` because the current edit form treats `(0, 0)` as an absent location. Zero-coordinate edit behavior is not part of the passing lifecycle coverage.

## Recorded execution

See [REPUBLIC_VERIFICATION.md](REPUBLIC_VERIFICATION.md) for archived run links, the 252 distinct latest results (243 PASS, 9 FAIL), repaired test failures and remaining scope. The combined 86-case run passed in one execution; later additions were checked across module and focused runs; the report detail-delete regression remains failing.

## Standalone devices

```sh
mvn test -DsuiteXmlFile=testng-republic-devices.xml -Dheadless=true -Djira.enabled=false
```

All 5 scenarios passed in the recorded Device suite. The device uses a UUID-based synthetic IMEI, stays Inactive with Do Not Process=True, has no assigned asset, and has Geotab/Wialon/Chirpstack/DNP disabled. It is deleted before its own model, customer and customer profile. No hardware or device-management command is sent.

Device fixture recovery accepts `-Drepublic.cleanupDeviceRun=<eight-character-run-id>` (comma-separated IDs are supported). Recovery requires the matching local fixture ledger and checks the exact generated names/IMEI/customer before deletion. It is for reconciling the suite's own recorded fixtures, not existing application records.

Customer-list waits account for the asynchronous filter-view load that finishes after the global loader disappears. Searches wait for rendered matching rows or the empty-result state. Device dropdown selection waits for the visible popup to close before opening another.

## Alert definitions

`testng-republic-alert-definitions.xml` contains inactive geofence Alert CRUD and first-step/repeat-interval/cancellation validation. Tests turn off notification methods and Save as default, assign no assets/groups/recipients, and never click Test. The wizard persists its core record on the second Next click; ownership is recorded before that click so failures can be cleaned up. Only edit cancellation before that persistence step is treated as an unsaved cancellation.

The focused Customer/Alert regression run passed all 6 cases after the scrolling correction. Admin automated-report configuration/Trigger, isolated saved-view Apply/Default and the remaining operational workflows are still pending; this suite does not claim complete module coverage.

## Saved reports

```sh
mvn test -DsuiteXmlFile=testng-republic-saved-reports.xml -Dheadless=true -Djira.enabled=false
```

The suite contains 10 scenarios: four Asset/Custom definition lifecycles across customer/admin, five configuration/name/schedule/cancellation validations, and one detail-page delete regression. Each definition selects only the suite's own standalone asset. Automation stays off when saving; the unsaved schedule validation toggles it on and cancels. Preview may contain no data because no telemetry is fabricated. Email delivery and telemetry accuracy are outside these checks.

The recorded report run finished with 9 PASS, 1 FAIL, 0 SKIP; setup and cleanup passed. All own report and asset fixtures were deleted.

The category-list child-row Delete action is used for the four positive lifecycles and cleanup. `detailDeleteShowsConfirmation` separately expects the category detail table's trash action to open confirmation. It currently fails on dev and remains enabled in the standalone, CRUD and full suites. See [known issues](REPUBLIC_KNOWN_ISSUES.md).

Cleanup removes report definitions before their own asset. Recovery accepts `-Drepublic.cleanupReportRun=<eight-character-run-id>` and requires the matching fixture ledger; only that ledger's generated report names and asset path can be targeted. Never substitute existing customer records.

## Saved views

```sh
mvn test -DsuiteXmlFile=testng-republic-saved-views.xml -Dheadless=true -Djira.enabled=false
```

The recorded saved-view rerun finished with 6 PASS, 1 FAIL, 0 SKIP; recovery and cleanup passed.

Seven scenarios cover inactive Assets saved definitions in customer/admin, required-name and close/cancel behavior, plus the separate name-only rename regression. Positive updates configure the intended own asset criterion before Update and verify the saved summary after reload. The name-only regression checks that a rename preserves existing criteria and currently exposes their loss; see [known issues](REPUBLIC_KNOWN_ISSUES.md).

Backend inspection shows that Apply View and Default reset update the active state of all views for that customer/search type. These actions are excluded on the shared Republic account. Tests compare the active view before and after definition CRUD. This is definition coverage; applying views needs an isolated customer fixture.

Cleanup removes only generated view names and then the own standalone asset. `-Drepublic.cleanupViewRun=<eight-character-run-id>` recovers matching ledger-owned fixtures, including an asset left by a browser disconnection.

## Requests: validation and cancellation only

```sh
mvn test -DsuiteXmlFile=testng-republic-request-validation.xml -Dheadless=true -Djira.enabled=false
```

The user requested validation/cancellation only after the form's cost warning was identified. All 8 Request scenarios passed on the recorded rerun after repairing the deployed dialog close locator.

Eight scenarios cover Haul and Maintenance in customer/admin: locked request type, initial required selections, default date presence, empty-asset rejection, required Maintenance Type, close/reopen behavior and absence of cost/created-result dialogs. The page object only clicks Add Request after asserting that no asset is selected; it has no method to accept cost confirmation. No request is created or status changed, no notify user is selected, and these tests are not reported as CRUD.

## Activity and Exceptions read workflows

```sh
mvn test -DsuiteXmlFile=testng-republic-read-workflows.xml -Dheadless=true -Djira.enabled=false
```

All 14 Exceptions cases and all 8 Activity cases have latest PASS results across the read and focused runs; a combined green 22-case run has not been performed. The initial 22-case run passed 20, with the two Activity harness failures subsequently repaired and verified.

The suite implements 14 Exceptions cases across customer/admin and 8 Activity cases in customer. Exceptions checks cover quick-filter status/time constraints and toggle restoration, search/unmatched/Escape behavior, summary-to-row matching and cancellation, and date/quick-filter reset interaction. New today/week use the source's rolling 24/168-hour windows. Legacy Resolved rows visible under the manual filter are checked for read-only Reopen eligibility; that button is never clicked.

Activity checks cover all four grouping modes, grouped child expansion/collapse, grouping persistence after reload, search/unmatched/clear restoration, Last 7/30 Days row dates, and a real CSV download. CSV checks validate field counts (including quoted commas/newlines), the filtered UI record count across pages, and a displayed Date/Asset/Event tuple. CSV files are independently checked with Python’s CSV reader; the recorded file has 3,052 data records and six columns, with its hash in [CSV evidence](evidence/ACTIVITY_CSV_VERIFICATION.json). Local Chromium downloads go under `reports/republic/downloads/activity-<uuid>/`; other browser/Grid download verification is explicitly skipped. Grouping uses only the test browser's local state.

Data-dependent checks explicitly skip when no source records are available. Empty filter results are legitimate; status/time assertions cover returned rows. These tests read existing records and never Resolve/Reopen an exception, activate an alert, send a device command, or follow a location link. They do not prove telemetry generation or exception lifecycle transitions.

## Admin Assets and shared-page regression

```sh
mvn test -DsuiteXmlFile=testng-republic-admin-assets.xml -Dheadless=true -Djira.enabled=false
```

All 11 admin cases, three customer lifecycle regressions and the actual CSV check passed in the final 15-case verification run; setup and cleanup passed. The admin class implements 11 scenarios: Vehicle/Mobile/Fixed CRUD with reload and edit/delete cancellation; three invalid names on otherwise-valid forms; and five VIN/Account ID/Serial/fuel-efficiency validation cases. Editing waits for the original name to load. Lifecycles verify saved Type and Tracking Class before cancellation and after rename. All records are standalone, uniquely named, and never assigned existing devices, drivers, groups or maintenance templates.

The shared Asset page keeps its customer constructor and adds an explicit admin prefix. Inputs use select-all plus Backspace so an empty replacement actually clears the field. Search waits for table headers and a completed matching/empty result. The admin suite also runs the three existing customer lifecycles and focused Activity CSV/search regressions.

Cleanup uses recorded create intent, names, cancelled-edit candidates and returned paths. `-Drepublic.cleanupAdminAssetRun=<eight-character-run-id>` requires the matching ledger and reconciles only that run's exact generated names; known paths must match before deletion.

`testng-republic-activity-asset-verification.xml` verifies the corrected CSV download plus all 11 admin cases and three customer lifecycle regressions. `testng-republic-activity-csv.xml` runs only the read-only CSV case.

## Admin import templates

```sh
mvn test -DsuiteXmlFile=testng-republic-import-templates.xml -Dheadless=true -Djira.enabled=false
```

The class contains 15 scenarios. Latest outcomes across the 13-case rerun and two added partial-field regressions are 12 PASS and 3 FAIL, with passing cleanup. A combined 15-case run has not been performed. The failing Reuse scenarios remain enabled in the standalone, CRUD and full suites; see [known issues](REPUBLIC_KNOWN_ISSUES.md).

The library uses a shared name key. Saving the same name replaces its fields, so tests check a new name is absent before creating, record ownership before Add Template, and update/delete only that run's names. Existing library names must remain present. Both Assets and Device lifecycles verify original/updated fields after reload, Preview, saved-template XLSX headers, unsaved cancellation and delete cancellation. No definition is applied to a device or asset and no workbook is uploaded/imported.

DNP builder checks cover nested fields and an additional metadata group in the downloaded workbook. They never transmit DNP commands. Workbooks are read with standard JDK ZIP/XML APIs and compared with rendered/stored field order; [five workbook artifacts and hashes](evidence/IMPORT_TEMPLATE_WORKBOOKS.json) were independently checked with Python ZIP/XML.

Preview elements are found again if Angular recreates them during rendering; submissions and deletes are not retried. Exact generated names and a matching fixture ledger are required for `-Drepublic.cleanupImportTemplateRun=<eight-character-run-id>`. The focused `testng-republic-template-reuse.xml` runs the two partial-field regression variants.

## Map Markers

```sh
mvn test -DsuiteXmlFile=testng-republic-map-markers.xml -Dheadless=true -Djira.enabled=false
```

The editor updates per-customer tracking-class configuration; it exposes no separate marker delete action. Customer-side cases preview locally without clicking Apply on Republic. Admin write cases create a minimal profile and two UUID customers, activate only those fixtures because the selector lists active customers, and check exact target names before each save. The suite verifies row values after a full reload and checks that unrelated tracking classes and the second customer remain unchanged after a single-customer update. It tests two-row/two-customer Apply, empty-target validation and cancellation. Cleanup deletes the owned customers before their profile, with results recorded in the fixture ledger.

Target checks inspect the dropdown's checked options rather than assuming a visible initial chip. The cancellation regression explicitly selects customer A, cancels, switches to B and checks that A is absent before any save. Execution and cleanup status are recorded in [the verification checkpoint](REPUBLIC_VERIFICATION.md).

For an interrupted marker run, `-Drepublic.cleanupMarkerRun=<eight-character-run-id>` reconciles that exact run before creating new fixtures. Recovery requires its local fixture ledger, both expected customer create intents and the recorded profile path, and verifies owned names through the UI before deletion. Use it for an unfinished recorded run; omit it for normal executions. The user confirmed that Cancel must clear customer targets, so the current carryover remains an enabled failing regression.

## Support

```sh
mvn test -DsuiteXmlFile=testng-republic-support.xml -Dheadless=true -Djira.enabled=false
```

All 11 cases have latest PASS results across the initial run and focused email-prefill rerun. The page sends valid submissions to Zoho Desk; this suite only clicks Add Ticket when the targeted field and rendered form are invalid. Valid drafts are used for Reset/Cancel/reload checks and are never submitted. The user explicitly chose validation/draft-only coverage; no Support ticket is to be submitted. The application exposes no ticket list, edit or delete workflow. The review draft remains unsent.

Campus is an additional user-authorized scope: customer UCSD in organization NovaAssure. Its implementation and verification must use that context, with the original Republic customer restored afterward. Republic availability observations alone are not UCSD CRUD evidence.

On 19 October 2026, another fast-forward-only frontend pull advanced the reference to `948dae7d91`. Support, Campus and organization/customer switching source files used for the current extension are unchanged between those revisions. Historical verification links preserve their original runs; the exact deployed application build revision remains unestablished.

UCSD Campus now has a separate [execution checkpoint](UCSD_CAMPUS_E2E.md): 9 passing cases and one visible Markers service failure. Further Campus CRUD/backend work is on hold by user request. It is not included in the Republic suite.

## Customer asset bulk import

```sh
mvn -o test -DsuiteXmlFile=testng-republic-asset-import.xml -Dheadless=true -Djira.enabled=false
python3 scripts/record-republic-run.py
```

Nine cases exercise the real customer Assets → Actions → Bulk Action → Upload dialog: empty state, wrong MIME type, oversized files, downloaded template headers, selected-file cancellation, header-only rejection, all-invalid error workbook, mixed valid/invalid partial success, and Vehicle/Mobile/Fixed import with reload/type/class verification and deletion. The admin menu does not offer this customer import action.

Every imported name has a fresh UUID prefix recorded before Upload. Workbooks omit Devices, Group, Driver, Model and maintenance assignments. Mobile/Fixed fixtures use synthetic coordinates `(1, 1)` and all rows use `TRIP_VIEW`; no hardware is provisioned or commanded. The downloaded example template is inspected but never uploaded unchanged. A failed/partial response does not imply rollback: cleanup searches every owned row name, opens its explicit View Details action, checks the exact name and detail route, then deletes and verifies absence. Upload/save/delete clicks are never retried.

Input XLSX packages use standard JDK ZIP/XML; downloaded error workbooks must identify the rejected UUID row and a nonempty Error Reason. Evidence downloads require local Chromium and page-level download configuration; unsupported drivers skip before any import. Fixture ledgers are under `reports/republic/`; generated inputs and server downloads are isolated under `reports/republic/downloads/<run-prefix>/`.

For recovery after a recorded interrupted import run, add `-Drepublic.cleanupAssetImportRun=<eight-character-run-id>`. The matching local ledger is required. Recovery checks only that ledger's exact generated row names before new imports begin; omit the property for normal runs.

Eight XLSX packages from the corrected run were independently inspected with Python ZIP/XML; [artifact headers and SHA-256 hashes](evidence/ASSET_IMPORT_WORKBOOKS.json) are recorded separately from Selenium persistence/cleanup evidence. The intentional oversized non-ZIP fixture is excluded from XLSX inspection.

The [corrected nine-case run](../reports/republic/runs/2026-10-19T07-16-14-EDT-Republic-Asset-Import/summary.json) passed every test and configuration invocation. The [fixture ledger](../reports/republic/E2E-Republic-Import-64ddb232-fixtures.txt) confirms deletion of all eight assets created across the initial and corrected attempts. The asset-import checkpoint brought the full/CRUD suites to 217/117 cases; the later saved-view workflows bring them to 222/122. Latest results are aggregated from separate executions.

The class always closes/nulls its browser in cleanup, including failure paths. A [focused final verification](../reports/republic/runs/2026-10-19T07-31-04-EDT-Republic-Asset-Import-Verification/summary.json) passed the empty-dialog test and all configuration methods after this teardown-only change. `testng-republic-asset-import-verification.xml` runs that focused case without importing a workbook.


## Isolated saved-view operational workflows

```sh
mvn -o test -DsuiteXmlFile=testng-republic-view-workflows.xml -Dheadless=true -Djira.enabled=false
python3 scripts/record-republic-run.py
```

All five cases and all nine configuration invocations passed. [Execution details](REPUBLIC_VIEW_WORKFLOWS.md) explain customer-scoped activation, organization-wide admin Default, exact UUID fixture guards, picker/scroll repairs and cleanup. The original Republic customer 348 and its Default selection were restored and verified in both portals. Both fixture views/assets, customer and profile were deleted. The expanded full/CRUD suites contain 222/122 cases; latest results are aggregated across separate executions.


## Admin automated-report drafts

```sh
mvn -o test -DsuiteXmlFile=testng-republic-admin-report-drafts.xml -Dheadless=true -Djira.enabled=false
python3 scripts/record-republic-run.py
```

The class implements 30 scenarios across Billing, Health and Trial Health: 27 PASS and three enabled existing-recipient Cancel failures. Read-only display, complete draft Cancel/reload, tab switching, required recipients, three malformed addresses per tab and whitespace trimming pass. The [known Cancel issue](REPUBLIC_KNOWN_ISSUES.md) removes one displayed original recipient after editing its chip; reload restores the stored configuration. `testng-republic-admin-report-chip-cancel.xml` repeats only those three variants and captures redacted counts, fingerprints and screenshots before reload.

Organization-wide schedules and recipients are never overwritten. The page object has no Trigger or valid-Save operation; its Save method requires a visibly invalid email field and whole form. Baseline/final evidence stores fingerprints rather than recipient strings, and snapshot stringification is redacted. Both executed runs verified all three stored configurations unchanged and closed the browser. The UI calendar is read-only and changed only through its picker; there is no supported clear-time control, so no artificial blank-time mutation is injected.

The full suite now contains 252 cases in 29 classes; the CRUD suite remains 122 cases in 20 classes because this draft-only extension does not save a valid configuration. Their latest results remain aggregated from separate executions. Valid saves and dispatch need an approved isolated mail-capture/test organization; no create/delete configuration action exists in this UI. Campus remains on hold.
