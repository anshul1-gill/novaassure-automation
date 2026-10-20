# Republic verification checkpoint — 19 October 2026

252 distinct scenarios have latest recorded results: 243 PASS and 9 FAIL. These are aggregated across the archived runs, not a single 252-case execution. The combined baseline passed all 86 cases; later additions were verified through module runs and focused reruns. The CRUD suite contains 122 scenarios, including six failing scenarios for report deletion, saved-view rename, import-template reuse and cancelled Map Markers targets. Module opening and create-form rendering are counted separately from CRUD.

| Started (EDT) | Recorded run | Cases | Pass | Fail | Skip |
| --- | --- | ---: | ---: | ---: | ---: |
| 03:13:50 | [Republic Angular E2E](../reports/republic/runs/2026-10-16T03-13-50-EDT-Republic-Angular-E2E/summary.json) | 86 | 86 | 0 | 0 |
| 03:36:14 | [Republic Geofences Users Sites](../reports/republic/runs/2026-10-16T03-36-14-EDT-Republic-Geofences-Users-Sites/summary.json) | 17 | 14 | 3 | 0 |
| 03:45:46 | [Republic User Site Verification](../reports/republic/runs/2026-10-16T03-45-46-EDT-Republic-User-Site-Verification/summary.json) | 10 | 8 | 2 | 0 |
| 03:56:14 | [Republic User Site Lifecycles](../reports/republic/runs/2026-10-16T03-56-14-EDT-Republic-User-Site-Lifecycles/summary.json) | 3 | 3 | 0 | 0 |
| 04:11:17 | [Republic Standalone Devices](../reports/republic/runs/2026-10-16T04-11-17-EDT-Republic-Standalone-Devices/summary.json) | 5 | 4 | 1 | 0 |
| 05:42:20 | [Republic Standalone Devices](../reports/republic/runs/2026-10-16T05-42-20-EDT-Republic-Standalone-Devices/summary.json) | 5 | 0 | 0 | 5 |
| 05:57:07 | [Republic Standalone Devices](../reports/republic/runs/2026-10-16T05-57-07-EDT-Republic-Standalone-Devices/summary.json) | 5 | 4 | 1 | 0 |
| 06:50:04 | [Republic Standalone Devices](../reports/republic/runs/2026-10-16T06-50-04-EDT-Republic-Standalone-Devices/summary.json) | 5 | 5 | 0 | 0 |
| 08:03:47 | [Republic Device Alert Verification](../reports/republic/runs/2026-10-16T08-03-47-EDT-Republic-Device-Alert-Verification/summary.json) | 7 | 3 | 2 | 2 |
| 08:21:51 | [Republic Customer Alert Verification](../reports/republic/runs/2026-10-16T08-21-51-EDT-Republic-Customer-Alert-Verification/summary.json) | 6 | 6 | 0 | 0 |
| 08:36:26 | [Republic Saved Reports, initial](../reports/republic/runs/2026-10-16T08-36-26-EDT-Republic-Saved-Reports/summary.json) | 9 | 5 | 4 | 0 |
| 08:52:41 | [Republic Saved Reports, lifecycle and delete regression](../reports/republic/runs/2026-10-16T08-52-41-EDT-Republic-Saved-Reports/summary.json) | 10 | 9 | 1 | 0 |
| Oct 16 09:18:30 | [Republic Saved Views, browser disconnected](../reports/republic/runs/2026-10-16T09-18-30-EDT-Republic-Saved-Views/summary.json) | 7 | 2 | 1 | 4 |
| Oct 19 00:41:23 | [Republic Saved Views, recovered fixtures and rerun](../reports/republic/runs/2026-10-19T00-41-23-EDT-Republic-Saved-Views/summary.json) | 7 | 6 | 1 | 0 |
| Oct 19 00:54:10 | [Republic Request Validation, close-locator failure](../reports/republic/runs/2026-10-19T00-54-10-EDT-Republic-Request-Validation/summary.json) | 8 | 0 | 8 | 0 |
| Oct 19 01:06:55 | [Republic Request Validation, repaired rerun](../reports/republic/runs/2026-10-19T01-06-55-EDT-Republic-Request-Validation/summary.json) | 8 | 8 | 0 | 0 |
| Oct 19 01:31:05 | [Republic Read Workflows](../reports/republic/runs/2026-10-19T01-31-05-EDT-Republic-Read-Workflows/summary.json) | 22 | 20 | 2 | 0 |
| Oct 19 01:42:31 | [Republic Admin Assets and focused regressions](../reports/republic/runs/2026-10-19T01-42-31-EDT-Republic-Admin-Assets/summary.json) | 16 | 14 | 2 | 0 |
| Oct 19 01:55:17 | [Republic Activity Asset Verification](../reports/republic/runs/2026-10-19T01-55-17-EDT-Republic-Activity-Asset-Verification/summary.json) | 15 | 15 | 0 | 0 |
| Oct 19 02:17:40 | [Republic Import Templates, initial](../reports/republic/runs/2026-10-19T02-17-40-EDT-Republic-Import-Templates/summary.json) | 13 | 9 | 4 | 0 |
| Oct 19 02:29:03 | [Republic Import Templates, preview repair](../reports/republic/runs/2026-10-19T02-29-03-EDT-Republic-Import-Templates/summary.json) | 13 | 12 | 1 | 0 |
| Oct 19 02:48:17 | [Republic Template Partial Field Reuse](../reports/republic/runs/2026-10-19T02-48-17-EDT-Republic-Template-Partial-Field-Reuse/summary.json) | 2 | 0 | 2 | 0 |
| Oct 19 03:10:45 | [Republic Map Markers, initial target-display reads](../reports/republic/runs/2026-10-19T03-10-45-EDT-Republic-Map-Markers/summary.json) | 12 | 10 | 2 | 0 |
| Oct 19 03:15:57 | [Republic Map Markers, picker/trigger failures](../reports/republic/runs/2026-10-19T03-15-57-EDT-Republic-Map-Markers/summary.json) | 12 | 9 | 3 | 0 |
| Oct 19 03:21:51 | [Republic Map Markers, partial persistence; picker failure](../reports/republic/runs/2026-10-19T03-21-51-EDT-Republic-Map-Markers-Verification/summary.json) | 3 | 0 | 3 | 0 |
| Oct 19 03:30:23 | [Republic Map Markers, animation wait; dropdown/session failures](../reports/republic/runs/2026-10-19T03-30-23-EDT-Republic-Map-Markers-Verification/summary.json) | 3 | 1 | 2 | 0 |
| Oct 19 03:37:58 | [Republic Map Markers, dropdown toggle verification](../reports/republic/runs/2026-10-19T03-37-58-EDT-Republic-Map-Markers-Verification/summary.json) | 2 | 1 | 1 | 0 |
| Oct 19 03:51:55 | [Republic Support, initial email comparison](../reports/republic/runs/2026-10-19T03-51-55-EDT-Republic-Support/summary.json) | 11 | 10 | 1 | 0 |
| Oct 19 04:02:57 | [Republic Support, prefill comparison verification](../reports/republic/runs/2026-10-19T04-02-57-EDT-Republic-Support-Verification/summary.json) | 1 | 1 | 0 | 0 |
| Oct 19 07:04:26 | [Republic Asset Import, initial harness failures](../reports/republic/runs/2026-10-19T07-04-26-EDT-Republic-Asset-Import/summary.json) | 9 | 4 | 5 | 0 |
| Oct 19 07:16:14 | [Republic Asset Import, recovery and corrected run](../reports/republic/runs/2026-10-19T07-16-14-EDT-Republic-Asset-Import/summary.json) | 9 | 9 | 0 | 0 |
| Oct 19 07:31:04 | [Republic Asset Import, final teardown verification](../reports/republic/runs/2026-10-19T07-31-04-EDT-Republic-Asset-Import-Verification/summary.json) | 1 | 1 | 0 | 0 |
| Oct 19 11:49:41 | [View workflows, early profile read](../reports/republic/runs/2026-10-19T11-49-41-EDT-Republic-Saved-View-Workflows/summary.json) | 5 | 0 | 0 | 5 |
| Oct 19 11:52:52 | [View workflows, DNS failure](../reports/republic/runs/2026-10-19T11-52-52-EDT-Republic-Saved-View-Workflows/summary.json) | 5 | 0 | 0 | 5 |
| Oct 19 22:55:12 | [View workflows, Save View disabled](../reports/republic/runs/2026-10-19T22-55-12-EDT-Republic-Saved-View-Workflows/summary.json) | 5 | 0 | 0 | 5 |
| Oct 19 23:01:50 | [View workflows, filter DOM diagnosis](../reports/republic/runs/2026-10-19T23-01-50-EDT-Republic-Saved-View-Workflows/summary.json) | 5 | 0 | 0 | 5 |
| Oct 19 23:06:57 | [View workflows, first execution](../reports/republic/runs/2026-10-19T23-06-57-EDT-Republic-Saved-View-Workflows/summary.json) | 5 | 1 | 4 | 0 |
| Oct 19 23:18:01 | [View workflows, corrected pass](../reports/republic/runs/2026-10-19T23-18-01-EDT-Republic-Saved-View-Workflows/summary.json) | 5 | 5 | 0 | 0 |
| Oct 19 23:33:30 | [Admin report drafts](../reports/republic/runs/2026-10-19T23-33-30-EDT-Republic-Admin-Report-Drafts/summary.json) | 30 | 27 | 3 | 0 |
| Oct 19 23:37:54 | [Admin report existing-chip Cancel verification](../reports/republic/runs/2026-10-19T23-37-54-EDT-Republic-Admin-Report-Chip-Cancel/summary.json) | 3 | 0 | 3 | 0 |

Earlier Admin CRUD and Device Models checkpoints are also archived; their cases are included in the combined baseline. Historical failures and configuration results remain in the archives. The table counts test cases, not configuration methods.

## Findings and repairs

- User edit waits now find the input again after Angular renders. The customer list verifies the displayed name and role; the admin list also verifies INVITED status because only that list exposes it.
- User cleanup waits for toast messages before switching panels. The exact role left by an earlier intercepted switch was recovered and deleted.
- Site details include geofence visitors. Tests verify explicit assignment controls rather than assuming an empty dashboard, wait for geofence options, and use nonzero coordinates.
- Device detail locators account for PrimeNG classes added at runtime and check accordion expansion before clicking. Dropdown selection waits for the visible popup to close.
- Customer search waits for the table configuration that loads after the global loader disappears, then waits for matching rows or the empty-result state. The two temporary customers missed by an earlier cleanup were recovered from their recorded fixture runs and deleted.
- Device CRUD passed all five scenarios. A later focused run also verified model binding after reload. Each device stayed inactive, processing disabled, integrations off and no asset assigned. Duplicate IMEI rejection and cleanup of the device before its model/customer/profile were verified.
- One Customer browser startup failed with Chrome not reachable before either case ran. Both cases passed on the fresh rerun; no product behavior is claimed from the skipped attempt.
- Alert scheduling controls are scrolled clear of the sticky footer before clicking. All four Alert definition cases passed, with Inactive status, notification methods off, no assignments/recipients and Save as default off. The wizard core save is tracked before the second Next click. The alert and its own geofence were deleted.

- Saved reports: all four Asset/Custom manual lifecycles across customer/admin passed using the category-list Delete action. Five configuration/name/schedule/cancellation validations passed. The separate detail-page Delete regression failed because no confirmation appeared. It remains enabled in the full/CRUD suites; see [known issue and screenshot](REPUBLIC_KNOWN_ISSUES.md). Cleanup configuration passed, and all five report definitions plus the own asset were deleted. The four reports and asset from the prior failed run were also recovered and deletion verified.

- Saved views: six definition/validation cases passed across customer/admin. A separate name-only rename regression failed after reload because the original asset criterion was lost. Existing active-view selection remained unchanged in both positive lifecycles. Setup/recovery/cleanup passed and all own views/assets were deleted, including the asset from the earlier disconnected browser. The earlier session loss and skipped cases remain archived and do not establish a product defect.

- Requests: all eight Haul/Maintenance validation/cancellation checks passed across customer/admin. The deployed DynamicDialog header button uses unexpected class metadata; the repaired locator requires a single visible Request-header button and waits for the form to disappear. The earlier missing-close failures left an overlay blocking panel switches; that attempt is retained in the archive. No asset or notify user was selected, cost confirmation was not accepted, and no request was submitted or status changed.

- Exceptions: all 14 customer/admin read-workflow cases passed: quick-filter constraints/toggle restoration, search/unmatched/Escape, row-to-summary matching/Cancel, and date-reset interaction. Existing exception status is never changed. Rolling-window assertions apply to returned records; empty filter results are legitimate.
- Activity: all 8 cases have latest PASS results across the read and focused runs. The initial 22-case run had two Activity harness failures. Keyboard select-all/Backspace now triggers the input event needed for search reset. Browser-level download configuration did not produce a file, and specifying the reported incognito context was rejected. A page-level download command was verified on a local synthetic CSV and then on the actual export.
- The real Activity CSV contains 3,052 filtered records in six columns, matching the UI total and a displayed Date/Asset/Event tuple. Python's strict CSV reader independently confirmed record/field counts; [artifact metadata and SHA-256](evidence/ACTIVITY_CSV_VERIFICATION.json) preserve the evidence without copying record values into this document.
- Admin Assets: all 11 cases passed in the final verification, including Vehicle/Mobile/Fixed CRUD, stored Type/Tracking Class persistence after reload/rename, edit/delete cancellation, three name cases and five identifier/fuel bounds. The empty-name failure in the prior attempt came from Select All followed by an empty string leaving the old value intact; Backspace now deletes it explicitly. The three existing customer lifecycles also passed with the shared helper changes. All 12 assets created across the two verification runs were deleted and verified. The final 15-case run passed setup, failure-evidence hooks, cleanup and browser teardown.

- Import templates: 12 positive/validation cases passed across Assets and Device definitions, including reload/Preview, same-name field updates, unsaved cancellation, deletion/cancellation, ordinary Reuse, and generated workbook headers. Three stale Preview reads in the initial attempt were repaired with refreshed read conditions; save/delete actions are not retried. Five workbook packages/headers were independently checked with Python ZIP/XML: [evidence](evidence/IMPORT_TEMPLATE_WORKBOOKS.json). No workbook was imported.
- Three enabled import-template regressions fail: nested DNP Reuse restores 2 of 4 fields; omitting Name/Device Name causes Reuse to restore 0 of 2 fields in both module variants. Those template runs brought the checkpoint to five failing scenarios across four issue topics; the later Map Markers regression raises the latest total to six across five topics. Setup/cleanup passed, all 12 unique template names across the three runs were deleted and verified, and existing library names remained present.
- Additional route discovery mounted the expected Support, Map Markers (customer/admin) and four Campus components. Campus Markers emitted one visible error toast and needs investigation. These read-only observations are [recorded separately](evidence/ADDITIONAL_ROUTE_AVAILABILITY.json) and are not counted as TestNG passes or CRUD proof.

- Map Markers: all 10 customer preview/color/Clear/unsaved checks and the isolated admin lifecycle have latest PASS results. Admin checks verify stored shape/icon/color after reload, unchanged unrelated classes and second-customer isolation, empty-target/cancel validation and two-row/two-customer bulk persistence. Customer-side Apply is never clicked. The editor has no separate configuration delete action.
- Initial marker runs exposed harness timing and hit-target problems: initial chips were read too early; clicking a populated multiselect host could hit a chip; closing the picker before its opening animation completed was intermittent. Checked-option reads, explicit arrow clicks, popup-closure waits and Angular animation waits repair these interactions. A read-only Selenium probe also verified all five quick colors with the animation wait; that probe is not counted as TestNG cases. Save/delete actions are never retried.
- The enabled cancelled-target regression fails: explicitly selected A remains selected after closing Bulk Apply, switching to B and reopening it. Both A and B are checked. The user confirmed that Cancel must clear targets. The regression closes without saving; the issue remains unfixed. All ten customer fixtures and five profiles across the five marker runs were deleted, including customers with saved marker configuration; fixture ledgers record each deletion. The fourth run returned to Login and could not clean up; its exact two customers/profile were recovered from ledger 8cff1a14 at the start of the fifth run. Latest setup, cleanup and teardown passed.

- Support: all 11 validation/draft cases have latest PASS results: identity prefill, three otherwise-valid required-field cases, three malformed emails, whitespace subject, Reset, Cancel/back navigation and unsaved reload. Only DOM-invalid drafts can call the helper's Add Ticket method; valid drafts use Reset/Cancel/navigation only. No Zoho ticket was submitted. The initial prefill failure was a comparison against trailing spaces in the local email setting; the focused rerun passed after email-only normalization. Password configuration is unchanged.

- Customer asset bulk import: all nine cases passed in the corrected run. Coverage includes empty/rejected files, template headers, selected-file cancellation, empty workbook rejection, all-invalid and partial-result error workbooks, plus Vehicle/Mobile/Fixed creation with reload/type/class checks and deletion. All rows omit real devices and other associations. The partial import created only its valid row; the error workbook identified only the invalid row with a reason. Eight actual XLSX packages were independently inspected: [artifact paths, headers and hashes](evidence/ASSET_IMPORT_WORKBOOKS.json).
- The corrected nine-case run passed all 13 configuration invocations, including recovery/setup, failure-evidence hooks, cleanup and teardown. [The fixture ledger](../reports/republic/E2E-Republic-Import-64ddb232-fixtures.txt) records eight deleted-and-verified assets across both attempts and final absence checks for every row name. Original run ledger: `E2E-Republic-Import-af06a07e-fixtures.txt`. All browsers stayed in Republic. At the asset-import checkpoint, the full/CRUD suites held 27 classes/217 cases and 19 classes/117 cases. The later saved-view workflows increase those totals to 28/222 and 20/122; the expanded combined suites have not been executed as one run.
- After the nine-case pass, the import class gained a `finally` block that closes/nulls its browser even when cleanup fails (the initial failing cleanup had caused inherited teardown to skip). The final focused empty-dialog run passed its one test and all five configuration invocations with the installed final Java hashes. The other eight cases retain their passing corrected-run evidence; only browser closure changed afterward.
- The initial import run recorded four PASS and five harness failures: expected error filename differed from the deployed fallback `invalid-rows.xlsx`; Angular replaced a toast while it was being read; wrong-format feedback appeared outside the dialog; and the context menu was attached outside its component wrapper. The four potentially created assets were recovered from the exact prior run ledger before new imports. Upload is never retried. Historical results and configuration failures remain archived.

| Test class | Distinct latest passing cases |
| --- | ---: |
| RepublicAccessDefinitionTest | 5 |
| RepublicActivityWorkflowTest | 8 |
| RepublicAdminAssetsTest | 11 |
| RepublicAdminModuleTest | 14 |
| RepublicAdminReportDraftTest | 27 (plus 3 latest FAIL) |
| RepublicAlertDefinitionsTest | 4 |
| RepublicAssetsTest | 6 |
| RepublicAssetImportTest | 9 |
| RepublicAuthenticationTest | 13 |
| RepublicCreateFormsTest | 12 |
| RepublicCustomFieldsTest | 2 |
| RepublicCustomersTest | 2 |
| RepublicDevicesTest | 5 |
| RepublicExceptionsWorkflowTest | 14 |
| RepublicGeofencesTest | 7 |
| RepublicGroupsTest | 3 |
| RepublicImportTemplatesTest | 12 (plus 3 latest FAIL) |
| RepublicMaintenanceTest | 3 |
| RepublicMapMarkersTest | 11 (plus 1 latest FAIL) |
| RepublicModelsTest | 3 |
| RepublicModuleTest | 20 |
| RepublicOrganizationsTest | 3 |
| RepublicRequestValidationTest | 8 |
| RepublicSavedReportsTest | 9 (plus 1 latest FAIL) |
| RepublicSavedViewsTest | 6 (plus 1 latest FAIL) |
| RepublicViewWorkflowTest | 5 |
| RepublicSitesTest | 6 |
| RepublicSupportTest | 11 |
| RepublicUsersTest | 4 |

## Remaining work

- Investigate/fix the report detail Delete, saved-view name-only rename, import-template Reuse and Map Markers cancelled-target defects.
- Saved-view Apply/Default, cross-portal selection persistence, local-filter reload and active-view deletion fallback are verified using an isolated customer. More column-management and operational variants remain pending.
- Requests creation/status changes remain excluded by user instruction because the form warns of a cost; validation/cancellation is verified.
- Tracking operational workflows remain pending. Activity read workflows and Exceptions filters/summary are implemented; exception Resolve/Reopen transitions still need owned telemetry fixtures.
- Import-template standard CRUD/download is verified; DNP and partial-field Reuse issues remain reported. Customer asset bulk import has nine passing cases, including partial success and standalone Vehicle/Mobile/Fixed persistence/cleanup. Custom-asset-field CSV updates and device import remain pending.
- Support validation/Reset/Cancel/draft workflows are verified; successful ticket submission is excluded by the user's explicit validation/draft-only decision. The user clarified that Campus belongs to UCSD in the NovaAssure organization and authorized its inclusion alongside Republic. The separate [UCSD Campus checkpoint](UCSD_CAMPUS_E2E.md) records facility CRUD/validation and module readiness: 9 PASS, 1 Markers readiness FAIL. Its fixture was deleted and the original Republic customer restored. Further Campus CRUD/backend investigation is on hold by user request; Republic automation remains active. Map Markers admin persistence/bulk and customer previews are verified; the cancelled-target defect remains open.
- Admin Asset CRUD is verified; remaining shared workflow variants and broader search/filter/export behavior still need verification.
- Restricted-account denial checks need an activated restricted test account; role/profile CRUD alone does not prove denial.
- Hardware commands, real telemetry and video need approved simulator/dev-device fixtures. No hardware command or Alert Test action was used.
- Invitation delivery and accepting invitations are not verified. The user approved plus aliases for invitation recipients.

Automated admin reports have verified read-only/draft/validation behavior and an enabled recipient-chip Cancel defect. Valid organization-wide schedule saves and report dispatch remain pending an approved isolated mail-capture/test organization and authorization for those actions. The UI exposes no create/delete configuration workflow. This is not full end-to-end coverage of every module.

Run instructions: [REPUBLIC_E2E.md](REPUBLIC_E2E.md).


## Verified isolated saved-view workflows

[The corrected run](../reports/republic/runs/2026-10-19T23-18-01-EDT-Republic-Saved-View-Workflows/summary.json) passed all five cases and all nine configuration invocations. Customer/admin Apply and Default verify immediate/reloaded row sets; cross-portal selection persists under the same fixture customer; local unsaved filtering clears on reload; deleting the active own view falls back to Default while preserving its sibling. Admin Default uses a unique fixture-prefix search because its base list is intentionally organization-wide.

The [fixture ledger](../reports/republic/E2E-Republic-ViewFlow-52994989-fixtures.txt) confirms both views/assets deleted, customer 1036 and profile 85 deleted, original Republic customer 348 restored and its Default selection unchanged in both portals. [Detailed history and recovery evidence](REPUBLIC_VIEW_WORKFLOWS.md) preserve the earlier setup waits, DNS failure, picker/scroll failures, corrected admin scope assertion, and recovery after a renderer timeout. No new Apply/Default product defect was established.

At the saved-view checkpoint, the full suite held 28 classes/222 cases and the CRUD suite held 20/122. Admin-report draft coverage subsequently increases the full suite to 29/252; CRUD remains 20/122. The expanded combined suites have not been executed as one run. Historical test results retain their original source hashes; the corrected five-case archive matches the installed new Java files.


## Admin automated-report drafts and validation

The [30-case run](../reports/republic/runs/2026-10-19T23-33-30-EDT-Republic-Admin-Report-Drafts/summary.json) recorded 27 PASS and 3 FAIL, with all 34 configuration invocations passing. Across Billing, Health and Trial Health, positives cover read-only controls, complete draft Cancel/reload, required recipients, three malformed email variants per tab, trimming, and tab-switch discard. Existing-chip edit followed by Cancel fails on all three tabs. The focused repeat added redacted counts and per-case reload verification; all seven configuration invocations passed while the three Cancel assertions remained failing.

The issue removes one original recipient from the displayed list after Cancel (Billing 1→0; Health/Trial 3→2). Full reload restores the stored baseline. [Redacted evidence](evidence/ADMIN_REPORT_CHIP_CANCEL.json) and [known issue](REPUBLIC_KNOWN_ISSUES.md) preserve the details. Fingerprint ledgers `E2E-Republic-AdminReport-bec0e964-fingerprints.txt` and `E2E-Republic-AdminReport-622dd065-fingerprints.txt` confirm all three final configurations unchanged across both runs. The new helper exposes no Trigger or valid Save; Save validation requires the email control and entire form to be visibly invalid. No report is dispatched by this suite and no stored configuration is overwritten.

The final focused source changes strengthen only the three existing-chip cases; the 27 positive cases retain their full-run evidence. The full suite now contains 29 classes/252 scenarios, with 243 latest PASS and 9 latest FAIL across six issue topics. The CRUD suite remains 20 classes/122 scenarios, including its six earlier failing regressions. These totals are aggregated across separate archived executions, not one combined run.
