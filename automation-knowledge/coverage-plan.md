# Coverage Agent Plan

Generated: 2026-07-04T20:08:48.241Z

## Coverage Summary

- Matched endpoints: 15
- Java-covered endpoints: 0
- Postman-covered endpoints: 13
- Missing Java coverage: 13
- Java coverage: 0%

## Matched Capabilities

- Status & Exceptions (status-exceptions) - score 1021

## Missing Coverage

- High: `GET api/asset-status/{id}` - Postman request exists but no Java REST Assured test was found.
- High: `GET api/asset-status/exceptions` - Postman request exists but no Java REST Assured test was found.
- Medium: `POST api/devices/status` - Postman request exists but no Java REST Assured test was found.
- High: `GET api/exception` - Postman request exists but no Java REST Assured test was found.
- High: `GET api/exception/{id}` - Postman request exists but no Java REST Assured test was found.
- Medium: `GET api/v1/tutorial/status` - Postman request exists but no Java REST Assured test was found.
- High: `GET api/activity/events/list` - Postman request exists but no Java REST Assured test was found.
- High: `GET api/alerts/events` - Postman request exists but no Java REST Assured test was found.
- Medium: `GET api/tracking/dnp/latest-gps-event/{id}` - Postman request exists but no Java REST Assured test was found.
- Medium: `PUT api/admin/organizations/changeOrgStatus/{id}` - Postman request exists but no Java REST Assured test was found.
- Medium: `GET api/tracking/dnp/gps-events/{id}` - Postman request exists but no Java REST Assured test was found.
- Medium: `PUT api/view/status/{id}` - Postman request exists but no Java REST Assured test was found.
- Medium: `GET events/loadLast` - Postman request exists but no Java REST Assured test was found.

## Reuse Candidates


## Automation Plan

Strategy: reuse-and-generate-missing-coverage

- Create/extend StatusExceptionsApiTest for `GET api/asset-status/{id}` in testng-api.xml
- Create/extend StatusExceptionsApiTest for `GET api/asset-status/exceptions` in testng-api.xml
- Create/extend StatusExceptionsApiTest for `POST api/devices/status` in testng-api.xml
- Create/extend StatusExceptionsApiTest for `GET api/exception` in testng-api.xml
- Create/extend StatusExceptionsApiTest for `GET api/exception/{id}` in testng-api.xml
- Create/extend StatusExceptionsApiTest for `GET api/v1/tutorial/status` in testng-api.xml
- Create/extend StatusExceptionsApiTest for `GET api/activity/events/list` in testng-api.xml
- Create/extend StatusExceptionsApiTest for `GET api/alerts/events` in testng-api.xml
- Create/extend StatusExceptionsApiTest for `GET api/tracking/dnp/latest-gps-event/{id}` in testng-api.xml
- Create/extend StatusExceptionsApiTest for `PUT api/admin/organizations/changeOrgStatus/{id}` in testng-api.xml
- Create/extend StatusExceptionsApiTest for `GET api/tracking/dnp/gps-events/{id}` in testng-api.xml
- Create/extend StatusExceptionsApiTest for `PUT api/view/status/{id}` in testng-api.xml

## Recommended Suites

- testng-api.xml
- testng-ui.xml
- testng-tracking-regression.xml
- testng-request.xml

