# ADR 001: Page Object Model with layered main/test separation

Date: 2026-12-18

## Context

The suite must stay maintainable as screens and flows grow. Three approaches were considered for organising UI automation: free-form scripts inside test methods, a keyword-driven engine, and Page Object Model.

## Decision

Adopt POM: one class per screen holding its locators and intent-revealing methods (`LoginPage.loginAs`), with tests reduced to orchestration and assertions. Implement it as two layers — framework core in `src/main` (config, driver, reports, utils, base page), consumers in `src/test` (pages used by tests, listeners, tests) — with a one-way dependency rule and no TestNG imports in the core.

## Alternatives rejected

- **Scripts in tests:** fastest to start, but every locator change touches many tests; no reuse of waits or setup.
- **Keyword-driven framework:** adds an interpreter and indirection that Java's type system already provides; harder to debug and onboard.

## Consequences

- Locator changes are one-file edits per screen.
- The core can be reused with another runner because it does not import TestNG.
- Slightly more boilerplate per new screen (a page class plus a test class) — accepted for maintainability.
