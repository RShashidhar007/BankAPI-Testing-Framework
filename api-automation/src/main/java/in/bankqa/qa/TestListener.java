package in.bankqa.qa;

import org.testng.*;

public class TestListener implements ITestListener {
    @Override
    public void onTestStart(ITestResult result) {
        event(result, "START");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        event(result, "PASS");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        event(result, "SKIP");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        event(result, "FAIL");
    }

    private void event(ITestResult result, String status) {
        Evidence.log(
                status
                        + " "
                        + result.getMethod().getQualifiedName()
                        + " "
                        + (result.getThrowable() == null
                                ? ""
                                : result.getThrowable().getClass().getSimpleName()));
    }
}
