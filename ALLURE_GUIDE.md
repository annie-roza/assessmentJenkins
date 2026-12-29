# How Allure works in this project (beginner guide)

## 1. The one idea to remember

Running tests does **not** create or refresh an HTML report. There are two separate steps.

```
STEP 1: run tests                       STEP 2: build the report
mvn clean test          ---writes--->   target/allure-results/   ---read by--->   mvn allure:serve
                                        raw JSON, PNG, HTML files                  web page in your browser
```

* **allure-results** = raw data, one `...-result.json` per test, plus attachments.
* **the report** = a web page made from that data at one moment. It never updates by itself.

## 2. Why you saw 14 December

| Folder | Written by | Content when checked |
|---|---|---|
| `allure-results/` (project root) | a run that did not get the Maven setting (most likely an IDE run; it has no steps) | 14 Dec |
| `target/allure-results/` | `mvn test` (set in `pom.xml`) | 29 Dec, 15:29 |
| `allure-report/` | an Allure generate command | 14 Dec data, written 29 Dec 15:19 |

The report you opened held only the old data, and it was written before your 15:29 run.

Fix: `src/test/resources/allure.properties` now sends every run to `target/allure-results`.

## 3. Do this once

Close the old report tab and delete these two folders from the project root: `allure-results` and `allure-report`.
Then in IntelliJ: Maven tool window > **Reload All Maven Projects**.

## 4. Everyday use

In IntelliJ press **Ctrl twice** (Run Anything), or use a terminal in the folder that holds `pom.xml`:

```
mvn clean test allure:serve "-Dmaven.test.failure.ignore=true"
```

| Part | Meaning |
|---|---|
| `clean` | delete `target/`, so old results cannot mix in |
| `test` | run the tests and write new results |
| `allure:serve` | build the report and open it in your browser (stop it with the red Stop button or Ctrl+C) |
| `-Dmaven.test.failure.ignore=true` | still build the report when a test fails |

The first run downloads the report tool (Node.js and Allure) into `.allure/`, so it needs internet and takes longer.

To keep a copy instead: `mvn allure:report`, output in `target/site/allure-maven-plugin/`.
If you use your own Allure command line: `allure generate target/allure-results -o allure-report --clean`.

## 5. Where each thing in the report comes from

| In the report | Comes from |
|---|---|
| Test name, pass or fail | `allure-testng` (in `pom.xml`) listens to TestNG |
| Epic, Feature, Story, Severity, Description | annotations on the test classes and methods |
| Steps such as "Click Next Button" | `@Step` on page methods, recorded by the AspectJ agent (`-javaagent` in `pom.xml`) |
| Screenshot and page source | `AllureTestListener` |

**Steps and the green Run button:** IntelliJ does not always pass the Maven `-javaagent`, so steps may be missing.
Use the Maven command, or add this to Run > Edit Configurations > VM options (use your own user name):

```
-javaagent:"C:\Users\YOUR_NAME\.m2\repository\org\aspectj\aspectjweaver\1.9.27\aspectjweaver-1.9.27.jar"
```

## 6. How the screenshot is taken

```
1. BaseTest.setup()        opens Chrome and the site
2. your @Test method       an assertion fails, or Selenium throws
3. TestNG tells Allure     status = FAILED (assertion) or BROKEN (other error)
4. Allure calls            AllureTestListener.beforeTestStop(result)
5. listener                takes the screenshot and page HTML while the browser is still open
6. BaseTest.teardown()     closes Chrome
```

**How does Allure know about the listener?** The file
`src/test/resources/META-INF/services/io.qameta.allure.listener.TestLifecycleListener`
contains one line, `listeners.AllureTestListener`. Java's "ServiceLoader" reads it at start-up.
You never call the class yourself. If you rename or move it, update that line.

**The code, line by line:**

| Code | What it does |
|---|---|
| `if (status != FAILED && status != BROKEN) return;` | passed tests get no screenshot |
| `isBrowserStarted()` | avoids opening a new browser just to photograph it |
| `getScreenshot()` | asks ChromeDriver for the visible page as PNG bytes |
| `getPageSource()` | gets the page's HTML at that moment |
| `Allure.addAttachment(name, type, stream, ".png")` | saves a file next to the result and links it to the test |
| `try / catch` | a capture problem is recorded and does not hide the real test failure |

**To see it:** open the report, click a failed test, and look for the attachments at the end of the test details.

**To try it:** temporarily change `"1 / 4"` to `"9 / 4"` in `CardOneCredentialsTests`, run, open the report, then change it back.

## 7. Your 29 December failures

Both `CardOneCredentialsTests` tests failed with "Sign Up card should be displayed": the password field was not found
within 10 seconds. The listener then got `NoSuchWindowException: target window already closed`, so no screenshot exists.
The files do not show why the window was gone. Run again without touching the Chrome window. If it fails again,
the report now states what could or could not be captured, and `target/log/log.log` has the sequence of actions.
