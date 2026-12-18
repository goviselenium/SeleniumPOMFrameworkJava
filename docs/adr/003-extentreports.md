# ADR 003: ExtentReports 5 for run reporting

Date: 2026-12-18

## Context

The suite needs an HTML report with pass/fail/skip outcomes and failure screenshots, viewable as a CI artifact. Candidates: TestNG's default HTML/emailable report, Allure, ExtentReports.

## Decision

Use ExtentReports 5 with the Spark reporter, exposed as a singleton (`ExtentManager`) and fed by a single TestNG listener (`TestListener`) registered in `testng.xml`. Failures embed a base64 screenshot; the report is flushed at suite finish.

## Alternatives rejected

- **TestNG default report:** zero setup, but no screenshots-in-context, weak filtering, dated UX.
- **Allure:** richer dashboards and history, but requires the Allure command-line tool in CI and more moving parts than a single-JVM artifact.

## Consequences

- Report is one self-contained HTML file under `test-output/`, archived by CI as-is.
- Two small classes (`ExtentManager`, `TestListener`) are framework-owned; swapping reporters later means rewriting only them.
- No run history/trends out of the box — acceptable until a dashboard requirement appears.
