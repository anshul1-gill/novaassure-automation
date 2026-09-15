# Automation Knowledge Catalog

Generated: 2026-07-04T19:58:39.896Z
Repository: /Users/ditsdev/novaassure-automation

## Counts

- Java classes: 63
- API test classes: 4
- UI test classes: 29
- Page objects: 16
- Utilities: 5
- TestNG suites: 8
- Postman collections: 2
- Postman requests: 635
- Unique endpoints: 275
- Business capabilities: 11

## Business Capability Coverage

- Status & Exceptions: 15 endpoints, 0 with Java tests, 13 with Postman
- Activity Feed: 16 endpoints, 0 with Java tests, 16 with Postman
- Alerts: 10 endpoints, 1 with Java tests, 10 with Postman
- Haul Requests: 20 endpoints, 1 with Java tests, 16 with Postman
- Assets: 42 endpoints, 1 with Java tests, 41 with Postman
- Fill Level: 13 endpoints, 0 with Java tests, 13 with Postman
- Compactor: 10 endpoints, 0 with Java tests, 10 with Postman
- Tracking: 31 endpoints, 1 with Java tests, 31 with Postman
- Geofence: 48 endpoints, 0 with Java tests, 39 with Postman
- Authentication: 8 endpoints, 1 with Java tests, 5 with Postman
- Customer: 31 endpoints, 4 with Java tests, 30 with Postman

## High Value Endpoint Coverage

- `POST api/activity/add/saved-search` - Java tests: 0, Postman: 2, Docs: 0
- `DELETE api/activity/delete/saved-search/{id}` - Java tests: 0, Postman: 2, Docs: 0
- `PUT api/activity/edit/saved-search/{id}` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/activity/events/list` - Java tests: 0, Postman: 2, Docs: 0
- `POST api/activity/list` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/activity/savedSearch-list` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/activity/vehicle-groups` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/activity/vehicles` - Java tests: 0, Postman: 2, Docs: 0
- `GET,POST api/alerts` - Java tests: 4, Postman: 4, Docs: 1
- `GET api/alerts/events` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/alerts/geofence/list` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/alerts/list` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/asset-status/{id}` - Java tests: 0, Postman: 1, Docs: 0
- `GET api/asset-status/exceptions` - Java tests: 0, Postman: 1, Docs: 0
- `GET api/assets` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/assets/{id}` - Java tests: 0, Postman: 2, Docs: 0
- `GET,POST api/assets/{id}/images` - Java tests: 0, Postman: 4, Docs: 0
- `POST api/assets/add` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/assets/addDetails` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/assets/battery-graph/{id}` - Java tests: 0, Postman: 2, Docs: 0
- `POST api/assets/bulk-create` - Java tests: 0, Postman: 2, Docs: 0
- `POST api/assets/bulk-delete` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/assets/download-template` - Java tests: 0, Postman: 2, Docs: 0
- `PUT api/assets/edit/{id}` - Java tests: 0, Postman: 2, Docs: 0
- `DELETE api/assets/images/{id}` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/assets/location-history/{id}` - Java tests: 0, Postman: 2, Docs: 0
- `POST api/assets/save-search` - Java tests: 0, Postman: 2, Docs: 0
- `DELETE,GET,PUT api/assets/saved-search/{id}` - Java tests: 0, Postman: 6, Docs: 0
- `GET api/assets/saved-searches` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/assets/tools/{id}` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/bin-fill-estimate/{id}` - Java tests: 0, Postman: 2, Docs: 1
- `GET api/bin-fill-estimate/history/{id}` - Java tests: 0, Postman: 2, Docs: 1
- `GET api/bin-fill-estimate/history/{id}/range` - Java tests: 0, Postman: 2, Docs: 1
- `DELETE api/bin-fill-estimate/reset/{id}` - Java tests: 0, Postman: 2, Docs: 1
- `GET api/bin-fill-estimate/statistics/{id}` - Java tests: 0, Postman: 2, Docs: 1
- `PUT api/custom-fields/assets/bulk-edit` - Java tests: 0, Postman: 2, Docs: 1
- `PUT api/custom-fields/assets/update` - Java tests: 0, Postman: 4, Docs: 1
- `GET api/exception` - Java tests: 0, Postman: 2, Docs: 0
- `GET api/exception/{id}` - Java tests: 0, Postman: 1, Docs: 0
- `GET api/fillLevel/asset/{id}/configuration` - Java tests: 0, Postman: 2, Docs: 1

## Reuse Guidance

- Search `catalog.json.endpoints` before generating any new API test.
- Reuse `BaseApiTest` for REST Assured authentication and common HTTP methods.
- Reuse page objects from `catalog.json.reusableAssets.pageObjects` for Selenium flows.
- Prefer extending an existing module class when endpoint/module tokens overlap.
- Feed this catalog into n8n before API discovery, response validation, and Codex code generation.

