# Republic dev issues found by Selenium

## Saved report detail Delete opens no confirmation

Observed on `https://app.dev.novaassure.com` on 16 October 2026 with the configured Republic dev account. Frontend locator reference: commit `13ff97eb76`. The exact deployed build revision has not been established.

Steps:

1. Open Reports and add a manual report under Asset Reports, selecting an own standalone asset and Table output.
2. Save it with a unique name and automation disabled.
3. Reload, find that exact name in the category detail table and click its trash button.

Expected: confirmation identifies that report; rejecting preserves it and accepting deletes it.

Observed: no visible confirmation appears within the 45-second explicit wait, and the report row remains visible. The standalone regression is `RepublicSavedReportsTest.detailDeleteShowsConfirmation`; it remains enabled and failing. [Failure screenshot](../reports/republic/failures/detailDeleteShowsConfirmation-158112019626041.png).

The earlier run also encountered this behavior for both Asset and Custom reports in customer/admin panels: [archived result](../reports/republic/runs/2026-10-16T08-36-26-EDT-Republic-Saved-Reports/summary.json). The later dedicated regression repeats customer Asset Reports.

The root Reports category list has a separate child-row trash action. That action displays the expected confirmation and is used by positive CRUD cases and cleanup. This does not repair or cover up the detail-page action failure. The suite does not retry deletion through an alternate path inside the failing regression.

Local source declares the detail action as `delete` and calls `ConfirmationService.confirm`; the deployed failure's root cause has not been established. No product-source fix has been applied.

## Renaming an inactive saved view replaces its stored criteria

Observed on Republic dev on 19 October 2026. Regression: `RepublicSavedViewsTest.renamePreservesSavedCriteria`.

1. In Assets, configure Asset Name to the suite's own standalone asset and save a uniquely named inactive view.
2. Reload Assets, open Saved Views and click that view's Edit pencil. Verify its summary still contains the selected asset.
3. Change only View Name and click Update, without applying the view or reconfiguring the drawer.
4. Reload and inspect the renamed view's Edit dialog.

Expected: a name-only edit preserves the stored asset criterion. Observed: the renamed definition exists but its criteria summary is empty. The earlier summary assertion passed before the rename; the assertion after reloading the renamed definition fails. [Failure screenshot](../reports/republic/failures/renamePreservesSavedCriteria-175270158344041.png).

Local source explains a matching mechanism: `editView(item)` sets the dialog name and summary without restoring `filterByFields`; `saveView()` builds the update payload from `getActiveFilters()` in the current drawer. This is a source-based explanation, not an assertion that the exact deployed revision was identified.

The positive CRUD paths explicitly configure the intended criteria before Update and then verify them after reload. The name-only regression remains separate and enabled. The recorded seven-case rerun had 6 PASS, 1 FAIL, and passing cleanup: [archived result](../reports/republic/runs/2026-10-19T00-41-23-EDT-Republic-Saved-Views/summary.json). No existing saved definition or shared active-view selection is modified by these tests. Applying or resetting the active view is outside this coverage.

## Import-template Reuse omits nested DNP selections

Observed on Republic dev on 19 October 2026. `RepublicImportTemplatesTest.dnpReusePreservesNestedFields` fails after a stored template's four fields were verified in Preview.

1. In admin Templates, select Device.
2. Select Device Name, Is Dnp Device, Set The Clock, and the first DNP Point No field. Give the definition a unique test name and Add Template.
3. Reload and Preview the saved definition: Device Name, Is Dnp Device, Set The Clock, Device - 1 - Dnp Point No are present.
4. Close Preview and click that record's Reuse Template button.

Expected: the builder restores all four saved fields. Observed: only Device Name and Is Dnp Device are selected; the nested selections are missing (4 expected, 2 actual). [Screenshot](../reports/republic/failures/dnpReusePreservesNestedFields-181587296903125.png). The test does not resave the reduced selection.

The source's `editTemplate()` restores the main fields from `template.fields` but expects separate `dnpFields`/`dnpFieldDetails` properties for nested restoration; the persisted DTO contains name and a flattened fields list. This matches the observed failure, while the exact deployed build revision remains unestablished. [Recorded rerun](../reports/republic/runs/2026-10-19T02-29-03-EDT-Republic-Import-Templates/summary.json).

## Import-template Reuse empties templates without identity columns

Observed on Republic dev on 19 October 2026. `reuseWithoutIdentityPreservesFields` fails for both Assets and Device.

1. Save a uniquely named Assets template selecting Type and Tracking Class, or a Device template selecting Device Model Type and Imei. The builder allows these definitions to be saved.
2. Reload and Preview the saved definition; its two fields are present.
3. Close Preview and click Reuse Template from the freshly loaded page.

Expected: Reuse restores the two saved fields. Observed: the builder has no selected fields (2 expected, 0 actual). Screenshots: [Assets](../reports/republic/failures/reuseWithoutIdentityPreservesFields-182739141987083.png), [Device](../reports/republic/failures/reuseWithoutIdentityPreservesFields-182745710930666.png). Neither reduced selection was saved.

Local `editTemplate()` chooses a module only when the saved fields contain Name or Device Name; otherwise the fresh builder has no schema controls to select. These two scenarios cover one module-inference issue. [Recorded run](../reports/republic/runs/2026-10-19T02-48-17-EDT-Republic-Template-Partial-Field-Reuse/summary.json). All own template definitions were deleted after the assertions.

## Map Markers carries cancelled customer targets into another customer

Observed on Republic dev on 19 October 2026. The user confirmed that cancelling must clear the targets. Enabled regression: `RepublicMapMarkersTest.cancelledCustomerTargetsDoNotLeak`.

1. Create two disposable customers A and B with an own profile and open admin Map Markers.
2. Select customer A, click a tracking-class row, open Apply and explicitly select A in Bulk Apply.
3. Close Bulk Apply without saving, select customer B, click a row and open Apply again.
4. Inspect the checked customer options in the dropdown before any save.

Expected: the cancelled A target is absent. Observed: both A and B remain selected. The test closes the dialog before its assertion fails; it never saves this unexpected target set. [Recorded run](../reports/republic/runs/2026-10-19T03-15-57-EDT-Republic-Map-Markers/summary.json) and [fixture/selection ledger](../reports/republic/E2E-Republic-Markers-d6461c39-fixtures.txt).

Local source has a matching mechanism: `applyChanges()` pushes the current customer into `multipleSelectedCustomer`, while closing the dialog and `onCustomerChange()` do not clear that array. Successful saving clears it. This is a source-based explanation; the deployed build revision has not been established. Both customers and their profile were deleted after the assertion. No product-source fix has been applied.

The cancellation failure repeated in [the focused verification](../reports/republic/runs/2026-10-19T03-37-58-EDT-Republic-Map-Markers-Verification/summary.json). The positive lifecycle passed after animation waits were added; it explicitly chooses exact owned target sets before saving.


## Admin report Cancel drops an edited recipient from the displayed list

Observed on Republic dev on 19 October 2026. Enabled regression: `RepublicAdminReportDraftTest.editExistingRecipientCancel`, for Billing Report, Health Report and Trial Health Report. The [30-case run](../reports/republic/runs/2026-10-19T23-33-30-EDT-Republic-Admin-Report-Drafts/summary.json) passed 27 cases and failed these three variants; the [focused run](../reports/republic/runs/2026-10-19T23-37-54-EDT-Republic-Admin-Report-Chip-Cancel/summary.json) reproduced all three.

1. Open Admin → Reports → Automated Reports and select a report tab.
2. Note the stored recipient list, click Edit, click an existing recipient chip to edit it, and enter the own test alias.
3. Click Cancel without Save or Trigger.
4. Inspect the read-only recipient list, then fully reload the page.

Expected: Cancel restores the complete original list immediately. Observed: the edited original recipient is missing after Cancel. Billing changes from 1 displayed recipient to 0; Health and Trial Health change from 3 to 2. The report time is unchanged and the remaining recipients are a subset of the originals. Full reload restores the original stored configuration in every variant. No valid Save or Trigger is exposed by the test helper.

[Redacted counts, fingerprints and artifact paths](evidence/ADMIN_REPORT_CHIP_CANCEL.json) preserve the evidence without recipient strings. [Billing after Cancel](../reports/republic/failures/E2E-Republic-AdminReport-622dd065-chip-cancel-Billing-Report.png) shows the empty read-only list. Both runs' final fingerprints equal their baselines for all three tabs; the server settings remain unchanged. Each focused case reloads and verifies the stored baseline before reporting the Cancel assertion failure. The regression stays enabled in the full and standalone suites; it is outside the CRUD suite because valid schedule saves are excluded.

Local source has a matching mechanism: `InputChipsComponent.editChip()` splices `currentValues` in place, while `ReportFormComponent` patches the input data into the form and later uses that same data for Cancel. This is consistent with the client-side loss of the edited original value. Reference files: `Frontend/angular/src/app/shared/ui-components/input-chips/input-chips.component.ts` and `Frontend/angular/src/app/web-components/admin-reports/components/report-form/report-form.component.ts` at frontend reference `948dae7d91`. The exact deployed revision and final root cause remain unestablished. No product-source fix has been applied.
