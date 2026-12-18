# ADR 002: ThreadLocal WebDriver in a static factory

Date: 2026-12-18

## Context

TestNG can run tests in parallel. The driver must be reachable from page objects (which have no test context) without leaking one browser into another thread. Options: pass `WebDriver` as a parameter through every call, create drivers per test ad hoc, or centralise lifecycle in a static factory.

## Decision

`DriverFactory` stores the driver in a `ThreadLocal<WebDriver>`. `BaseTest.setUp()` calls `initDriver()`; page objects obtain the driver through `BasePage` reading `DriverFactory.getDriver()`. Implicit waits are forced to zero and all waiting is explicit.

## Alternatives rejected

- **Driver as parameter:** explicit, but pollutes every page and helper signature and must still be stored somewhere for listeners.
- **Ad-hoc creation in tests:** spreads lifecycle code, invites forgotten `quit()` calls, and makes parallel safety each test author's problem.

## Consequences

- Parallel suites need no code changes — each thread owns its session.
- The factory is a static entry point, so tests couple to `DriverFactory`; mitigated by funneling access through `BaseTest`/`BasePage`.
- A leaked driver (test that never calls `tearDown`) is not garbage-collected; `alwaysRun = true` on `@AfterMethod` prevents this in practice.
