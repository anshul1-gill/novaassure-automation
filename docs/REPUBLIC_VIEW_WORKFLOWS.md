# Isolated saved-view Apply/Default workflows

Status: **five PASS, zero FAIL, zero SKIP** in the [corrected run](../reports/republic/runs/2026-10-19T23-18-01-EDT-Republic-Saved-View-Workflows/summary.json). All nine configuration invocations passed, including cleanup and teardown. The class is included in the full and CRUD suites. Historical failures and skipped cases remain separate evidence.

```sh
mvn -o test -DsuiteXmlFile=testng-republic-view-workflows.xml -Dheadless=true -Djira.enabled=false
python3 scripts/record-republic-run.py
```

The backend `ViewService` selects, activates and resets views by authenticated customer ID and search type. A customer fixture therefore isolates active-view changes. The suite starts at the dev login, verifies principal Republic in Support without submitting a ticket, captures Republic's exact customer detail path, and records its active view in both portals before creating anything.

One UUID customer profile grants Assets and Asset Fields to one disposable active customer. Two unassigned Vehicle metadata assets and two asset-specific views belong to that customer. The runner switches through the visible customer table, verifies the principal and header, and gates every Apply/Default action on the exact owned customer name. No organization switch, hardware assignment, device command, report email or Support submission occurs.

Five cases cover customer/admin Apply and Default with immediate/reload row matching (two variants), cross-portal customer-scoped selection persistence, unsaved local filtering versus persisted Default, and active-view deletion falling back to Default while preserving the other own view.

Cleanup deletes only exact owned views/assets, restores the captured Republic customer path, verifies the original active-view selections in both portals, then deletes the fixture customer and its profile. The browser closes in a `finally` block even if cleanup fails. The fixture ledger records create intent before writes and restoration/deletion results. Setup failures preserve a screenshot; ordinary test failures use the existing failure-evidence hook.

## Evidence to date

- [Initial setup](../reports/republic/runs/2026-10-19T11-49-41-EDT-Republic-Saved-View-Workflows/summary.json): five skipped cases after an early empty profile-name read. The sole profile was deleted; Republic's Default selection remained unchanged in both portals. A refreshed exact-name wait repairs that read.
- [DNS failure](../reports/republic/runs/2026-10-19T11-52-52-EDT-Republic-Saved-View-Workflows/summary.json): dev hostname resolution failed before login; five skipped cases and no fixtures. A later HTTPS check returned 200 before retrying.
- [Save View setup timeout](../reports/republic/runs/2026-10-19T22-55-12-EDT-Republic-Saved-View-Workflows/summary.json): five skipped cases, no view created. Both assets, customer 1033 and profile 82 were deleted. Republic customer 348 was restored with Default unchanged in both portals.
- [Visible filter diagnostics](../reports/republic/runs/2026-10-19T23-01-50-EDT-Republic-Saved-View-Workflows/summary.json): five skipped cases. Asset Name stayed checked but the value label returned to `Select values`, so Save View correctly remained disabled. Both assets, customer 1034 and profile 83 were deleted; Republic 348/Default were restored and verified. [Setup screenshot](../reports/republic/failures/E2E-Republic-ViewFlow-af50eeeb-setup.png).

The workflow-specific picker now waits for the opening animation, clicks the option checkbox, verifies its checked state, and verifies the exact retained value after closing. Existing saved-view definition tests remain unchanged. The corrected run verified retained selections and successful Apply/Default behavior. The prior skipped attempts establish no Apply/Default product defect.

- [First executed workflows](../reports/republic/runs/2026-10-19T23-06-57-EDT-Republic-Saved-View-Workflows/summary.json): one PASS (unsaved local filtering/reload), four harness FAIL. Both exact picker values were retained and the views were created. Three cases hit a sidebar row covered by the fixed footer; the admin Default assertion incorrectly expected only fixture rows even though admin Assets intentionally lists organization-wide assets (`AssetFilterHelper.getFilteredAssets`). The row click now scrolls to the center and waits for animations; admin Default uses a unique fixture-prefix search while applied views must still return exactly their selected fixture.
- That run restored Republic and deleted both assets, but a renderer timeout interrupted view cleanup and prevented fixture customer/profile deletion. [The exact ledger](../reports/republic/E2E-Republic-ViewFlow-9f124f10-fixtures.txt) now ends in `RECOVERY_COMPLETED`: a separate fresh browser verified both views/assets absent, deleted customer 1035 and profile 84, restored Republic 348 and verified Default in both portals. Recovery is separate evidence, not a passing TestNG workflow case.

The corrected execution passed all five cases and all configuration invocations. [Fixture ledger](../reports/republic/E2E-Republic-ViewFlow-52994989-fixtures.txt) records deletion of both views/assets, customer 1036 and profile 85, restoration to Republic customer 348, and unchanged Default in both portals. Cleanup records a failing fixture name and still checks Republic's baseline after restoration if a fixture cleanup step fails.

Admin Default intentionally shows organization-wide assets. Its checks use an ordinary unique fixture-prefix search to locate both owned assets before/after reload; an applied saved view must return exactly its selected owned asset. The customer Default check requires exactly the two owned assets. The expanded combined suites have not been executed together; latest results are aggregated across archived module runs.
