# booking-system-ui-tests

Standalone TestNG + Selenium WebDriver UI suite for the `booking-system`
React frontend (the weekly calendar at `/`). This is the browser-driven
counterpart to [booking-system-api-tests](../booking-system-api-tests),
which covers `booking-api`'s REST contract directly.

## Test breakdown (12 total)

| Class | Count | Covers |
|---|---|---|
| `CalendarLoadTests` | 2 | Initial render (happy path), week navigation |
| `BookingFlowTests` | 4 | Click slot → modal, submit → PENDING banner, grid count update, dismiss banner |
| `BookingModalValidationTests` | 5 | Disabled submit on empty/whitespace name, Cancel discards, name/message maxlength enforcement |
| `FullSlotTests` | 1 | A slot booked to capacity renders disabled and is unclickable |

## Failure diagnostics

`ScreenshotOnFailureListener` (registered suite-wide in `testng.xml`) captures
a screenshot into `target/screenshots/` whenever a test fails, named
`<fully.qualified.TestClass>.<methodName>_<timestamp>.png` so it's easy to
match against the Surefire report and console output. Passing tests capture
nothing.

## Prerequisites

- Java 17+, Maven 3.9+
- Google Chrome installed (Selenium Manager auto-downloads a matching
  chromedriver — no manual driver setup needed)
- A reachable frontend (`booking-system/frontend`) **and** its `booking-api`
  backend (used only by `FullSlotTests` to seed data via REST, bypassing the
  UI for speed)

## Running locally

Start the full stack per the
[booking-system README](../booking-system/README.md) (frontend on
`http://localhost:5173`, booking-api on `http://localhost:8080`), then:

```bash
mvn test
```

## Running against a deployed instance (e.g. AWS EC2)

```bash
mvn test -DfrontendUrl=http://<ec2-host>:5173 -DapiUrl=http://<ec2-host>:8080
```

or via environment variables (`BOOKING_FRONTEND_URL`, `BOOKING_API_URL`).
Resolution order for each: system property > env var > `config.properties` >
hardcoded default.

To watch the browser instead of running headless:

```bash
mvn test -Dheadless=false
```

## Notes / known limitations

- **Shared, persistent state.** `BookingFlowTests` and
  `BookingModalValidationTests` always act on whichever slot the grid
  reports as "first available" for the *current* week. Re-running the suite
  many times against a persistent backend will gradually book up early
  slots (capacity 6 each) until the grid's "first available" shifts later in
  the week — this is expected, not a bug, and doesn't affect pass/fail.
- **`FullSlotTests` assumes default business hours** (09:00-17:00,
  60-minute slots, per booking-api's `application.yml`) to compute a
  predictable slot to fill (the current week's Sunday 4-5pm) — chosen
  because it's the last slot in render order, minimizing collision with the
  "first available" slot the other test classes pick. If a deployment
  overrides business-hours config, update
  `ApiSeeder.lastSlotOfThisWeekSunday()` to match.
- **No `data-testid` hooks exist in the frontend markup** — locators are
  built from CSS classes, element structure, and label text
  (`.slot.available`, `.status-banner`, label-relative XPath for the name
  input, etc.). If the markup is restyled, update the `By` locators in
  `pages/CalendarPage.java` and `pages/BookingModalComponent.java` first.
- These tests don't wait for `booking-processor`'s async approve/reject
  decision (it polls every 3s and can take longer); assertions stop at the
  `PENDING` banner, matching the scope of the API suite.
