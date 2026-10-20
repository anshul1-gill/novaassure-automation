# UCSD Campus Selenium automation

This is the additional scope authorized by the user: customer **UCSD** in organization **Nova Assure**. Republic and UCSD have separate suites, fixtures and run archives. Every browser starts at `https://app.dev.novaassure.com/login`, using the existing configuration without embedding credentials.

```sh
mvn -o test -DsuiteXmlFile=testng-ucsd-campus.xml -Dheadless=true -Djira.enabled=false
python3 scripts/record-ucsd-run.py
```

The suite records the original Republic Services → Republic customer detail path, switches organizations through the visible organization table, refreshes, switches to the exact UCSD row, and verifies the current customer through the Support information form. No Support ticket is submitted. Each fixture operation requires the verified Nova Assure/UCSD branding and an owned UUID name. Cleanup removes only owned fixtures, then restores the original Republic customer ID. The browser is closed even if cleanup fails.

The precheck observed that an organization switch changed the customer list while the footer retained the previous organization. A full page refresh updates the branding. The runner includes that refresh before checking scope. [Precheck observations](evidence/UCSD_CONTEXT_PRECHECK.json) are separate from TestNG results.

## Implemented checks

| Area | Checks |
| --- | --- |
| Facilities | Own map-based create/read/update/delete, full reload, saved Street map and coordinates, edit/delete cancellation, preserving existing visible facility names |
| Facility validation/drafts | Required Title, Latitude, Longitude and Maps; cancellation of a completed unsaved form and empty-title state when reopened |
| Campus readiness | Expected table headers and no visible service error for Markers, Facilities, Gateways and Devices; Markers also requires usable palette images |

The facility uses synthetic coordinates `(1, 1)`, updated to `(1.25, 1.5)`. It has no building, floor, device or gateway assignment. Its map does not represent UCSD's real location. No hardware command, provisioning, CSV import or device placement is performed.

## Evidence

The [19 October run](../reports/ucsd/runs/2026-10-19T06-49-13-EDT-UCSD-Campus/summary.json) executed 10 cases: **9 PASS, 1 FAIL, 0 SKIP**. All configuration methods passed. The six facility lifecycle/validation/cancellation cases and three other module readiness variants passed; the Markers readiness variant failed on its visible service error.

The owned facility was deleted and verified absent. [Fixture ledger](../reports/ucsd/E2E-UCSD-Facility-44742cb9-fixtures.txt) and [context ledger](../reports/ucsd/context/E2E-UCSD-Facility-44742cb9.txt) confirm cleanup and restoration of Republic Services → Republic (customer detail ID 348). All captured Java hashes match the archived run. Fixture ledgers are under `reports/ucsd/`; context ledgers are under `reports/ucsd/context/`; failure screenshots are under `reports/ucsd/failures/`. The archiver preserves TestNG XML, status counts and source hashes, while omitting parameter values and exception text from its JSON summary.

## On hold by user request

The user placed further Campus CRUD and backend investigation on hold because the Campus/BLE backend has not been set up locally. Retain the completed tests and evidence; do not resume Campus execution or backend work until the user resumes that scope. Republic automation remains active.

## Remaining scope

- Campus Markers currently shows a service error and no icon palette under the verified UCSD context. The readiness regression remains enabled. Marker CRUD is not yet verified.
- Building and floor hierarchy CRUD, image workflows and their validation remain to be implemented and executed.
- Gateway and Device tables load; their CRUD is not yet verified. The Campus/BLE backend path or repository is not yet available; the frontend creation forms expose no inactive/processing switch. The backend contract is needed to distinguish standalone metadata fixtures from hardware/cloud provisioning.
- Import workflows and supported operational variants remain pending.

Republic's [coverage checkpoint](REPUBLIC_VERIFICATION.md) remains separate. Support is validation/draft-only by the user's decision; Requests is validation/cancellation-only. Those submissions are outside the authorized execution scope.
