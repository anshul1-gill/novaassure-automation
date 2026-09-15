# Jira Story To Test Guide

This guide defines how to convert a Jira story into automation work in the NovaAssure framework.

## Goal

A Jira story should be translated into testable automation without re-deciding the structure every time.

## Input Needed From Jira

Before starting automation, collect:

- module name
- story summary
- acceptance criteria
- environment assumptions
- test data or known assets/users
- negative cases, if any
- whether the story is UI, API, or both

If any of these are missing, note the gap before implementation.

## Story Classification

Classify the story first:

- UI functional flow
- UI filter/sort/validation flow
- API endpoint coverage
- cross-module flow
- regression update to existing feature

This determines whether you create a new page method, update an existing one, or only extend an existing test.

## Standard Delivery Workflow

1. Read the story and acceptance criteria.
2. Identify the affected module.
3. Search for existing page classes, tests, constants, and utilities in that module.
4. Reuse existing methods first.
5. Extract common logic if the story introduces reusable behavior.
6. Add or update tests.
7. Add suite coverage if appropriate.
8. Run at least compile-level validation.

## UI Story Mapping

For UI stories, convert the story into:

- page entry/navigation method
- page-level action methods
- validation points
- reusable helpers if the interaction pattern is repeated

Example mapping:

- Jira says "User can create haul request from tracking page"
- page methods might become:
  - `openTrackingFromSidebar()`
  - `openIndividualTrackingPageForAsset(...)`
  - `submitIndividualTrackingRequest(...)`
- test validates:
  - request created successfully
  - no error toast
  - expected request status visible on Request page

## API Story Mapping

For API stories, convert the story into:

- endpoint under test
- auth requirement
- positive case assertions
- negative case assertions
- required reusable request setup
- documentation update in API matrix

## Acceptance Criteria To Assertions

Each acceptance criterion should map to at least one assertion or one explicit documented non-automated limitation.

Good example:

- AC: "Request page should show canceled status after update"
- Assertion: `isHaulRequestVisibleWithStatus(assetName, "CANCELED")`

Weak example:

- only checking that the page opened

## Naming Conventions

Use names that describe behavior clearly.

- page methods: `open...`, `submit...`, `update...`, `apply...`, `is...`
- test methods: `verify...`, `test...`
- constants: uppercase with focused business meaning

## When To Create A New Page Method

Create a new page method when:

- the interaction is business meaningful
- the logic is repeated or likely to repeat
- the test becomes noisy without extraction

Do not create a shared method for a one-line action unless it improves readability.

## When To Create A New Utility Method

Create or extend a utility only when the behavior is cross-module and not page-specific.

Good utility candidates:

- dropdown helpers
- multiselect helpers
- document/panel waits
- repeated browser interaction fallbacks

Bad utility candidates:

- module-specific request form behavior
- tracking-only locators
- request-page-only table flows

## Test Data Rules

- prefer environment-configured or known stable data
- avoid burying sensitive values directly in code
- keep hardcoded sample business data minimal and obvious
- if the story depends on fragile dev data, mention that in the test or docs

## Story Completion Notes

When a story is finished, the closeout should say:

- what was automated
- what was reused
- what new shared logic was extracted
- what validation was performed
- what is still environment-dependent or risky

## Standard Output For Future Story Work

Unless the story requires a deviation, new work in this repo should aim to produce:

- one updated or new page object
- one updated or new test class
- extracted helper logic if repeated
- suite entry if needed
- minimal doc update when coverage or framework expectations change
