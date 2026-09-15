# Reuse Rules

This document explains where shared logic should live in the NovaAssure automation framework.

## Main Principle

If logic is common, reuse it in the correct layer instead of copying it.

Use this placement order:

1. page object when the logic is module-specific
2. utility when the logic is cross-module UI behavior
3. constants when only static values are shared
4. base test when the logic is test bootstrap/lifecycle

## Put Logic In Page Objects When

The behavior is tied to one page or module.

Examples:

- request page status update flow
- tracking page chart range selection
- customer page organization search

## Put Logic In Utilities When

The behavior is reusable across multiple pages.

Examples:

- safe click fallback
- dropdown selection helper
- multiselect search/select helper
- wait for document ready
- wait for PrimeNG panels to close

Current main shared UI helper:

- [ElementUtils.java](/Users/ditsdev/novaassure-automation/src/main/java/com/dits/novaassure/utilities/ElementUtils.java:1)

## Put Values In Constants When

The shared item is a fixed value and not behavior.

Examples:

- wait durations
- global timeout defaults
- shared threshold values

Current constants location:

- [Constants.java](/Users/ditsdev/novaassure-automation/src/main/java/com/dits/novaassure/constants/Constants.java:1)

## Put Setup In BaseTest When

The logic is common test lifecycle setup/teardown.

Examples:

- driver startup
- property loading
- common page bootstrap objects
- teardown

Current base:

- [BaseTest.java](/Users/ditsdev/novaassure-automation/src/test/java/com/dits/novaassure/base/BaseTest.java:1)

## Do Not Put These In Utilities

Avoid moving everything into utilities. These should usually stay in page classes:

- page-specific locators
- page-specific composite flows
- business assertions tied to one page structure

## Extraction Rule Of Thumb

Extract shared logic when at least one of these is true:

- same code is already duplicated
- the same interaction pattern is about to appear in another page
- the logic is generic enough to make other page classes smaller and clearer

Do not extract too early if it makes the code harder to understand.

## Reuse Examples For This Repo

Good reuse:

- PrimeNG dropdown handling in `ElementUtils`
- driver/config setup in `DriverFactory` and `ConfigManager`
- failure reporting in `ExtentReportListener`

Needs continued improvement:

- replacing repeated raw sleeps with shared wait constants or helper methods
- avoiding repeated locator patterns where a reusable page helper would do

## Decision Matrix

Use this quick decision matrix:

- "Is this behavior only for one page?" -> page object
- "Will many pages need this interaction?" -> utility
- "Is this only a shared fixed value?" -> constants
- "Is this part of driver/test lifecycle?" -> base test or driver/config layer

## Anti-Patterns To Avoid

- copying the same locator logic into multiple tests
- putting assertions inside low-level utility methods
- hardcoding credentials or environment-specific secrets
- creating giant utility classes with unrelated business flows
- bypassing existing helpers and reimplementing the same interaction pattern
