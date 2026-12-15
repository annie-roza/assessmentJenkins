# Unit 4: Diagnostics & Test Coverage Justification

**Student Name:** Rumana Ratna  
**Stack:** Java  
**Repository:** https://github.com/a1qa-education/R.RATNA

## Part 1. Suite execution triage

### 1.1 Execution summary

The complete test suite was executed 15 times during Phase 2. A further full-suite execution was performed after the dropdown interaction fix.

| Metric | Result |
|---|---:|
| Phase 2 full-suite runs | 15 |
| Successful full-suite runs | 13 |
| Full-suite runs with failures | 2 |
| Individual test executions | 60 |
| Passed test executions | 57 |
| Failed test executions | 3 |
| Phase 2 execution pass rate | 95% |
| Post-fix full-suite runs | 1 |
| Post-fix test results | 4 passed, 0 failed |

### 1.2 Test diagnosis

| Test | Observed over N runs | Status in the Allure report | Root cause category | Evidence (run, step, screenshot) | Action taken or proposed |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC1 – Password Policy Compliance | 14/15 passed; 1 failed | Broken – TimeoutException | Test defect: missing synchronization before interacting with the dropdown option | Run 10: failure while selecting `.com`; expanded `Select email extension` step; failure screenshot and page source | Added an explicit WebDriverWait for the requested dropdown option to become clickable. Verified successfully in the post-fix run. |
| TC2 – Email Domain Extensions | 13/15 passed; 2 failed | Broken – TimeoutException | Test defect: same dropdown synchronization issue as TC1 | Run 6: timeout selecting `.org`. Run 10: timeout selecting `.org`. Expanded steps and failure attachments in Allure | Added the same explicit wait in the shared `selectDomain()` method. All ten extensions passed in the post-fix run. |
| TC3 – Dismiss Cookies Banner | 15/15 passed | Passed in all observed runs | No defect observed | Runs 01–15; `Cookies form should be displayed` and `Cookies form should be hidden` assertions passed | Keep the UI test. Improve assertions to verify the banner content and buttons if required by the specification. |
| TC4 – Timer Start and Increment | 15/15 passed | Passed in all observed runs | No defect observed | Runs 01–15; timer format and increment checks passed | Keep the UI test, but improve coverage to verify the exact initial value and one-second increments. |

### 1.3 Failure investigation

**TC1 and TC2**

The failures occurred during the shared `SignUpForm.selectDomain()` interaction.

The original implementation clicked the dropdown and immediately clicked the requested option:

```java
domainDropdown.click();
getDomainDropdownItem(domain).click();
```

The Allure failure results showed a timeout while waiting for a dropdown option to become displayed.

The captured page source showed that the dropdown was open and the requested options existed in the DOM. Therefore, the evidence did not establish that the application was missing the options or rejecting valid extensions.

The failure was classified as a test defect because the test did not explicitly synchronize with the dropdown option's clickable state.

**Fix implemented:**

Added an explicit Selenium `WebDriverWait` using `ExpectedConditions.elementToBeClickable()` before clicking the requested option.

The updated implementation waits up to 10 seconds for the option to become clickable. No fixed sleep was introduced.

After the fix:
- TC1 passed.
- TC2 passed all ten extension iterations.
- TC3 passed.
- TC4 passed.
- The full suite completed with 4 tests, 0 failures and 0 errors.

One successful post-fix execution confirms that the updated interaction works in that run. Additional repeated executions would provide stronger evidence that the flakiness has been eliminated.

### 1.4 Evidence location

The evidence is stored in the project's `evidence/` directory.

Relevant evidence includes:
- `allure-run-06/` – TC2 failure.
- `allure-run-10/` – TC1 and TC2 failures.
- `allure-run-11/` through `allure-run-15/` – consecutive successful full-suite runs.
- `allure-post-fix/` – three screenshots showing the post-fix Allure overview and detailed test results.

The Allure failure attachments include the screenshot and page source captured automatically by the failure listener.

## Part 2. Testing pyramid (TC2)

TC2 passes after the dropdown fix, but it takes a significant part of the suite's execution time because it performs ten complete registration-card UI iterations.

### 2.1 Why can this passing test still be an anti-pattern?

A passing UI test can still be an anti-pattern when it verifies too much application logic at the most expensive testing layer.

TC2 checks ten email domain extensions by repeatedly:
1. Entering credentials.
2. Opening the dropdown.
3. Selecting an extension.
4. Accepting the terms.
5. Clicking Next.
6. Verifying Card 2.
7. Reloading the application.

This repeats similar UI interactions ten times.

UI tests are generally slower and more sensitive to browser rendering, animations, network conditions and timing than unit or API tests.

The test matches the requirement to verify all ten extensions, but the complete validation of the extension rules does not need to happen through the UI.

### 2.2 How should the checks be distributed across the testing pyramid?

The goal is to retain 100% coverage of the ten supported extensions while reducing repetitive UI execution.

**Unit / component layer**

Move the email-extension validation rules to unit or component-level tests.

- Verify that all ten supported extensions are accepted.
- Verify that unsupported extensions are rejected.
- Verify the extension validation logic independently of browser interaction.

This layer is suitable for testing deterministic validation rules quickly.

**API layer**

If the application exposes an API responsible for registration or email validation:

- Verify that requests containing supported extensions are accepted.
- Verify that requests containing unsupported extensions are rejected.
- Verify the relevant validation response or error information.

If no suitable endpoint exists, do not invent an API test. Keep the validation at the component layer until an appropriate API is available.

**UI layer**

Keep two representative UI checks:

- Positive: one valid extension is selected, and the user can proceed to Card 2.
- Negative: one unsupported extension is entered or selected, and the user receives the expected validation feedback without proceeding.

This retains representative positive and negative user-flow coverage while moving exhaustive extension validation to faster layers.

## Part 3. Requirements coverage

The original MCP specifications were compared with the actual test implementation.

### TC1 – Registration: Card 1 Password Policy Compliance

| Specification step | What the test verifies | Coverage |
| :--- | :--- | :--- |
| 1. Enter the password and verify the field contains it; password must have at least 10 characters, one uppercase letter and one numeral. | Enters the password through `typePassword()`. No explicit assertion checks the field value or each password rule. | Partial |
| 2. Enter email name and domain, select extension, and verify the values and selected extension. | Enters the email and domain and selects the extension. No explicit assertions verify the field values or selected extension. | Partial |
| 3. Uncheck Terms & Conditions and verify the checkbox is unchecked with no error. | Clicks the checkbox through `acceptTermsConditions()`. No explicit assertion verifies its state or the absence of an error. | Partial |
| 4. Click Next and verify Card 2 and page indicator `2 / 4`. | Verifies that the Interests form is displayed and the page indicator is `2 / 4`. | Covered |

**Unverified requirements:**
- Password field contains the expected value.
- Individual password policy conditions are explicitly validated.
- Email name and domain fields contain the expected values.
- Selected extension is displayed correctly.
- Terms & Conditions checkbox is unchecked.
- No Terms & Conditions error is displayed.

**Recommended action:**

Add explicit assertions for the entered values, selected extension and checkbox state. Verify the password rules independently where possible, preferably at the unit/component layer, while retaining the UI registration-flow test.

**Test-data note:**

The original specification provides `ZXCVB12345`, but the test data was changed to `ZXCVB1a345` during investigation because the application also required at least one letter from the email username. This additional rule is not stated in the supplied specification. The requirement and test data should be clarified with the specification owner.

### TC2 – Registration: Card 1 Email Domain Extensions

| Specification step | What the test verifies | Coverage |
| :--- | :--- | :--- |
| 1. Enter password, email name and email domain; verify the fields are populated. | Enters all three values but does not explicitly assert their contents. | Partial |
| 2. Select the current extension and verify it is displayed. | Selects each extension but does not explicitly assert the selected extension's displayed value. | Partial |
| 3. Accept Terms & Conditions and verify the checkbox is unchecked with no error. | Clicks the checkbox but does not explicitly verify its state or the absence of an error. | Partial |
| 4. Click Next and verify Card 2 and page indicator `2 / 4`. | Verifies the Interests form and page indicator. | Covered |
| 5. Reload the page and repeat steps 1–4 for every remaining extension. | Iterates over `Domains.values()`, completes the flow and refreshes the page after each iteration. | Covered, subject to enum/test-data alignment |

**Unverified requirements:**
- Credential fields are populated with the expected values.
- The selected extension is displayed correctly.
- Terms & Conditions is unchecked.
- No Terms & Conditions error is displayed.

**Recommended action:**

Add explicit field-value, selected-extension and checkbox-state assertions. Confirm that the `Domains` enum contains exactly the ten extensions specified by the MCP test data.

For the longer-term suite design, move exhaustive extension validation to unit/component or API tests, retaining representative positive and negative UI coverage as described in Part 2.

### TC3 – Cookies Consent: Dismiss Cookies Banner

| Specification step | What the test verifies | Coverage |
| :--- | :--- | :--- |
| 1. Wait for the banner and verify its text and both buttons. | Waits for the Cookie form to be displayed. Does not explicitly verify the banner text or the two button labels. | Partial |
| 2. Click `Not really, no` and verify the banner is closed. | Clicks the accept/dismiss button and waits for the Cookie form to become hidden. | Covered |

**Unverified requirements:**
- Exact banner message is displayed.
- `Not really, no` button is displayed.
- `Yes` button is displayed.

**Recommended action:**

Keep the UI test because it verifies a user-facing consent interaction. Add assertions for the banner message and both button labels before clicking the dismiss button.

### TC4 – Game Session: Timer Start and Increment

| Specification step | What the test verifies | Coverage |
| :--- | :--- | :--- |
| 1. Open the game page and verify that the timer starts at `00:00:00` in `HH:MM:SS` format. | BaseTest opens the game page. The test verifies the timer is displayed and matches the format, but does not verify the exact initial value. | Partial |
| 2. Observe the timer for several seconds and verify it increases by one second every second. | Captures the current value and waits until the value changes. It does not verify that the difference is exactly one second or that increments occur every second. | Partial |

**Unverified requirements:**
- The initial timer value is exactly `00:00:00`.
- The timer increases by exactly one second.
- The timer increments consistently every second over several observations.

**Recommended action:**

Retain the UI test because it verifies a visible, time-dependent game-session behavior. Improve it by checking the initial value when the page first loads and observing multiple consecutive increments. Use condition-based waits rather than fixed sleeps.

### Overall coverage conclusion

The four tests cover the main user journeys, but several specification details are only exercised indirectly through UI actions.

The most important improvements are:
- Add explicit assertions for form values, selected extensions and Terms & Conditions state in TC1 and TC2.
- Verify the exact cookie banner content and available buttons in TC3.
- Verify the exact initial timer value and consistent one-second increments in TC4.
- Move exhaustive email-extension validation to lower testing-pyramid layers while retaining representative UI coverage.
- Clarify the additional password rule that is present in the application but absent from the supplied TC1 specification.

The dropdown synchronization fix improves the stability of the shared registration interaction. The post-fix full-suite run passed all four tests. Further repeated runs are recommended before concluding that the instability has been fully eliminated.