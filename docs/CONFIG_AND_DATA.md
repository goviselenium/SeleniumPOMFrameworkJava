# Configuration and Data

## Environment switching

Environments are selected with the `env` system property:

```bash
mvn clean test                # dev (default) — base config.properties
mvn clean test -Denv=qa      # overlays config-qa.properties, if present
mvn clean test -Denv=prod    # overlays config-prod.properties, if present
```

Resolution order in `ConfigReader` (highest wins):

1. System properties — `-Dbrowser=firefox` or anything passed on the command line.
2. `config-<env>.properties` overlay on the test classpath (created per environment as needed; missing overlays are ignored).
3. Base `src/test/resources/config.properties`.

An overlay file only needs the keys that differ from base — everything else is inherited.

## Configuration keys

| Key | Used by | Notes |
| --- | --- | --- |
| `baseUrl` | page objects (`BasePage.open`) | Root URL of the application under test |
| `browser` | `DriverFactory` | `chrome` / `firefox` / `edge`; override with `-Dbrowser=` |
| `headless` | `DriverFactory` | CI runs with `-Dheadless=true` |
| `explicitWait` | `BasePage` | Seconds for all explicit waits |
| `validUsername`, `validPassword` | `LoginTest` | Credentials; inject via system properties in CI |

## Test data

The sample suite uses data that lives with the configuration (demo credentials). As the suite grows:

- Put static test data in `src/test/resources` (JSON or properties), loaded by helpers — never inline large literals in test classes.
- Keep data files per environment under the same `config-<env>` overlay convention when values differ per environment.

## Secrets strategy

- **Never commit credentials for real systems.** `config-local.properties` and `*.env` are gitignored.
- Inject secrets as system properties, which beat every file layer:

```bash
mvn clean test -DvalidUsername="$USERNAME" -DvalidPassword="$PASSWORD"
```

- In GitHub Actions, store them as repository secrets and pass them through `env:` into the `mvn` invocation.
- Demo-site credentials in `config.properties` are public sample data and acceptable to commit.
