package Utilities;

import org.testng.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

public class ScriptExecutionListener implements ITestListener, IClassListener, IRetryAnalyzer {
	CommonUtilities utility = new CommonUtilities();
	DriverSetup driverSetup = new DriverSetup();
	AllureLogger logger = new AllureLogger();

	// Retry Logic
	private int retryCount = 0;
	private static final int maxRetryCount = 2;

	@Override
	public boolean retry(ITestResult result) {
		if (retryCount < maxRetryCount) {
			retryCount++;
			logger.logStep("Retrying test: " + result.getName() + " | Attempt: " + (retryCount + 1));
			return true;
		}
		return false;
	}

	@Override
	public void onStart(ITestContext context) {
		logger.logStep("---started---");
		utility.readEnvironmentData(context);
		utility.setAllureEnvironment(context);
		utility.deleteAllureReportsAndAttachments();
		utility.setupDefaultTimeout(context);
		utility.validateSuite(context);
		utility.initPlatform(context);
		driverSetup.initDriver();
	}

	@Override
	public void onBeforeClass(ITestClass testClass) {
		utility.loadTestClassData(testClass);
	}

	@Override
	public void onTestStart(ITestResult result) {
		utility.loadTestCaseData(result);
	}

	@Override
	public void onTestSuccess(ITestResult result) {
		utility.setTestCaseNameInAllure(result);
	}

	@Override
	public void onTestFailure(ITestResult result) {
		utility.captureScreenshot(result.getName());
		utility.captureAllureScreenshot();
		utility.setTestCaseNameInAllure(result);
		result.getTestContext().getSuite().setAttribute("stopExecution", true);
		logger.logStep("-------------Error------------- " + result.getThrowable());
	}

	@Override
	public void onTestSkipped(ITestResult result) {
		utility.setTestCaseNameInAllure(result);
	}

	@Override
	public void onFinish(ITestContext context) {
		utility.generateAllureReport(context);
		driverSetup.quitDriver();
	}
}