import java.util.Locale;

class Protocol {
    static final int PORT = 5050;
    static String clean(String value) {
        return value.strip().toUpperCase(Locale.ROOT);
    }
    // These formats belong to the demonstration dataset.
    static String error(String license, String code) {
        if (!license.matches("[A-Z0-9]{1,16}"))
            return "License must contain 1-16 letters or digits.";
        if (!code.matches("[A-Z0-9]{1,10}"))
            return "Code must contain 1-10 letters or digits.";
        return "";
    }
}
