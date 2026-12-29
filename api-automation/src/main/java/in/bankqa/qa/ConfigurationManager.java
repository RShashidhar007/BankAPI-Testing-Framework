package in.bankqa.qa;

import java.io.*;
import java.util.Properties;
import java.util.regex.Pattern;

public final class ConfigurationManager {
    private static final Properties config = new Properties();

    static {
        try (var input = ConfigurationManager.class.getResourceAsStream("/qa.properties")) {
            config.load(input);
            var env = new File("../.env");
            if (env.isFile())
                try (var local = new FileInputStream(env)) {
                    config.load(local);
                }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String get(String name) {
        if ("DB_PORT".equals(name) && compose()) return "1433";
        String value =
                System.getProperty(
                        name, System.getenv().getOrDefault(name, config.getProperty(name)));
        if (value == null || value.isBlank()) throw new IllegalStateException("Missing " + name);
        return value;
    }

    public static String url() {
        String base =
                System.getProperty(
                        "BASE_URL",
                        System.getenv()
                                .getOrDefault(
                                        "BASE_URL",
                                        config.getProperty(
                                                "BASE_URL",
                                                "http://127.0.0.1:" + get("API_PORT"))));
        if (!Pattern.matches("http://(127[.]0[.]0[.]1|localhost):[0-9]{1,5}", base)
                && !(compose() && base.equals("http://backend:8080")))
            throw new IllegalArgumentException("Local BankQA only");
        return base;
    }

    public static boolean compose() {
        return "true".equals(System.getenv("BANKQA_COMPOSE"));
    }

    private ConfigurationManager() {}
}
