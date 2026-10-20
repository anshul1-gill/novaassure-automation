package com.dits.novaassure.republic;

import java.util.Arrays;
import org.testng.*;

/** Prints test names, module paths and source locations; never credentials, tokens or API bodies. */
public class RepublicProgressListener implements ITestListener {
    private String label(ITestResult r) {
        String name = r.getTestClass().getRealClass().getSimpleName() + "." + r.getMethod().getMethodName();
        if(r.getMethod().getMethodName().endsWith("Module")) name += Arrays.toString(r.getParameters());
        return name;
    }
    public void onTestStart(ITestResult r) { System.out.println("[REPUBLIC START] " + label(r)); }
    public void onTestSuccess(ITestResult r) { System.out.println("[REPUBLIC PASS] " + label(r)); }
    public void onTestFailure(ITestResult r) {
        Throwable error=r.getThrowable();
        System.out.println("[REPUBLIC FAIL] " + label(r)+(error==null?"":" "+error.getClass().getSimpleName()));
        if(error!=null) Arrays.stream(error.getStackTrace()).filter(frame->frame.getClassName().startsWith("com.dits.novaassure."))
            .limit(3).forEach(frame->System.out.println("[REPUBLIC FAILURE LOCATION] "+frame));
    }
    public void onTestSkipped(ITestResult r) { System.out.println("[REPUBLIC SKIP] " + label(r)); }
}
