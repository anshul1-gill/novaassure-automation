package com.dits.novaassure.utilities;

import java.util.Random;

/**
 * Generates realistic, genuine-looking random test data for automation tests.
 * Each run produces unique but human-readable values — no junk/gibberish strings.
 */
public class RandomDataGenerator {

    private static final Random RANDOM = new Random();

    // ===== Realistic Word Banks =====

    private static final String[] COMPANY_PREFIXES = {
        "Horizon", "Summit", "Pinnacle", "Vertex", "Nexus", "Crestline", "Meridian",
        "Atlas", "Sterling", "Vanguard", "Apex", "Keystone", "Beacon", "Crimson",
        "Pacific", "Heritage", "Ironclad", "Westfield", "Northgate", "Lakewood",
        "Silverstone", "Evergreen", "Bridgeport", "Oakridge", "Crossroads"
    };

    private static final String[] COMPANY_SUFFIXES = {
        "Solutions", "Enterprises", "Industries", "Technologies", "Services",
        "Group", "Partners", "Corp", "Global", "Systems", "Networks",
        "Logistics", "Consulting", "Holdings", "Security"
    };

    private static final String[] FIRST_NAMES = {
        "James", "Robert", "Michael", "David", "William", "Richard", "Joseph",
        "Sarah", "Jennifer", "Emily", "Jessica", "Amanda", "Ashley", "Stephanie",
        "Daniel", "Matthew", "Andrew", "Christopher", "Anthony", "Thomas"
    };

    private static final String[] LAST_NAMES = {
        "Smith", "Johnson", "Williams", "Brown", "Jones", "Miller", "Davis",
        "Wilson", "Anderson", "Taylor", "Thomas", "Jackson", "Harris", "Clark",
        "Martinez", "Robinson", "Walker", "Hall", "Young", "Allen"
    };

    private static final String[] STREET_NAMES = {
        "Main Street", "Oak Avenue", "Maple Drive", "Cedar Lane", "Elm Boulevard",
        "Park Road", "Pine Street", "Washington Avenue", "Lake Drive", "Hill Road",
        "River Road", "Spring Lane", "Sunset Boulevard", "Highland Avenue",
        "Commerce Drive", "Industrial Parkway", "Enterprise Way", "Corporate Drive"
    };

    private static final String[] CITIES = {
        "Springfield", "Georgetown", "Franklin", "Fairview", "Madison",
        "Arlington", "Greenville", "Bristol", "Lakewood", "Riverside",
        "Oakland", "Burlington", "Salem", "Milton", "Clayton"
    };

    private static final String[] STATES = {
        "CA", "TX", "NY", "FL", "IL", "PA", "OH", "GA", "NC", "MI",
        "NJ", "VA", "WA", "AZ", "MA", "CO", "TN", "IN", "MO", "MD"
    };

    private static final String[] EMAIL_DOMAINS = {
        "ditstek.com", "testmail.com", "autoqa.com"
    };

    // ===== Core Random Helpers =====

    private static String pickRandom(String[] array) {
        return array[RANDOM.nextInt(array.length)];
    }

    private static String randomDigits(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }

    /**
     * Unique numeric ID (4 digits) appended to names to guarantee uniqueness across runs.
     */
    private static String uniqueId() {
        return String.valueOf(1000 + RANDOM.nextInt(9000));
    }

    // ===== Organization Data =====

    /**
     * Realistic org title like "Horizon Solutions 4821"
     */
    public static String orgTitle() {
        return pickRandom(COMPANY_PREFIXES) + " " + pickRandom(COMPANY_SUFFIXES) + " " + uniqueId();
    }

    /**
     * Subdomain-safe domain like "horizon-solutions-4821"
     */
    public static String orgDomain() {
        String prefix = pickRandom(COMPANY_PREFIXES).toLowerCase();
        String suffix = pickRandom(COMPANY_SUFFIXES).toLowerCase();
        return prefix + "-" + suffix + "-" + uniqueId();
    }

    /**
     * Pages title like "Horizon Portal"
     */
    public static String pagesTitle() {
        return pickRandom(COMPANY_PREFIXES) + " Portal " + uniqueId();
    }

    /**
     * Subject prefix like "[Horizon-4821]"
     */
    public static String subjectPrefix() {
        return "[" + pickRandom(COMPANY_PREFIXES) + "-" + uniqueId() + "]";
    }

    // ===== Contact Data =====

    /**
     * Realistic email like "james.smith4821@ditstek.com"
     */
    public static String email() {
        String first = pickRandom(FIRST_NAMES).toLowerCase();
        String last = pickRandom(LAST_NAMES).toLowerCase();
        return first + "." + last + uniqueId() + "@" + pickRandom(EMAIL_DOMAINS);
    }

    /**
     * Realistic email with a specific domain.
     */
    public static String email(String domain) {
        String first = pickRandom(FIRST_NAMES).toLowerCase();
        String last = pickRandom(LAST_NAMES).toLowerCase();
        return first + "." + last + uniqueId() + "@" + domain;
    }

    /**
     * US-formatted phone number like "(512) 483-7291"
     */
    public static String phoneNumber() {
        String area = String.valueOf(200 + RANDOM.nextInt(800));    // 200–999
        String exchange = String.valueOf(200 + RANDOM.nextInt(800)); // 200–999
        String subscriber = randomDigits(4);
        return "(" + area + ") " + exchange + "-" + subscriber;
    }

    /**
     * Plain 10-digit phone number like "5124837291" (no formatting)
     */
    public static String phoneNumberPlain() {
        String area = String.valueOf(200 + RANDOM.nextInt(800));
        String exchange = String.valueOf(200 + RANDOM.nextInt(800));
        String subscriber = randomDigits(4);
        return area + exchange + subscriber;
    }

    /**
     * Realistic full address like "1847 Oak Avenue, Springfield, CA 60142"
     */
    public static String address() {
        String streetNumber = String.valueOf(100 + RANDOM.nextInt(9900));
        String zip = randomDigits(5);
        return streetNumber + " " + pickRandom(STREET_NAMES) + ", "
                + pickRandom(CITIES) + ", " + pickRandom(STATES) + " " + zip;
    }

    // ===== Person Data =====

    /**
     * Random first name like "James"
     */
    public static String firstName() {
        return pickRandom(FIRST_NAMES);
    }

    /**
     * Random last name like "Smith"
     */
    public static String lastName() {
        return pickRandom(LAST_NAMES);
    }

    /**
     * Full name like "James Smith"
     */
    public static String fullName() {
        return pickRandom(FIRST_NAMES) + " " + pickRandom(LAST_NAMES);
    }

    /**
     * Random number in range [min, max] (inclusive).
     */
    public static int randomInt(int min, int max) {
        return RANDOM.nextInt(max - min + 1) + min;
    }
}
