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

    private static final String[] ASSET_TYPES = {
        "Truck", "Van", "Sedan", "SUV", "Pickup", "Trailer", "Forklift",
        "Loader", "Excavator", "Crane", "Tanker", "Flatbed", "Reefer"
    };

    private static final String[] ASSET_PREFIXES = {
        "Fleet", "Route", "Unit", "Cargo", "Heavy", "Express", "Prime",
        "Metro", "Alpine", "Coastal", "Summit", "Industrial"
    };

    private static final String[] VEHICLE_MAKES = {
        "Ford", "Chevrolet", "Toyota", "Honda", "Ram", "GMC", "Freightliner",
        "Peterbilt", "Kenworth", "Volvo", "Mack", "International"
    };

    private static final String[] VEHICLE_MODELS = {
        "F-150", "Silverado", "Tacoma", "Civic", "ProMaster", "Transit",
        "Sprinter", "Cascadia", "579", "T680", "VNL", "Anthem", "LT"
    };

    private static final String[] VEHICLE_COLORS = {
        "White", "Black", "Silver", "Red", "Blue", "Gray", "Green", "Yellow"
    };

    private static final String[] CUSTOMER_NAMES = {
        "GreenWaste Management",
        "Metro Disposal Services",
        "Citywide Sanitation",
        "EcoFleet Services",
        "Urban Waste Solutions",
        "CleanRoute Systems",
        "Industrial Haulage Corp",
        "SmartBin Logistics",
        "WasteTrack Solutions",
        "EnviroFleet Services"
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
     * Customer name like "GreenWaste Management 4821"
     */
    public static String customerName() {
        return pickRandom(CUSTOMER_NAMES) + " " + uniqueId();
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

    // ===== Asset Data =====

    /**
     * Realistic asset name like "Fleet Truck 4821"
     */
    public static String assetName() {
        return pickRandom(ASSET_PREFIXES) + " " + pickRandom(ASSET_TYPES) + " " + uniqueId();
    }

    /**
     * Realistic 17-character VIN like "1FTFW1ET3DFA12345"
     */
    public static String vin() {
        String[] vinPrefixes = {"1FTFW1ET3DFA", "3C6UR5GL4JG", "1GCGG25K071", "2FMDK3GC5BB", "5TFEM5F11AX"};
        return pickRandom(vinPrefixes) + randomDigits(5);
    }

    /**
     * Alphanumeric serial number like "SN-A4821-XK"
     */
    public static String serialNumber() {
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        char c1 = letters.charAt(RANDOM.nextInt(letters.length()));
        char c2 = letters.charAt(RANDOM.nextInt(letters.length()));
        return "SN-" + c1 + uniqueId() + "-" + c2 + letters.charAt(RANDOM.nextInt(letters.length()));
    }

    /**
     * Random vehicle make like "Ford"
     */
    public static String vehicleMake() {
        return pickRandom(VEHICLE_MAKES);
    }

    /**
     * Random vehicle model like "F-150 4821"
     */
    public static String vehicleModel() {
        return pickRandom(VEHICLE_MODELS) + " " + uniqueId();
    }

    /**
     * Random vehicle color like "White"
     */
    public static String vehicleColor() {
        return pickRandom(VEHICLE_COLORS);
    }

    /**
     * Random vehicle year between 2010 and 2026
     */
    public static String vehicleYear() {
        return String.valueOf(2010 + RANDOM.nextInt(17));
    }

    /**
     * Random odometer reading between 1000 and 250000
     */
    public static String odometerReading() {
        return String.valueOf(1000 + RANDOM.nextInt(249000));
    }

    /**
     * Random MPG value between 1 and 60 for vehicle fuel efficiency.
     */
    public static String vehicleFuelEfficiency() {
        return String.valueOf(1 + RANDOM.nextInt(60));
    }

    /**
     * Random number in range [min, max] (inclusive).
     */
    public static int randomInt(int min, int max) {
        return RANDOM.nextInt(max - min + 1) + min;
    }

    // ===== Custom Field Data =====

    public static String powerUnitMake() {
        return vehicleMake() + " " + uniqueId();
    }

    public static String powerUnitSerial() {
        return "PU-" + randomDigits(7);
    }

    public static String compactorManufacturer() {
        return pickRandom(COMPANY_PREFIXES) + " " + uniqueId();
    }

    public static String customBusinessUnit() {
        return "BU-" + uniqueId();
    }

    public static String divisionOrganization() {
        return pickRandom(COMPANY_PREFIXES) + " Division " + uniqueId();
    }

    public static String routeNumber() {
        return "R-" + randomDigits(4);
    }

    public static String size() {
        String[] sizes = { "Small", "Medium", "Large", "XL" };
        return pickRandom(sizes) + "-" + uniqueId();
    }

    public static String area() {
        return "Area-" + uniqueId();
    }
}
