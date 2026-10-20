package com.dits.novaassure.xray;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG listener for Xray Test Management integration.
 * - Extracts @XrayTest metadata per test execution.
 * - Optionally triggers automated Xray upload on suite completion when -Dxray.upload=true.
 */
public class XrayExecutionListener implements ITestListener, ISuiteListener {

    private static final Path DEFAULT_TESTNG_RESULTS = Paths.get(
            System.getProperty("user.dir"),
            "target",
            "surefire-reports",
            "testng-results.xml");

    @Override
    public void onTestStart(ITestResult result) {
        XrayTest xrayMeta = getXrayAnnotation(result);
        if (xrayMeta != null && !xrayMeta.key().isBlank()) {
            System.out.println("[Xray] Running Test: " + xrayMeta.key() + " (" + xrayMeta.summary() + ") in " + xrayMeta.folder());
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        logTestStatus(result, "PASSED");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        logTestStatus(result, "FAILED");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        logTestStatus(result, "SKIPPED");
    }

    @Override
    public void onFinish(ISuite suite) {
        String uploadEnabled = System.getProperty("xray.upload", System.getenv("XRAY_UPLOAD_ON_FINISH"));
        if ("true".equalsIgnoreCase(uploadEnabled)) {
            System.out.println("[Xray] Suite finished. Initiating automated upload to Xray Cloud...");
            XrayCloudClient client = new XrayCloudClient();
            if (client.isConfigured()) {
                String testPlanKey = System.getProperty("xray.testPlanKey", System.getenv("TEST_PLAN_KEY"));
                String fixVersion = System.getProperty("xray.fixVersion", System.getenv("FIX_VERSION"));
                String revision = System.getProperty("xray.revision", System.getenv("GIT_COMMIT"));

                client.importTestNgResults(DEFAULT_TESTNG_RESULTS, testPlanKey, fixVersion, revision);
            } else {
                System.out.println("[Xray] Upload skipped: Xray Cloud client is not configured.");
            }
        }
    }

    private void logTestStatus(ITestResult result, String status) {
        XrayTest xrayMeta = getXrayAnnotation(result);
        if (xrayMeta != null && !xrayMeta.key().isBlank()) {
            System.out.println("[Xray] Test " + xrayMeta.key() + " finished with status: " + status);
        }
    }

    private XrayTest getXrayAnnotation(ITestResult result) {
        if (result == null || result.getMethod() == null) {
            return null;
        }
        Method method = result.getMethod().getConstructorOrMethod().getMethod();
        if (method != null && method.isAnnotationPresent(XrayTest.class)) {
            return method.getAnnotation(XrayTest.class);
        }
        Class<?> clazz = result.getTestClass().getRealClass();
        if (clazz != null && clazz.isAnnotationPresent(XrayTest.class)) {
            return clazz.getAnnotation(XrayTest.class);
        }
        return null;
    }
}
