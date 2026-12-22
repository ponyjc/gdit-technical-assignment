# Design Decisions

## Open questions from the assignment

### Rule representation

Each rule is a Java class that implements `ValidationRule`, modelled on
[Laravel's rule objects](https://laravel.com/docs/12.x/validation#custom-validation-rules).
Rules receive the whole application, because most edits depend on several fields.

- **Why:** type-checked, easy to unit test and to step through, and reviewed like any other change.
- **Trade-off:** a rule change needs a deploy.
- **Rejected:** YAML with expressions, database rules and Drools add machinery that 7 rules do not justify.

### Why not Spring's built-in validation?

- Jakarta Bean Validation does not define an evaluation order by default and reports only violations.
  We must also report passed and skipped rules.
- Spring's `Validator` has no rule ID, severity or per-rule outcome.
- Adding `@NotNull` and similar to the request would reject it before the edits run, giving two error formats.

### Rule priority and order

Rules are registered as one explicit, ordered list. **Order affects only how results are listed, not the outcome.**
No rule changes the application, reads another rule's result or stops later rules.
A test reverses the list and expects the same results, so a hidden dependency would be caught.

### Error handling: stop or collect?

All rules run and all errors are collected, so the applicant can fix everything in one pass.

- A rule is `PASSED`, `FAILED` or `SKIPPED` (its inputs or conditions are not present).
- An added `RequiredFieldsRule` reports missing data. Without it, the 7 required rules would accept a missing name or date of birth.
- Input that cannot be read (bad JSON, bad date, unknown enum or field) returns `400`. It is not an edit failure.
- An unexpected exception inside a rule fails the request. It is never turned into a passing result.

### Rule conflicts

Rules are independent and read-only, so one cannot override another. If two rules contradict each other,
both report, and any `ERROR` makes the application `INVALID`. Resolving a contradiction is a policy change to the rules.

### Performance

Rules are stateless, do no I/O and are created once. Cost per application grows linearly with the number of rules,
and the service scales by adding instances. Rules run sequentially, because parallelism would cost more than the checks.

### Extensibility

A new rule is one class, its tests and one line in the list. The engine and controller do not change.

### Severity levels

| Severity | Meaning | Effect on status |
|---|---|---|
| `ERROR` | The application cannot be processed until corrected | `INVALID` |
| `WARNING` | Accepted, but the applicant should check something | `VALID_WITH_WARNINGS` |

The 7 required rules are `ERROR`. One added `WARNING` rule reports parent income supplied by an independent student.
With no failures the status is `VALID`.
The response includes `severity` only on failed rules, so that a passed or skipped rule does not look like an error.

## Other decisions

| Decision | Choice | Reason |
|---|---|---|
| Stack | Java 21, Spring Boot 4.2.1, Maven wrapper | Matches the team's Java/Spring stack; no local Maven needed |
| Rule signature | `validate` returns a list of field errors; empty means passed | One source of truth, can report several fields, easy to test. Replaces a Laravel-style `$fail` callback |
| API | `POST /api/v1/applications/validate` returns `200` for valid and invalid | A failed edit is a result, not a request error |
| Unknown or repeated JSON fields | Rejected with `400` | A misspelled field, or one of two conflicting values, must not be silently ignored |
| Coercion | Text, numbers and booleans are not converted into each other. Fractional counts, numeric enum values and dates other than `YYYY-MM-DD` text are rejected | Silent conversion would hide bad data. The assignment does not require it either way; this accepts the types its samples use |
| Error bodies | `400` problem response naming the field, never the submitted value | Parser messages quote values, which could include an SSN |
| Persistence | None | Not required by the assignment |
| Test coverage | `.\mvnw.cmd verify` fails if any class is below 90% line or branch coverage (JaCoCo, no exclusions) | Meets the team standard, however it is measured, and stops it slipping |

## Assumptions

- SSNs are exactly 9 digits, with no hyphens. SSA area and group numbers are not checked.
- Age is measured on the date of validation, in UTC. There is no upper age limit, because only the minimum is required.
- Spouse data is `spouseInfo: { firstName, lastName, ssn }`. It is ignored for single applicants.
- Blank strings count as missing.
- State codes are case-insensitive: the 50 states, DC, PR, GU, VI, AS and MP. FM, MH and PW are not accepted.
- Zero is a valid income. Any negative income supplied is an error.
- A household has at least 1 person, and the number in college cannot be negative.
- Dependency status is taken as given. Real FAFSA treats married students as independent, but that is not one of the required edits.

## Privacy

SSNs are never logged or echoed in responses, and model records mask them in `toString()`.
Logs contain only the overall status and failed rule codes.

## With more time

Rules versioned by award year, a batch endpoint, metrics per rule, externalized thresholds and authentication.
