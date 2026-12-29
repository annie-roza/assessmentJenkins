# Unit 4 – Phase 2: Test Execution and Analysis Report

## 1. Overview

The purpose of Phase 2 was to execute the automated test suite repeatedly, monitor test stability, investigate failures, classify test cases, and collect execution evidence using Allure reports.

**Project:** User Inyerface – Java Test Automation Framework  
**Framework:** Aquality Selenium  
**Test framework:** TestNG  
**Build tool:** Maven  
**Reporting:** Allure  
**Total full-suite executions:** 15  
**Total test cases:** 4

## 2. Test Suite

The following test cases were included in the execution suite:

| ID | Test class | Test method | Description |
|---|---|---|---|
| TC1 | CardOneCredentialsTests | checkPasswordPolicyCompliance | Verifies password policy compliance and successful navigation to the next card. |
| TC2 | CardOneCredentialsTests | checkEmailDomainExtensions | Verifies registration using different email domain extensions. |
| TC3 | CookiesPolicyTests | dismissCookiesBanner | Verifies that the cookie banner can be dismissed. |
| TC4 | SessionTimerTests | checkTimerInitialValue | Verifies the initial timer display and timer progression. |

## 3. Test Execution Summary

The full TestNG suite was executed 15 times.

| Run | TC1 | TC2 | TC3 | TC4 | Overall result |
|---|---|---|---|---|---|
| 01 | Pass | Pass | Pass | Pass | Passed |
| 02 | Pass | Pass | Pass | Pass | Passed |
| 03 | Pass | Pass | Pass | Pass | Passed |
| 04 | Pass | Pass | Pass | Pass | Passed |
| 05 | Pass | Pass | Pass | Pass | Passed |
| 06 | Pass | Fail | Pass | Pass | Failed |
| 07 | Pass | Pass | Pass | Pass | Passed |
| 08 | Pass | Pass | Pass | Pass | Passed |
| 09 | Pass | Pass | Pass | Pass | Passed |
| 10 | Fail | Fail | Pass | Pass | Failed |
| 11 | Pass | Pass | Pass | Pass | Passed |
| 12 | Pass | Pass | Pass | Pass | Passed |
| 13 | Pass | Pass | Pass | Pass | Passed |
| 14 | Pass | Pass | Pass | Pass | Passed |
| 15 | Pass | Pass | Pass | Pass | Passed |

**Overall statistics**

- Full-suite executions: 15
- Successful full-suite runs: 13
- Full-suite runs with failures: 2
- Total test executions: 60
- Successful test executions: 57
- Failed test executions: 3

**Overall test execution success rate:** 95%

## 4. Failure Investigation

### Run 6 – TC2 failure

**Test:** checkEmailDomainExtensions

**Failure:** TimeoutException while waiting for the `.org` dropdown option to become displayed.

**Locator involved:**

`//div[contains(@class,'dropdown__list-item') and normalize-space(text())='.org']`

**Investigation:**

- The test failed while selecting an email domain extension.
- The requested dropdown option was present in the application DOM.
- The failure occurred because Aquality could not detect the option in the displayed state within the configured 10-second wait.
- An isolated retry of TC2 passed.

**Initial assessment:** Intermittent test interaction or element visibility issue.

### Run 10 – TC1 and TC2 failures

**Tests:**
- checkPasswordPolicyCompliance
- checkEmailDomainExtensions

**Failure:** TimeoutException while waiting for the requested email extension option (`.com` or `.org`) to become displayed.

**Investigation:**

The Allure failure attachments were inspected, including screenshots and HTML page sources.

The page sources confirmed:

- The email extension dropdown had the `dropdown open` class.
- The dropdown options were present in the DOM.
- Both `.org` and `.com` were available.
- The failures occurred in the shared `fillCredentials()` method.

Both failures therefore pointed to the shared dropdown interaction rather than missing test data.

## 5. Corrective Action

The dropdown opener locator was reviewed in `SignUpForm.java`.

**Previous locator:**

```java
By.xpath("//div[contains(@class,'login-form')]//div[contains(@class,'opener')]")
```

This locator was broad and could potentially match an unintended opener element.

**Updated locator:**

```java
By.cssSelector(".login-form .dropdown__opener")
```

The updated locator targets the email-extension dropdown opener more specifically.

The existing dropdown option locator and selection method were retained.

**Verification:**

After the locator change, five consecutive full-suite executions (Runs 11–15) completed successfully.

No dropdown timeout was observed during these executions.

**Conclusion:** The locator change is a plausible corrective action supported by subsequent successful runs. However, the exact cause of the earlier intermittent failures cannot be conclusively established from the available evidence.

## 6. Test Case Classification

| Test case | Classification | Justification |
|---|---|---|
| TC1 – Password policy | Flaky | Failed once in Run 10 due to dropdown option visibility timeout; passed in subsequent runs. |
| TC2 – Email domain extensions | Flaky | Failed in Runs 6 and 10 due to dropdown option visibility timeout; passed in subsequent runs. |
| TC3 – Cookie banner | Always pass (observed) | No failures recorded across 15 executions. |
| TC4 – Session timer | Always pass (observed) | No failures recorded across 15 executions. |

Note: "Always pass" describes the observed execution history, not a guarantee that a test can never fail.

## 7. Root Cause Classification

| Test case | Failure type | Most likely category | Assessment |
|---|---|---|---|
| TC1 | Exception – TimeoutException | Test defect / interaction timing | Shared dropdown locator or interaction issue is suspected. |
| TC2 | Exception – TimeoutException | Test defect / interaction timing | Shared dropdown locator or interaction issue is suspected. |
| TC3 | No failure | Not applicable | No failure observed. |
| TC4 | No failure | Not applicable | No failure observed. |

No confirmed application product defect was identified from the available evidence.

The failures are more consistent with intermittent test interaction or visibility detection problems than with a demonstrated functional defect.

## 8. Allure Failure Listener

An Allure lifecycle listener was implemented to automatically attach diagnostic information when a test fails or becomes broken.

The listener uses `TestLifecycleListener` and captures:

- Failure screenshot (`image/png`)
- Failure page source (`text/html`)

The listener checks for both `FAILED` and `BROKEN` statuses.

The listener was verified using a temporary intentional-failure test. The verification test was subsequently removed.

The Run 10 Allure results confirmed that both failed tests contained screenshot and page-source attachments.

Passing tests do not receive failure attachments.

## 9. Evidence Collection

Allure reports and execution evidence are preserved in the project's `evidence` directory.

Example structure:

```text
evidence/
├── allure-run-01/
├── allure-run-02/
├── allure-run-03/
├── allure-run-04/
├── allure-run-05/
├── allure-run-06/
├── allure-run-07/
├── allure-run-08/
├── allure-run-09/
├── allure-run-10/
├── allure-run-11/
├── allure-run-12/
├── allure-run-13/
├── allure-run-14/
└── allure-run-15/
```

The reports preserve execution history, test statuses, and failure diagnostics.

Runs 6 and 10 are particularly important because they contain the original failure evidence.

## 10. Final Conclusion

The automated test suite was executed 15 times, covering 60 individual test executions.

Two full-suite runs contained failures involving the email-extension dropdown interaction. The failures were investigated using Allure screenshots and page-source attachments.

A more specific dropdown opener locator was introduced in `SignUpForm.java`.

Following this change, five consecutive full-suite executions completed successfully.

The final observed result demonstrates improved stability of the test suite. The two intermittent tests are still classified as flaky based on their complete execution history, while the cookie banner and session timer tests passed in all recorded executions.

All execution reports and failure evidence were retained for review.