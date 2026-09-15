# AI QA Agent Architecture

This platform should reuse the NovaAssure automation framework before generating new tests.

The core knowledge sources are:

- `automation-knowledge/catalog.json`
- `automation-knowledge/qa-graph.json`
- `automation-knowledge/regression-intelligence.json`
- `automation-knowledge/git-change-index.json`

## Shared Contract

Every agent should read and update the same platform object.

```json
{
  "metadata": {
    "ticket": "",
    "module": "",
    "environment": "QA",
    "build": ""
  },
  "requirementGraph": {},
  "automationKnowledge": {},
  "automationPlan": {},
  "executionPlan": [],
  "executionResults": [],
  "validation": {},
  "defects": [],
  "report": {}
}
```

## Agent 1: Requirement Engineer

Purpose: Convert Jira, PRD, Swagger/OpenAPI, Figma notes, or pasted text into a requirement graph.

Reads:

- Jira story text
- Acceptance criteria
- API notes
- UI notes
- `automation-knowledge/qa-graph.json`

Produces:

- business capability
- entities
- business rules
- APIs
- UI surfaces
- dependencies
- risks
- open questions

Decision rule:

- Map every story to one or more `qa-graph.capabilities[]`.
- If no capability matches, create a proposed capability instead of forcing a bad match.

## Agent 2: Automation Engineer

Purpose: Decide whether to reuse, extend, or generate automation.

Reads:

- requirement graph
- `automation-knowledge/catalog.json`
- `automation-knowledge/qa-graph.json`
- `automation-knowledge/git-change-index.json`

Produces:

- automation plan
- reuse candidates
- missing coverage
- proposed Java classes/methods
- TestNG suite placement

Decision rule:

- Reuse existing Java tests when endpoint or capability coverage exists.
- Extend existing classes before creating new classes.
- Use `BaseApiTest` for REST Assured API tests.
- Use existing page objects before adding Selenium locators to tests.
- Generate new automation only for meaningful gaps.

## Agent 3: Execution Engineer

Purpose: Run the right tests in the right environment.

Reads:

- automation plan
- runtime environment
- TestNG suites
- Maven configuration

Runs:

- API suite: `mvn test -DsuiteXmlFile=testng-api.xml`
- UI suite: `mvn test -DsuiteXmlFile=testng-ui.xml`
- tracking regression: `mvn test -DsuiteXmlFile=testng-tracking-regression.xml`
- request suite: `mvn test -DsuiteXmlFile=testng-request.xml`

Produces:

- execution results
- report paths
- failed classes/methods
- screenshots

Decision rule:

- Prefer the smallest suite that covers the impacted capability.
- Expand to related capability suites when the graph shows side effects.

## Agent 4: Validation Engineer

Purpose: Decide whether the system behavior is correct.

Reads:

- execution results
- API responses
- DB/Mongo results when available
- event/activity/alert evidence
- business rules

Produces:

- pass/fail verdict
- confidence score
- evidence
- suspected root cause area

Decision rule:

- Do not validate only status code.
- Validate business logic, enums, required fields, event sequence, activity feed, exceptions, and alert side effects.

## Agent 5: Bug Engineer

Purpose: Create high-quality Jira defects when confidence is high.

Reads:

- validation output
- failed test evidence
- request/response
- screenshots
- logs
- DB/event evidence
- related capability graph

Produces:

- Jira summary
- steps to reproduce
- expected result
- actual result
- evidence
- suspected RCA
- regression impact
- priority recommendation

Decision rule:

- Create automatically only when confidence is high and evidence is sufficient.
- Otherwise produce a human-review defect draft.

## Regression Intelligence

Use `automation-knowledge/regression-intelligence.json` and `automation-knowledge/git-change-index.json` before selecting suites.

Example:

```text
Changed: Status API
Impacted: Status & Exceptions, Activity Feed, Alerts, Haul Requests, Assets
Recommended suites: testng-api.xml, testng-ui.xml, testng-tracking-regression.xml
Coverage gap: api/asset-status/{id} has Postman coverage but no Java REST Assured test
```

## Code Generation Rules

- Search the catalog first.
- Reuse `BaseApiTest` for API authentication and HTTP helpers.
- Reuse existing page objects for UI flows.
- Add tests to the narrowest relevant TestNG suite.
- Keep generated tests deterministic and data-aware.
- After adding tests, rerun the indexer so the catalog learns the new coverage.

