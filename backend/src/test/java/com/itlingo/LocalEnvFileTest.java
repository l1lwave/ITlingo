package com.itlingo;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.Banner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.core.env.Environment;

/**
 * The real application.yml reads .env from the working directory, and real environment variables win over it.
 * Both are properties of the process, so a small Spring application is started in its own JVM in a temporary
 * directory. It has no web server and no database.
 */
class LocalEnvFileTest {

    private static final String FILE = """
            JWT_SECRET=secret-from-file
            SPRING_DATASOURCE_USERNAME=user-from-file
            SPRING_DATASOURCE_PASSWORD=password-from-file=#!
            """;

    @TempDir
    private Path workingDirectory;

    @Test
    void valuesComeFromTheFile() throws Exception {
        Files.writeString(workingDirectory.resolve(".env"), FILE);

        assertThat(resolve(Map.of()))
                .contains("[secret-from-file|user-from-file|password-from-file=#!]");
    }

    @Test
    void environmentVariablesWinOverTheFile() throws Exception {
        Files.writeString(workingDirectory.resolve(".env"), FILE);

        assertThat(resolve(Map.of("JWT_SECRET", "secret-from-env", "SPRING_DATASOURCE_PASSWORD", "password-from-env")))
                .contains("[secret-from-env|user-from-file|password-from-env]");
    }

    @Test
    void withoutFileAndVariablesThereAreNoDefaults() throws Exception {
        assertThat(resolve(Map.of())).contains("[|missing|missing]");
    }

    private String resolve(Map<String, String> variables) throws Exception {
        ProcessBuilder builder = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(), Probe.class.getName())
                .directory(workingDirectory.toFile())
                .redirectErrorStream(true);
        Map<String, String> environment = new HashMap<>(variables);
        environment.put("CLASSPATH", System.getProperty("java.class.path"));
        builder.environment().clear();
        builder.environment().putAll(environment);
        Process process = builder.start();
        String output = new String(process.getInputStream().readAllBytes());
        assertThat(process.waitFor()).as(output).isZero();
        return output;
    }

    /** Prints the resolved settings (test values only). */
    static final class Probe {

        public static void main(String[] args) {
            try (var context = new SpringApplicationBuilder(Probe.class)
                    .web(WebApplicationType.NONE).bannerMode(Banner.Mode.OFF).run(args)) {
                Environment env = context.getEnvironment();
                System.out.println("[" + env.getProperty("jwt.secret") + "|" + value(env, "username") + "|"
                        + value(env, "password") + "]");
            }
        }

        private static String value(Environment env, String name) {
            try {
                String value = env.getProperty("spring.datasource." + name);
                return value == null || value.contains("${") ? "missing" : value;
            } catch (IllegalArgumentException unresolvedPlaceholder) {
                return "missing";
            }
        }
    }
}
