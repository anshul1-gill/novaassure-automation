package com.dits.novaassure.xray;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Metadata annotation to link automated TestNG tests directly to Jira Xray.
 * Used for clean test tracking, Test Repository folder organization,
 * and automated Test Execution reporting.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface XrayTest {

    /**
     * The Jira Xray Test issue key (e.g. "NOV-1024").
     * If blank, Xray can automatically create or match by test method name / summary.
     */
    String key() default "";

    /**
     * Clean, human-readable summary of the test scenario.
     */
    String summary() default "";

    /**
     * Target folder in Xray Test Repository (e.g. "Regression/Republic Platform", "Smoke", "UAT").
     */
    String folder() default "";

    /**
     * Jira User Story / Requirement issue keys linked to this test (e.g. {"NOV-501", "NOV-502"}).
     */
    String[] requirements() default {};

    /**
     * Suite classification (e.g. "Regression", "Smoke", "UAT").
     */
    String suite() default "Regression";
}
