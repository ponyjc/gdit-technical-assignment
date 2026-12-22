# FAFSA Edit Rule Processor

A Spring Boot service that applies validation rules ("edits") to FAFSA application data and reports
which rules passed, failed or were skipped.

- [DECISIONS.md](DECISIONS.md): design decisions, trade-offs and assumptions

## Requirements

- Java 21, with `JAVA_HOME` set. On Windows: `winget install EclipseAdoptium.Temurin.21.JDK`, then restart your
  terminal. For VS Code terminals, close and reopen VS Code.
- No Maven install is needed. The included wrapper downloads it on first use, so that run needs internet access.

Commands below are for Windows PowerShell. On Linux or macOS, use `./mvnw` in place of `.\mvnw.cmd`.

## Build and run

```powershell
.\mvnw.cmd spring-boot:run
```

The service listens on port 8080. To build a jar and run it on another port:

```powershell
.\mvnw.cmd package
java -jar target\fafsa-edit-processor-0.0.1-SNAPSHOT.jar --server.port=8089
```

## Test

| Command | What it does |
|---|---|
| `.\mvnw.cmd test` | Runs all tests |
| `.\mvnw.cmd verify` | Runs all tests, writes the coverage report and enforces the coverage requirements |

### Coverage requirements

- **Every class** must have at least **90% line coverage** and **90% branch coverage**.
- `.\mvnw.cmd verify` fails the build if any class is below either figure. `test` alone does not check this.
- No classes are excluded.

The JaCoCo report is written to `target/site/jacoco/index.html`.

## API

`POST /api/v1/applications/validate` with a JSON body.

With the service running, send the sample applications:

```powershell
curl.exe -X POST http://localhost:8080/api/v1/applications/validate -H "Content-Type: application/json" --data-binary "@src/test/resources/valid-application.json"
curl.exe -X POST http://localhost:8080/api/v1/applications/validate -H "Content-Type: application/json" --data-binary "@src/test/resources/invalid-application.json"
```

On Linux or macOS, use `curl` in place of `curl.exe`.

For more scenarios, import [the Postman collection](postman/fafsa-edit-processor.postman_collection.json). It covers
valid, warning, invalid and rejected requests, and each one checks its own result.

### Request

```json
{
  "studentInfo": {
    "firstName": "Jane",
    "lastName": "Smith",
    "ssn": "123456789",
    "dateOfBirth": "2003-05-15"
  },
  "dependencyStatus": "dependent",
  "maritalStatus": "single",
  "household": { "numberInHousehold": 4, "numberInCollege": 1 },
  "income": { "studentIncome": 5000, "parentIncome": 65000 },
  "stateOfResidence": "CA"
}
```

| Field | Type | Required |
|---|---|---|
| `studentInfo.firstName`, `lastName`, `ssn` | text | Yes |
| `studentInfo.dateOfBirth` | text, `YYYY-MM-DD` | Yes |
| `dependencyStatus` | `"dependent"` or `"independent"` | Yes |
| `maritalStatus` | `"single"` or `"married"` | Yes |
| `spouseInfo.firstName`, `lastName`, `ssn` | text | If married |
| `household.numberInHousehold`, `numberInCollege` | whole number | Yes |
| `income.studentIncome` | number | Yes |
| `income.parentIncome` | number | If dependent |
| `stateOfResidence` | two-letter code | Yes |

Types are strict: for example, `"5000"` is not accepted as a number. A blank value counts as missing.

### Response

Every rule appears in `results`. This is part of the response to the invalid sample:

```json
{
  "status": "INVALID",
  "results": [
    {
      "rule": "HOUSEHOLD",
      "outcome": "FAILED",
      "severity": "ERROR",
      "errors": [
        {
          "field": "household.numberInCollege",
          "message": "The number in college cannot exceed the number in the household."
        }
      ]
    },
    {
      "rule": "INDEPENDENT_PARENT_INCOME",
      "outcome": "SKIPPED",
      "errors": []
    }
  ]
}
```

| Value | Meaning |
|---|---|
| `status`: `VALID` | No rule failed |
| `status`: `VALID_WITH_WARNINGS` | Only warnings failed |
| `status`: `INVALID` | At least one error failed |
| `outcome`: `SKIPPED` | The rule does not apply, or has nothing to check |
| `severity` | `ERROR` or `WARNING`. Present only on failed rules |

A valid and an invalid application both return `200`. A request that cannot be read returns `400`,
for example bad JSON, a wrong type, or an unknown or repeated field:

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Could not read field 'income.parentsIncome'. Check its name, type and format, and that nothing is repeated."
}
```

## Rules

| Code | Severity | Fails when |
|---|---|---|
| `REQUIRED_FIELDS` | Error | A required field is missing |
| `SSN_FORMAT` | Error | A student or spouse SSN is not 9 digits |
| `STUDENT_AGE` | Error | The student is under 14 |
| `DEPENDENCY_STATUS` | Error | A dependent student has no parent income |
| `MARITAL_STATUS` | Error | A married student is missing spouse information |
| `INCOME` | Error | An income is negative |
| `HOUSEHOLD` | Error | More people are in college than in the household, or a count is impossible |
| `STATE_CODE` | Error | The code is not a US state, DC or inhabited territory |
| `INDEPENDENT_PARENT_INCOME` | Warning | Parent income is given for an independent student |

### Adding a rule

1. Write a test for it in `src/test/java/com/ponyjc/fafsa/validation/rules`.
2. Implement `ValidationRule` in `src/main/java/com/ponyjc/fafsa/validation/rules`. `validate` is only called when
   `appliesTo` returns true, so override `appliesTo` if the rule needs data that may be missing.
3. Add it to the list in `ValidationConfig`. List order is the order of the results.
4. Update the expected rule count in `RuleOrderTest`.

## Time spent

About 3 hours on 21–22 December, using GitHub Copilot.
