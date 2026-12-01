package com.itlingo.content;

import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Loads the starter topics and questions once, when the database is empty. Questions are original. */
@Component
public class ContentSeeder implements CommandLineRunner {

    private final TopicRepository topics;
    private final QuestionRepository questions;

    public ContentSeeder(TopicRepository topics, QuestionRepository questions) {
        this.topics = topics;
        this.questions = questions;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (topics.count() > 0) {
            return;
        }

        Topic java = topics.save(new Topic("java", "Java Basics",
                "Core Java concepts often asked in junior interviews."));
        Topic sql = topics.save(new Topic("sql", "SQL", "Queries, joins and aggregation."));
        Topic networking = topics.save(new Topic("networking", "Networking", "HTTP, DNS and TCP fundamentals."));
        Topic git = topics.save(new Topic("git", "Git", "Everyday version control questions."));

        questions.save(new Question(java,
                "Which keyword prevents a class from being subclassed?", 2,
                "A class marked final cannot be extended. abstract requires subclasses; static is unrelated to inheritance.",
                List.of("static", "abstract", "final", "private")));
        questions.save(new Question(java,
                "What does the HashMap class guarantee about key uniqueness?", 1,
                "A HashMap stores at most one value per key: putting an existing key replaces its value.",
                List.of("Keys may repeat and values are unique", "Each key maps to at most one value",
                        "Keys are kept in sorted order", "Duplicate values are rejected")));

        questions.save(new Question(sql,
                "Which clause filters rows after GROUP BY has been applied?", 3,
                "HAVING filters groups after aggregation. WHERE filters individual rows before grouping.",
                List.of("WHERE", "ORDER BY", "SELECT", "HAVING")));
        questions.save(new Question(sql,
                "Which join returns only rows that have matches in both tables?", 0,
                "An INNER JOIN keeps only matching rows. LEFT JOIN keeps all rows from the left table.",
                List.of("INNER JOIN", "LEFT JOIN", "RIGHT JOIN", "FULL OUTER JOIN")));

        questions.save(new Question(networking,
                "What does DNS do?", 2,
                "DNS translates human-readable domain names into IP addresses.",
                List.of("Encrypts web traffic", "Assigns IP addresses to devices",
                        "Translates domain names into IP addresses", "Routes packets between networks")));
        questions.save(new Question(networking,
                "Which HTTP status code means the resource was created?", 1,
                "201 Created is returned after a successful POST that creates a resource. 200 means OK in general.",
                List.of("200", "201", "204", "301")));

        questions.save(new Question(git,
                "Which command creates a new branch and switches to it?", 0,
                "git switch -c <name> (or git checkout -b <name>) creates and checks out a new branch.",
                List.of("git switch -c feature", "git branch --delete feature", "git merge feature", "git clone feature")));
    }
}
