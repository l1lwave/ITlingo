package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Map;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.tool.schema.internal.SchemaCreatorImpl;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

/**
 * F5 regression test: Hibernate adds CHECK constraints to enum columns (col in (...enum values...)) and to list
 * index columns, and ddl-auto update never changes an existing constraint, so a new enum value would make
 * inserts fail on an existing database. This test generates the MySQL DDL of the content entities with the
 * dialect configured in application.yml, offline (no database, no JDBC metadata), and asserts that the enum
 * columns are plain VARCHAR and that there is no check constraint.
 */
class EnumColumnDdlTest {

    private static String ddl;

    @BeforeAll
    static void generateDdl() {
        ddl = generateDdl(configuredDialect());
    }

    private static String configuredDialect() {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yml"));
        return yaml.getObject().getProperty("spring.jpa.properties.hibernate.dialect");
    }

    private static String generateDdl(String dialect) {
        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySettings(Map.of(
                        "hibernate.dialect", dialect,
                        // MySQLDialect emits column checks only from MySQL 8.0.16 on; without a connection it
                        // assumes 8.0.0, which would hide the bug. The developer's server is newer.
                        "jakarta.persistence.database-product-name", "MySQL",
                        "jakarta.persistence.database-product-version", "8.0.36",
                        // Offline: never open a JDBC connection to read database metadata.
                        "hibernate.temp.use_jdbc_metadata_defaults", "false",
                        "hibernate.boot.allow_jdbc_metadata_access", "false"))
                .build();
        try {
            Metadata metadata = new MetadataSources(registry)
                    .addAnnotatedClass(Course.class)
                    .addAnnotatedClass(Topic.class)
                    .addAnnotatedClass(Question.class)
                    .addAnnotatedClass(Flashcard.class)
                    .addAnnotatedClass(QuestionOption.class)
                    .addAnnotatedClass(BankWord.class)
                    .addAnnotatedClass(QuestionPair.class)
                    .buildMetadata();
            // Not the schema-generation.scripts settings: with a product name set, they render the script with
            // the stock MySQLDialect instead of the configured one.
            return String.join(";\n", new SchemaCreatorImpl(registry).generateCreationCommands(metadata, false))
                    .toLowerCase(Locale.ROOT);
        } finally {
            StandardServiceRegistryBuilder.destroy(registry);
        }
    }

    @Test
    void stockDialectWouldEmitChecks() {
        // Guards the test itself: if the settings above hid the checks, the assertions below would pass
        // whatever dialect is configured.
        assertThat(generateDdl("org.hibernate.dialect.MySQLDialect")).contains("check");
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
