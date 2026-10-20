package com.dits.novaassure.ucsd;

import java.util.Arrays;
import org.testng.*;

/** Prints test names, module paths and source locations; never credentials, tokens or API bodies. */
public class UcsdProgressListener implements ITestListener {
    private String label(ITestResult r) {
        String name = r.getTestClass().getRealClass().getSimpleName() + "." + r.getMethod().getMethodName();
        if(r.getMethod().getMethodName().endsWith("Module")) name += Arrays.toString(r.getParameters());
        return name;
    }
    public void onTestStart(ITestResult r) { System.out.println("[UCSD START] " + label(r)); }
    public void onTestSuccess(ITestResult r) { System.out.println("[UCSD PASS] " + label(r)); }
    public void onTestFailure(ITestResult r) {
        Throwable error=r.getThrowable();
        System.out.println("[UCSD FAIL] " + label(r)+(error==null?"":" "+error.getClass().getSimpleName()));
        if(error!=null) Arrays.stream(error.getStackTrace()).filter(frame->frame.getClassName().startsWith("com.dits.novaassure."))
            .limit(3).forEach(frame->System.out.println("[UCSD FAILURE LOCATION] "+frame));
    }
    public void onTestSkipped(ITestResult r) { System.out.println("[UCSD SKIP] " + label(r)); }
}
