# Module Completion Template

Use this template when a module is considered functionally complete and you want a standard QA handoff pack without rewriting the same prompt each time.

## Short Prompt To Use

You can now use short requests like:

- `Request module complete. Use module completion template.`
- `Tracking module complete. Generate QA coverage pack.`
- `Customer module complete. Give manual and automation coverage as per repo standards.`

## Default Output Expected

When this template is requested, the response should include:

1. module summary
2. manual test cases
3. automation test coverage
4. current automated vs pending coverage
5. reusable methods/utilities/constants
6. risks, assumptions, and environment dependencies
7. suggested next automation priorities

## Standard Response Structure

### 1. Module Summary

Include:

- module name
- major features covered
- relevant pages/tests already present in the repo

### 2. Manual Test Cases

List manual test cases covering:

- positive scenarios
- negative scenarios
- validations
- filters/sorts/search, if applicable
- navigation and permissions, if applicable
- edge cases based on observed implementation

Recommended columns:

- Test Case ID
- Scenario
- Preconditions
- Steps
- Expected Result
- Priority

### 3. Automation Test Cases / Coverage

Split into:

- already automated
- good candidates for automation next
- not ideal for automation or lower-priority automation

For automation coverage, mention:

- test class names
- page object methods reused
- gaps in current coverage

### 4. Current Coverage Summary

Provide a quick summary such as:

- total key scenarios identified
- already automated count
- pending automation count
- approximate automation coverage percentage

This can be approximate if the module is still evolving.

### 5. Reuse Opportunities

Call out:

- common methods already reused
- duplicated logic that should move to utilities
- constants that should be centralized
- page-specific logic that should stay in page objects

Follow:

- `docs/AUTOMATION_STANDARDS.md`
- `docs/STORY_TO_TEST_GUIDE.md`
- `docs/REUSE_RULES.md`

### 6. Risks / Assumptions / Dependencies

Mention anything that affects coverage quality, such as:

- unstable locators
- environment-specific test data
- incomplete flows
- API/server-side issues
- dependency on existing dev data

### 7. Recommended Next Steps

End with prioritized next actions such as:

- automate high-value pending cases
- refactor repeated methods
- stabilize flaky waits
- add suite registration
- update documentation or matrix coverage

## Default Working Rules

When using this template:

- inspect the existing codebase first
- use repo standards as the default instruction source
- do not assume coverage; verify from tests/pages present in the repo
- prefer reuse recommendations that fit the current architecture
- distinguish clearly between what exists and what is only recommended

## One-Line Trigger

The simplest trigger going forward is:

`<Module Name> module complete. Use module completion template.`
