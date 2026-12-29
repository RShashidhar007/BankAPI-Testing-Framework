package in.bankqa.qa;

import io.qameta.allure.Allure;
import io.restassured.response.Response;

import java.io.*;
import java.nio.file.*;
import java.time.Instant;

public final class Evidence {
    private Evidence() {}

    public static synchronized void log(String line) {
        try {
            Files.writeString(
                    Path.of("target", "evidence.log"),
                    Instant.now() + " " + line + System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void http(String method, String path, Object input, Response response) {
        boolean sensitive = path.startsWith("/auth");
        String message =
                method
                        + " "
                        + path
                        + " "
                        + (sensitive ? "[redacted]" : input == null ? "" : input)
                        + " -> "
                        + response.statusCode()
                        + " "
                        + response.time()
                        + "ms "
                        + (sensitive ? "[redacted]" : response.asString());
        log(message);
        if (Allure.getLifecycle().getCurrentTestCase().isPresent())
            Allure.addAttachment(method + " " + path, "text/plain", message);
    }
}
