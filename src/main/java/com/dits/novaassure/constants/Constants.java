package com.dits.novaassure.constants;

public class Constants {

    // Performance thresholds (seconds)
    public static final int PAGE_LOAD_PASS = 3;
    public static final int PAGE_LOAD_WARNING = 6;

    // Default wait times (seconds) — used for WebDriverWait
    public static final int DEFAULT_WAIT = 15;
    public static final int SHORT_WAIT = 5;
    public static final int LONG_WAIT = 30;

    // ─── Static sleep durations (milliseconds) ──────────────────────────────
    // Use these instead of hard-coding Thread.sleep values.
    public static final class Waits {
        /** Very brief pause — UI micro-animation settle (300ms) */
        public static final long BRIEF = 300;
        /** Short pause — dropdown/panel animation (500ms) */
        public static final long SHORT = 500;
        /** Medium pause — page section load / accordion expand (1000ms) */
        public static final long MEDIUM = 1000;
        /** Standard pause — form submission settle (2000ms) */
        public static final long STANDARD = 2000;
        /** Long pause — heavy page load / navigation (3000ms) */
        public static final long LONG = 3000;
        /** Extra long pause — very heavy page like grouped assets (10000ms) */
        public static final long EXTRA_LONG = 10000;
        private Waits() { /* utility class */ }
    }
}
