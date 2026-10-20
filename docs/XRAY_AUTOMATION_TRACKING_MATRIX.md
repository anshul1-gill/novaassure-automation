# NovaAssure Xray Automation Tracking Matrix

> **Total Automated Scenarios**: 382
> **Folders Covered**: `/Regression`, `/Smoke`, `/UAT`
> **Sync Status**: Automated from `src/test/java` via `scripts/sync-xray-matrix.py`

| Module | Feature | Xray Key | Scenario Summary | Xray Folder | Suite | Method |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| General | General Automation | `NOV-9736` | Navigate to Users Revamp page | `/Regression` | Regression | `AddAdminUser.verifyNavigateToUsersRevamp` |
| General | General Automation | `NOV-7682` | Click Add User and verify form loads | `/Regression` | Regression | `AddAdminUser.verifyAddUserFormLoads` |
| General | General Automation | `NOV-7018` | Fill and submit Add User form for Non-Super Admin | `/Regression` | Regression | `AddAdminUser.verifyAddNonSuperAdminUser` |
| General | General Automation | `NOV-7460` | Navigate to Add User again for next test | `/Regression` | Regression | `AddAdminUser.verifyNavigateToAddUserAgain` |
| General | General Automation | `NOV-1960` | Fill and submit Add User form for Super Admin | `/Regression` | Regression | `AddAdminUser.verifyAddSuperAdminUser` |
| General | General Automation | `NOV-9316` | Navigate to Alerts -> Manage Alerts (Revamp) | `/Regression` | Regression | `DeleteManageAlert.testNavigateToManageAlertsRevamp` |
| General | General Automation | `NOV-3923` | Fill Create Alert Step 1: Basic Information | `/Regression` | Regression | `DeleteManageAlert.testCreateAlertStep1_BasicInfo` |
| General | General Automation | `NOV-3850` | Fill Create Alert Step 2: Notification Schedule | `/Regression` | Regression | `DeleteManageAlert.testCreateAlertStep2_NotificationSchedule` |
| General | General Automation | `NOV-6494` | Fill Create Alert Step 3: Assignments and Save | `/Regression` | Regression | `DeleteManageAlert.testCreateAlertStep3_Assignments` |
| General | General Automation | `NOV-9605` | Verify Delete Flow from Detail Page | `/Regression` | Regression | `DeleteManageAlert.testDeleteAlert` |
| General | General Automation | `NOV-6601` | Create 5 alerts and go back to listing screen | `/Regression` | Regression | `ListingPageActions.testBulkCreateAlerts` |
| General | General Automation | `NOV-4667` | Bulk Delete the 5 created alerts | `/Regression` | Regression | `ListingPageActions.testBulkDeleteAlerts` |
| General | General Automation | `NOV-5091` | Navigate to Alerts -> Manage Alerts (Revamp) | `/Regression` | Regression | `ManageAlertsTest.testNavigateToManageAlertsRevamp` |
| General | General Automation | `NOV-6946` | Fill Create Alert Step 1: Basic Information | `/Regression` | Regression | `ManageAlertsTest.testCreateAlertStep1_BasicInfo` |
| General | General Automation | `NOV-7588` | Fill Create Alert Step 2: Notification Schedule | `/Regression` | Regression | `ManageAlertsTest.testCreateAlertStep2_NotificationSchedule` |
| General | General Automation | `NOV-3382` | Fill Create Alert Step 3: Assignments | `/Regression` | Regression | `ManageAlertsTest.testCreateAlertStep3_Assignments` |
| General | General Automation | `NOV-6498` | Verify Edit Flow from Detail Page | `/Regression` | Regression | `ManageAlertsTest.testEditAlert` |
| Core UI | Customer Assets CRUD | `NOV-5678` | Add Fixed Asset | `/Regression/Core UI/Customer Assets` | Regression | `AddAsset.addFixedAsset` |
| Core UI | Customer Assets CRUD | `NOV-9507` | Add Mobile Asset | `/Regression/Core UI/Customer Assets` | Regression | `AddAsset.addMobileAsset` |
| Core UI | Customer Assets CRUD | `NOV-2153` | Add Vehicle Asset | `/Regression/Core UI/Customer Assets` | Regression | `AddAsset.addVehicleAsset` |
| Core UI | Customer Assets CRUD | `NOV-4030` | Click power button and cancel using No | `/Regression/Core UI/Customer Assets` | Regression | `AssetsListingPageTest.listingPowerToggleCancel` |
| Core UI | Customer Assets CRUD | `NOV-7493` | Click power button and confirm using Yes to deactivate | `/Regression/Core UI/Customer Assets` | Regression | `AssetsListingPageTest.listingPowerToggleConfirm` |
| Core UI | Customer Assets CRUD | `NOV-2331` | Click power button and confirm using Yes to re-activate | `/Regression/Core UI/Customer Assets` | Regression | `AssetsListingPageTest.listingPowerToggleActivate` |
| Core UI | Customer Assets CRUD | `NOV-4221` | Open Actions and navigate to View Grouped Assets | `/Regression/Core UI/Customer Assets` | Regression | `AssetsListingPageTest.listingSelectAndActions` |
| Core UI | Customer Assets CRUD | `NOV-9976` | Select AUTO assets and submit Bulk Action -> Request flow | `/Regression/Core UI/Customer Assets` | Regression | `AssetsListingPageTest.listingBulkActionRequest` |
| Core UI | Customer Assets CRUD | `NOV-1982` | Select assets using header checkbox and perform Bulk Action -> Upload using Final_Asset_Data.xlsx | `/Regression/Core UI/Customer Assets` | Regression | `AssetsListingPageTest.listingBulkActionUpload` |
| Core UI | Customer Assets CRUD | `NOV-3764` | Select AUTO/METRO assets and perform Bulk Action -> Delete from listing | `/Regression/Core UI/Customer Assets` | Regression | `AssetsListingPageTest.listingBulkDelete` |
| Core UI | Customer Assets CRUD | `NOV-6249` | Cleanup automation assets created for listing tests | `/Regression/Core UI/Customer Assets` | Regression | `AssetsListingPageTest.cleanup` |
| Core UI | Customer Assets CRUD | `NOV-4509` | Add Fixed asset end-to-end | `/Regression/Core UI/Customer Assets` | Regression | `CrudFixed.addAssetsFixed` |
| Core UI | Customer Assets CRUD | `NOV-2406` | Edit form validations for Fixed asset | `/Regression/Core UI/Customer Assets` | Regression | `CrudFixed.editAssetsValidation` |
| Core UI | Customer Assets CRUD | `NOV-3071` | Edit Fixed asset | `/Regression/Core UI/Customer Assets` | Regression | `CrudFixed.editAssetsFixed` |
| Core UI | Customer Assets CRUD | `NOV-6448` | Delete Fixed asset | `/Regression/Core UI/Customer Assets` | Regression | `CrudFixed.deleteAssetsFixed` |
| Core UI | Customer Assets CRUD | `NOV-5981` | Add Mobile asset end-to-end | `/Regression/Core UI/Customer Assets` | Regression | `CrudMobile.addAssetsMobile` |
| Core UI | Customer Assets CRUD | `NOV-8115` | Edit form validations for Mobile asset | `/Regression/Core UI/Customer Assets` | Regression | `CrudMobile.editAssetsValidation` |
| Core UI | Customer Assets CRUD | `NOV-5906` | Edit Mobile asset | `/Regression/Core UI/Customer Assets` | Regression | `CrudMobile.editAssetsMobile` |
| Core UI | Customer Assets CRUD | `NOV-1491` | Delete Mobile asset | `/Regression/Core UI/Customer Assets` | Regression | `CrudMobile.deleteAssetsMobile` |
| Core UI | Customer Assets CRUD | `NOV-3263` | Add Vehicle asset end-to-end | `/Regression/Core UI/Customer Assets` | Regression | `CrudVehicle.addAssetsVehicle` |
| Core UI | Customer Assets CRUD | `NOV-8504` | Edit form validations for Vehicle asset | `/Regression/Core UI/Customer Assets` | Regression | `CrudVehicle.editAssetsValidation` |
| Core UI | Customer Assets CRUD | `NOV-5275` | Edit Vehicle asset | `/Regression/Core UI/Customer Assets` | Regression | `CrudVehicle.editAssetsVehicle` |
| Core UI | Customer Assets CRUD | `NOV-8383` | Delete Vehicle asset | `/Regression/Core UI/Customer Assets` | Regression | `CrudVehicle.deleteAssetsVehicle` |
| Core UI | Reports & Settings | `NOV-8286` | Click 'Reports' in sidebar | `/Regression/Core UI/Reports & Settings` | Regression | `AlertReportsTest.testNavigateToReports` |
| Core UI | Reports & Settings | `NOV-2161` | Verify categories | `/Regression/Core UI/Reports & Settings` | Regression | `AlertReportsTest.testVerifyAllReportCategories` |
| Core UI | Reports & Settings | `NOV-1145` | Click '+' on Alert Reports | `/Regression/Core UI/Reports & Settings` | Regression | `AlertReportsTest.testOpenChildListing` |
| Core UI | Reports & Settings | `NOV-5201` | Fill Step 1 | `/Regression/Core UI/Reports & Settings` | Regression | `AlertReportsTest.testFillReportConfigAndNext` |
| Core UI | Reports & Settings | `NOV-3529` | Verify Preview | `/Regression/Core UI/Reports & Settings` | Regression | `AlertReportsTest.testPreviewStepAndNext` |
| Core UI | Reports & Settings | `NOV-2784` | Finalize and Save | `/Regression/Core UI/Reports & Settings` | Regression | `AlertReportsTest.testFinalizeAndSaveReport` |
| Core UI | Reports & Settings | `NOV-6857` | Edit cycle | `/Regression/Core UI/Reports & Settings` | Regression | `AlertReportsTest.testEditManualReportAllDataSources` |
| Core UI | Reports & Settings | `NOV-5788` | Delete manual report | `/Regression/Core UI/Reports & Settings` | Regression | `AlertReportsTest.testDeleteReport` |
| Core UI | Reports & Settings | `NOV-1502` | Create Automated Report | `/Regression/Core UI/Reports & Settings` | Regression | `AlertReportsTest.testCreateAutomatedReport` |
| Core UI | Reports & Settings | `NOV-8986` | Edit Automated Report | `/Regression/Core UI/Reports & Settings` | Regression | `AlertReportsTest.testEditAutomatedReport` |
| Core UI | Reports & Settings | `NOV-6720` | Delete Automated Report | `/Regression/Core UI/Reports & Settings` | Regression | `AlertReportsTest.testDeleteAutomatedReport` |
| Core UI | Reports & Settings | `NOV-5769` | Expand category | `/Regression/Core UI/Reports & Settings` | Regression | `AlertReportsTest.testExpandCategoryInParentListing` |
| Core UI | Reports & Settings | `NOV-4728` | Click 'Reports' in sidebar → /report-category loads | `/Regression/Core UI/Reports & Settings` | Regression | `AssetsReportTest.testNavigateToReports` |
| Core UI | Reports & Settings | `NOV-2531` | All 9 report categories visible in the listing | `/Regression/Core UI/Reports & Settings` | Regression | `AssetsReportTest.testVerifyAllReportCategories` |
| Core UI | Reports & Settings | `NOV-7821` | Click '+' on 'Asset Reports' → Configure Report wizard Step 1 loads at /report-category/parent/child | `/Regression/Core UI/Reports & Settings` | Regression | `AssetsReportTest.testOpenChildListing` |
| Core UI | Reports & Settings | `NOV-4227` | Fill Step 1: Components + Date Range + Data Source + Time Interval + Items → click Next | `/Regression/Core UI/Reports & Settings` | Regression | `AssetsReportTest.testFillReportConfigAndNext` |
| Core UI | Reports & Settings | `NOV-3285` | Step 2 Preview loads with data → verify success toast and data table → click Next | `/Regression/Core UI/Reports & Settings` | Regression | `AssetsReportTest.testPreviewStepAndNext` |
| Core UI | Reports & Settings | `NOV-9750` | Step 3 Finalize: enter report name → Save → verify in child listing | `/Regression/Core UI/Reports & Settings` | Regression | `AssetsReportTest.testFinalizeAndSaveReport` |
| Core UI | Reports & Settings | `NOV-8808` | Edit the saved manual report → cycle through all 23 data sources one by one → verify save after each | `/Regression/Core UI/Reports & Settings` | Regression | `AssetsReportTest.testEditManualReportAllDataSources` |
| Core UI | Reports & Settings | `NOV-7833` | Delete the created sub-report → confirm → verify removed from listing | `/Regression/Core UI/Reports & Settings` | Regression | `AssetsReportTest.testDeleteReport` |

*...and 322 more test scenarios. Refer to XRAY_AUTOMATION_TRACKING_MATRIX.csv for full spreadsheet data.*
