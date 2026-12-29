# Test evidence

The verified directory holds the measured summary and selected redacted evidence. Each new run writes a separate summary.json, newman.html, newman.json and allure directory here. Use the matching source revision when comparing measurements.

Each Maven module keeps its own target/surefire-reports. The two external modules also keep target/evidence.log and target/allure-results. Authentication bodies and all request headers are excluded. Assertion failures appear by case in Surefire and Allure. JaCoCo HTML and XML are under banking-backend/target/site/jacoco. Rerun tests with clean to avoid combining previous Allure results. The summary adds Surefire suite times, excluding Maven startup and Newman.
