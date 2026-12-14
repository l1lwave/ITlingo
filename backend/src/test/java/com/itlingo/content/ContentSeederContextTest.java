package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

/**
 * Regression test: Spring must be able to instantiate ContentSeeder as a component even though it has
 * a second (package-private) constructor for tests. Registering it as a user configuration uses the same
 * annotation-driven constructor resolution as component scanning. No database is needed.
 */
class ContentSeederContextTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withBean(CourseRepository.class, () -> mock(CourseRepository.class))
            .withBean(TopicRepository.class, () -> mock(TopicRepository.class))
            .withBean(QuestionRepository.class, () -> mock(QuestionRepository.class))
            .withBean(FlashcardRepository.class, () -> mock(FlashcardRepository.class))
            .withUserConfiguration(ContentSeeder.class);

    @Test
    void shouldCreateContentSeederBeanWithRepositoriesInjected() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(ContentSeeder.class);
        });
    }
}
