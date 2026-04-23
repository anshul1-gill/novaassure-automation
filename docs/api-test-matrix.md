# NovaAssure — API Test Matrix

**Application:** NovaAssure (fleet.dev.novaassure.com)
**Base URL:** `https://fleet.dev.novaassure.com/`
**Source:** Postman Collection (Nova Assure.postman_collection.json)
**Last Updated:** 2026-04-07

---

## Summary

```
Total API Modules   : 30+
Total Endpoints     : 110+
Automated           : 5 (LoginApiTest.java)
Coverage            : ~5%
```

---

## 1. Authorization (2 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 1 | POST | `api/auth/login` | No | Valid login, invalid email, wrong password, empty body | P1 | YES — `LoginApiTest` |
| 2 | POST | `api/auth/refresh` | No | Valid refresh token, expired token, invalid token | P1 | NO |

---

## 2. Global Organization Report (4 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 3 | GET | `api/global-reports` | Yes | Get all reports, verify response structure | P2 | NO |
| 4 | GET | `api/global-reports/devices-by-customer/{id}` | Yes | Valid customer ID, invalid ID, no devices | P2 | NO |
| 5 | POST | `api/global-reports/download` | Yes | Download PDF, invalid format, empty IDs | P3 | NO |
| 6 | GET | `api/global-reports/organization/list` | Yes | Get org list, verify data, check count | P1 | YES — `LoginApiTest` |

---

## 3. Custom Fields (4 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 7 | DELETE | `api/custom-fields/delete` | Yes | Delete existing field, non-existent field | P2 | NO |
| 8 | PUT | `api/custom-fields/assets/update` | Yes | Update valid field, invalid assetId | P2 | NO |
| 9 | PUT | `api/custom-fields/assets/bulk-edit` | Yes | Bulk update multiple assets, empty array | P3 | NO |
| 10 | POST | `api/custom-fields/bulk-update-csv` | Yes | Upload valid CSV, invalid CSV, empty file | P3 | NO |

---

## 4. Alerts (2 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 11 | GET | `dashboard/alerts` | Yes | Get all alerts, filter by groupingType, empty result | P1 | NO |
| 12 | GET | `api/v2/alerts/list` | Yes | Get alerts v2, verify structure | P1 | NO |

---

## 5. New Customer Revamp (4 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 13 | POST | `api/admin/customers/add` | Yes | Add valid customer, duplicate, missing fields | P1 | NO |
| 14 | GET | `api/admin/customers` | Yes | Get all customers, verify list | P1 | NO |
| 15 | GET | `api/customers/list/?api_key=...` | No | Valid API key, invalid key | P2 | NO |
| 16 | GET | `api/customers/list/?api_key=...` | No | Different org API key | P2 | NO |

---

## 6. Remote Device Management (7 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 17 | POST | `api/devices/command` | No | Send valid command, invalid device | P2 | NO |
| 18 | POST | `api/devices/sms` | No | Send SMS command, invalid device | P3 | NO |
| 19 | POST | `api/devices/status` | No | Get status by UUID, invalid UUID | P2 | NO |
| 20 | POST | `api/commands/list` | No | List commands for devices | P2 | NO |
| 21 | GET | `remote-device-management/assets` | Yes | Get all RDM assets | P2 | NO |
| 22 | GET | `remote-device-management/device-configuration/{id}` | Yes | Get config by device ID | P3 | NO |
| 23 | GET | `api/devices/schedule` | Yes | Get device schedule | P3 | NO |

---

## 7. Reports Revamp (7 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 24 | GET | `api/report-categories` | Yes | Get all categories, admin vs non-admin | P2 | NO |
| 25 | GET | `api/report-categories/{id}` | Yes | Valid ID, invalid ID | P2 | NO |
| 26 | GET | `api/reports/options/{id}` | Yes | Get report config | P3 | NO |
| 27 | POST | `api/reports/data` | Yes | Get report data, empty filters | P2 | NO |
| 28 | POST | `api/reports/chart-data` | Yes | Get chart data | P3 | NO |
| 29 | GET | `api/report-categories/{id}/data` | Yes | Get summary cards | P2 | NO |
| 30 | POST | `api/internal/reports/by-category` | Yes | Internal report by category | P3 | NO |

---

## 8. Parent Reports (4 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 31 | POST | `api/reports/parent-reports` | Yes | Create report, missing fields | P2 | NO |
| 32 | GET | `api/reports/parent-reports/{id}` | Yes | Get by ID, invalid ID | P2 | NO |
| 33 | PUT | `api/reports/parent-reports/{id}` | Yes | Update report, invalid data | P2 | NO |
| 34 | DELETE | `api/reports/parent-reports/{id}` | Yes | Delete report, non-existent | P2 | NO |

---

## 9. Child Reports (4 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 35 | POST | `api/reports/child-reports` | Yes | Create child, invalid parent | P2 | NO |
| 36 | GET | `api/reports/parent-reports/{id}/child-reports` | Yes | Get all children | P2 | NO |
| 37 | PUT | `api/reports/child-reports/{id}` | Yes | Update child report | P3 | NO |
| 38 | DELETE | `api/reports/child-reports/{id}` | Yes | Delete child report | P3 | NO |

---

## 10. Hierarchy — Levels (4 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 39 | GET | `api/organization/levels` | Yes | Get all levels | P2 | NO |
| 40 | POST | `api/organization/levels` | Yes | Create level, duplicate | P2 | NO |
| 41 | PUT | `api/organization/levels/{id}` | Yes | Update level | P3 | NO |
| 42 | DELETE | `api/organization/levels/{id}` | Yes | Delete level | P3 | NO |

---

## 11. Hierarchy — Units (4 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 43 | GET | `api/organization/units` | Yes | Get all units | P2 | NO |
| 44 | POST | `api/organization/units` | Yes | Create unit | P2 | NO |
| 45 | PUT | `api/organization/units/{id}` | Yes | Update unit | P3 | NO |
| 46 | DELETE | `api/organization/units/{id}` | Yes | Delete unit | P3 | NO |

---

## 12. Hierarchy — Fields (4 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 47 | GET | `api/organization/fields` | Yes | Get all fields | P2 | NO |
| 48 | POST | `api/organization/fields` | Yes | Create field | P2 | NO |
| 49 | PUT | `api/organization/fields/{id}` | Yes | Update field | P3 | NO |
| 50 | DELETE | `api/organization/fields/{id}` | Yes | Delete field | P3 | NO |

---

## 13. Facility (8 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 51 | POST | `api/facility` | Yes | Create facility, missing fields | P2 | NO |
| 52 | GET | `api/facility` | Yes | Get all facilities | P2 | NO |
| 53 | GET | `api/facility/{id}` | Yes | Get by ID, invalid ID | P2 | NO |
| 54 | GET | `api/facility/campus` | Yes | Get campus facilities | P3 | NO |
| 55 | PUT | `api/facility/{id}` | Yes | Update facility | P2 | NO |
| 56 | PUT | `api/facility/image/title` | Yes | Update image title | P3 | NO |
| 57 | DELETE | `api/facility/{id}` | Yes | Delete facility | P2 | NO |
| 58 | DELETE | `api/facility/image/{id}` | Yes | Delete facility image | P3 | NO |

---

## 14. Building (8 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 59 | POST | `api/building` | Yes | Create building | P2 | NO |
| 60 | GET | `api/building` | Yes | Get all buildings | P2 | NO |
| 61 | GET | `api/building/{id}` | Yes | Get by ID | P2 | NO |
| 62 | GET | `api/building/{id}/floors-devices` | Yes | Building with floor/device info | P3 | NO |
| 63 | PUT | `api/building/{id}` | Yes | Update building | P3 | NO |
| 64 | PUT | `api/building/image/title` | Yes | Update image title | P3 | NO |
| 65 | DELETE | `api/building/{id}` | Yes | Delete building | P3 | NO |
| 66 | DELETE | `api/building/image/{id}` | Yes | Delete building image | P3 | NO |

---

## 15. Floor (10 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 67 | POST | `api/floor` | Yes | Create floor | P2 | NO |
| 68 | GET | `api/floor/{id}` | Yes | Get by ID | P2 | NO |
| 69 | GET | `api/floor` | Yes | Get all floors | P2 | NO |
| 70 | PUT | `api/floor/{id}` | Yes | Update floor | P3 | NO |
| 71 | PUT | `api/floor/image` | Yes | Update floor image | P3 | NO |
| 72 | DELETE | `api/floor/{id}` | Yes | Delete floor | P3 | NO |
| 73 | DELETE | `api/floor/image/{id}` | Yes | Delete floor image | P3 | NO |
| 74 | POST | `api/floor/device-link` | Yes | Link device to floor | P2 | NO |
| 75 | GET | `api/floor/assets/fixed` | Yes | Get fixed floor assets | P3 | NO |
| 76 | GET | `api/floor/new` | No | New request | P3 | NO |

---

## 16. Fill Level Estimate (7 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 77 | GET | `api/bin-fill-estimate/{id}` | Yes | Get current estimate | P2 | NO |
| 78 | GET | `api/bin-fill-estimate/statistics/{id}` | Yes | Get statistics | P2 | NO |
| 79 | GET | `api/bin-fill-estimate/history/{id}` | Yes | Get all history | P3 | NO |
| 80 | GET | `api/bin-fill-estimate/history/{id}/range` | Yes | Get by date range | P3 | NO |
| 81 | DELETE | `api/bin-fill-estimate/reset/{id}` | Yes | Reset statistics | P3 | NO |
| 82 | GET | `api/fillLevel/asset/{id}/configuration` | Yes | Get asset config | P2 | NO |
| 83 | GET | `api/fillLevel/assets-configuration` | Yes | Get all asset configs | P2 | NO |

---

## 17. Marker Engine (6 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 84 | POST | `api/markers` (customer-level) | Yes | Save customer markers | P2 | NO |
| 85 | POST | `api/markers` (org-selected) | Yes | Apply to selected customers | P2 | NO |
| 86 | POST | `api/markers` (org-all) | Yes | Apply to all customers | P2 | NO |
| 87 | GET | `api/markers?isAdminPanel=false` | Yes | Customer screen markers | P2 | NO |
| 88 | GET | `api/markers?isAdminPanel=true&customerId=` | Yes | Org screen preview | P3 | NO |
| 89 | GET | `api/markers/org/customers` | Yes | Get org customers dropdown | P3 | NO |

---

## 18. Compactor Config (4 endpoints)

| # | Method | Endpoint | Auth | Test Scenarios | Priority | Automated |
|---|:------:|----------|:----:|----------------|:--------:|:---------:|
| 90 | GET | `api/compactor-config` | Yes | Get compactor config | P2 | NO |
| 91 | GET | `api/fillLevel/assets-configuration` | Yes | Get all asset configs | P2 | NO |
| 92 | PUT | `api/compactor-config/default` | Yes | Update default config | P3 | NO |
| 93 | PUT | `api/compactor-config/asset` | Yes | Update asset config | P3 | NO |

---

## 19. Other Modules

| # | Method | Endpoint | Module | Auth | Priority | Automated |
|---|:------:|----------|--------|:----:|:--------:|:---------:|
| 94 | POST | `api/alerts` | Alert Revamp | Yes | P2 | NO |
| 95 | GET | `api/tracking/device/details/group?groupId=` | Group Bins | Yes | P3 | NO |
| 96 | GET | `api/tracking/dnp/{id}` | DNP3 | Yes | P3 | NO |
| 97 | GET | `api/tracking/dnp/gps-events/{id}` | DNP3 | Yes | P3 | NO |
| 98 | GET | `api/v1/tutorial/status` | Tutorial | Yes | P3 | NO |
| 99 | POST | `api/v1/tutorial/complete` | Tutorial | Yes | P3 | NO |
| 100 | GET | `api/admin/customer/options` | Customer Revamp | Yes | P2 | NO |
| 101 | POST | `api/tracking/graph/haul_fulfillment` | Haul Graph | Yes | P3 | NO |

---

## Coverage Summary by Module

| Module | Endpoints | Automated | Coverage |
|--------|:---------:|:---------:|:--------:|
| Authorization | 2 | 1 | 50% |
| Global Reports | 4 | 1 | 25% |
| Custom Fields | 4 | 0 | 0% |
| Alerts | 2 | 0 | 0% |
| Customer | 5 | 0 | 0% |
| Remote Device Mgmt | 7 | 0 | 0% |
| Reports Revamp | 7 | 0 | 0% |
| Parent Reports | 4 | 0 | 0% |
| Child Reports | 4 | 0 | 0% |
| Hierarchy (Levels/Units/Fields) | 12 | 0 | 0% |
| Facility | 8 | 0 | 0% |
| Building | 8 | 0 | 0% |
| Floor | 10 | 0 | 0% |
| Fill Level | 7 | 0 | 0% |
| Marker Engine | 6 | 0 | 0% |
| Compactor Config | 4 | 0 | 0% |
| Other | 8 | 0 | 0% |
| **TOTAL** | **~101** | **2** | **~2%** |

---

## Automation Priority Roadmap

| Phase | Modules | Why | Endpoints |
|-------|---------|-----|:---------:|
| Phase 1 (Now) | Authorization, Customers, Alerts | Core business flows | ~11 |
| Phase 2 (Next) | Reports, Global Reports, Hierarchy | Most used features | ~23 |
| Phase 3 (Later) | Facility, Building, Floor | CRUD operations | ~26 |
| Phase 4 (Future) | Fill Level, Markers, Compactor, RDM | Advanced features | ~30 |

---

## Automated Test Files

| File | Module | Tests | Status |
|------|--------|:-----:|:------:|
| `LoginApiTest.java` | Authorization + Global Reports | 5 | PASS |
| *(more to be created)* | — | — | — |

## Run Command

```bash
mvn test -DsuiteXmlFile=testng-api.xml
```
