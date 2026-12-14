package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * F5 regression test: Hibernate 6 adds a CHECK (col in (...enum values...)) constraint to enum columns, and
 * ddl-auto update never changes an existing constraint, so a new enum value would make inserts fail on an
 * existing database. This test generates the MySQL DDL of the content entities with the same dialect as
 * application.yml, offline (no database, no JDBC metadata), and asserts that the enum columns are plain
 * VARCHAR without a check constraint.
 */
class EnumColumnDdlTest {

    @TempDir
    static Path tempDir;

    private static StandardServiceRegistry registry;
    private static String ddl;
    private static boolean dialectEmitsColumnChecks;

    @BeforeAll
    static void generateDdl() throws IOException {
        Path script = tempDir.resolve("schema.sql");
        registry = new StandardServiceRegistryBuilder()
                .applySettings(Map.of(
                        "hibernate.dialect", "org.hibernate.dialect.MySQLDialect",
                        // MySQLDialect emits column checks only from MySQL 8.0.16 on; without a connection it
                        // assumes 8.0.0, which would hide the bug. The developer's server is newer.
                        "jakarta.persistence.database-product-name", "MySQL",
                        "jakarta.persistence.database-product-version", "8.0.36",
                        // Offline: never open a JDBC connection to read database metadata.
                        "hibernate.temp.use_jdbc_metadata_defaults", "false",
                        "hibernate.boot.allow_jdbc_metadata_access", "false",
                        // Write the CREATE statements to a script only; the database action stays "none".
                        "jakarta.persistence.schema-generation.scripts.action", "create",
                        "jakarta.persistence.schema-generation.scripts.create-target", script.toString(),
                        "hibernate.hbm2ddl.delimiter", ";"))
                .build();
        Metadata metadata = new MetadataSources(registry)
                .addAnnotatedClass(Course.class)
                .addAnnotatedClass(Topic.class)
                .addAnnotatedClass(Question.class)
                .addAnnotatedClass(Flashcard.class)
                .addAnnotatedClass(QuestionOption.class)
                .addAnnotatedClass(BankWord.class)
                .addAnnotatedClass(QuestionPair.class)
                .buildMetadata();
        dialectEmitsColumnChecks = metadata.getDatabase().getDialect().supportsColumnCheck();
        try (SessionFactory ignored = metadata.buildSessionFactory()) {
            // Building the session factory runs the script action.
        }
        ddl = Files.readString(script).toLowerCase(Locale.ROOT);
    }

    @AfterAll
    static void closeRegistry() {
        StandardServiceRegistryBuilder.destroy(registry);
    }

    @Test
    void dialectIsConfiguredLikeTheRealServer() {
        // Guards the test itself: with an 8.0.0 dialect Hibernate never emits the checks, so the
        // assertions below would pass even with the broken @Enumerated mapping.
        assertThat(dialectEmitsColumnChecks).isTrue();
    }

    @Test
    void questionsTableHasNoCheckConstraint() {
        String table = createTable("questions");
        assertThat(table).contains("type varchar(16)").contains("direction varchar(8)");
        assertThat(table).doesNotContain("check").doesNotContain("enum(");
    }

    @Test
    void coursesTableHasNoCheckConstraintOrNativeEnum() {
        String table = createTable("courses");
        assertThat(table).contains("kind varchar(20) not null");
        assertThat(table).doesNotContain("check").doesNotContain("enum(");
    }

    @Test
    void noContentTableHasACheckConstraint() {
        assertThat(ddl).contains("create table questions").doesNotContain("check");
    }

    private static String createTable(String name) {
        for (String statement : ddl.split(";")) {
            if (statement.strip().startsWith("create table " + name + " ")) {
                return statement;
            }
        }
        throw new AssertionError("No create table statement for " + name + " in:\n" + ddl);
    }
}
