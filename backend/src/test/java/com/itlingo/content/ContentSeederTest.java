package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itlingo.content.ContentSeeder.Result;
import com.itlingo.content.StarterContent.StarterCourse;
import com.itlingo.content.StarterContent.StarterOption;
import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import com.itlingo.content.StarterFlashcards.StarterFlashcard;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

// Repositories are mocks, so no database is needed. Each test builds its own entities.
@ExtendWith(MockitoExtension.class)
class ContentSeederTest {

    private static final List<StarterCourse> CUSTOM_COURSES = List.of(
            new StarterCourse("java", "Java", "Java", CourseKind.PROGRAMMING),
            new StarterCourse("english-it", "English for IT", "Английский для IT", CourseKind.LANGUAGE));

    // The Russian text of "abstract" is null (technical term).
    private static final StarterQuestion KEYWORD_QUESTION = new StarterQuestion("Which keyword?", "Какое слово?", 1,
            "Because B.", "Потому что B.",
            List.of(new StarterOption("static", "статический"),
                    new StarterOption("final", "финальный"),
                    new StarterOption("abstract", null),
                    new StarterOption("private", "приватный")));

    private static final StarterQuestion SECOND_QUESTION = new StarterQuestion("Second?", "Второй?", 0,
            "Because A.", "Потому что A.",
            List.of(new StarterOption("a", null), new StarterOption("b", null)));

    // One topic of the java course.
    private static final List<StarterTopic> CUSTOM_STARTER = List.of(
            new StarterTopic("java", "java", "Java Basics", "Основы Java", "Core concepts", "Ключевые концепции",
                    List.of(KEYWORD_QUESTION)));

    @Mock
    private CourseRepository courses;

    @Mock
    private TopicRepository topics;

    @Mock
    private QuestionRepository questions;

    @Mock
    private FlashcardRepository flashcards;

    /**
     * In-memory stand-in for the three repositories: findBySlug, findByTopicSlugOrderByIdAsc and save
     * work on maps, so a seeder run can be repeated against the state the previous run left.
     */
    private final class FakeDb {
        final Map<String, Course> courseBySlug = new HashMap<>();
        final Map<String, Topic> topicBySlug = new HashMap<>();
        final Map<String, List<Question>> questionsByTopic = new HashMap<>();
        final Map<String, Flashcard> flashcardBySlug = new HashMap<>();

        FakeDb() {
            lenient().when(courses.findBySlug(anyString()))
                    .thenAnswer(inv -> Optional.ofNullable(courseBySlug.get(inv.<String>getArgument(0))));
            lenient().when(courses.save(any(Course.class))).thenAnswer(inv -> {
                Course c = inv.getArgument(0);
                courseBySlug.put(c.getSlug(), c);
                return c;
            });
            lenient().when(topics.findBySlug(anyString()))
                    .thenAnswer(inv -> Optional.ofNullable(topicBySlug.get(inv.<String>getArgument(0))));
            lenient().when(topics.save(any(Topic.class))).thenAnswer(inv -> {
                Topic t = inv.getArgument(0);
                topicBySlug.put(t.getSlug(), t);
                return t;
            });
            lenient().when(questions.findByTopicSlugOrderByIdAsc(anyString())).thenAnswer(inv ->
                    List.copyOf(questionsByTopic.getOrDefault(inv.<String>getArgument(0), List.of())));
            lenient().when(flashcards.findBySlug(anyString()))
                    .thenAnswer(inv -> Optional.ofNullable(flashcardBySlug.get(inv.<String>getArgument(0))));
            lenient().when(flashcards.save(any(Flashcard.class))).thenAnswer(inv -> {
                Flashcard f = inv.getArgument(0);
                flashcardBySlug.put(f.getSlug(), f);
                return f;
            });
            lenient().when(questions.save(any(Question.class))).thenAnswer(inv -> {
                Question q = inv.getArgument(0);
                Topic topic = (Topic) ReflectionTestUtils.getField(q, "topic");
                List<Question> list = questionsByTopic.computeIfAbsent(topic.getSlug(), k -> new ArrayList<>());
                if (!list.contains(q)) {
                    list.add(q);
                }
                return q;
            });
        }

        Flashcard addFlashcard(Flashcard card) {
            flashcardBySlug.put(card.getSlug(), card);
            return card;
        }

        Course addCourse(Course course) {
            courseBySlug.put(course.getSlug(), course);
            return course;
        }

        Topic addTopic(Topic topic) {
            topicBySlug.put(topic.getSlug(), topic);
            return topic;
        }

        Question addQuestion(Topic topic, Question question) {
            questionsByTopic.computeIfAbsent(topic.getSlug(), k -> new ArrayList<>()).add(question);
            return question;
        }

        /** Courses of CUSTOM_COURSES, already in the database with Russian titles. */
        Course addCustomCourses() {
            addCourse(new Course("english-it", "English for IT", "Английский для IT", CourseKind.LANGUAGE, 1));
            return addCourse(new Course("java", "Java", "Java", CourseKind.PROGRAMMING, 0));
        }
    }

    /**
     * An existing row for a starter item with its real type and type fields (direction, audio text,
     * accepted answers, bank words, pairs), but with every Russian field still null, as in a database
     * from before T8. The type fields matter: the seeder matches TRANSCRIBE by audio text and MATCH by
     * pairs, so a plain CHOICE row would not count as the same question.
     */
    private static Question starterQuestionWithoutRussian(Topic topic, StarterQuestion sq) {
        List<QuestionOption> options = sq.options().stream().map(o -> new QuestionOption(o.text(), null)).toList();
        return switch (sq.type()) {
            case CHOICE -> new Question(topic, sq.prompt(), null, sq.correctIndex(), sq.explanation(), null,
                    options);
            case LISTEN -> Question.listen(topic, sq.prompt(), null, sq.audioText(), sq.correctIndex(),
                    sq.explanation(), null, options);
            case TRANSLATE -> Question.translate(topic, sq.prompt(), null, sq.direction(), sq.explanation(), null,
                    sq.acceptedAnswers());
            case WORD_BANK -> Question.wordBank(topic, sq.prompt(), sq.direction(), sq.explanation(), null,
                    sq.acceptedAnswers(), sq.decoys());
            case TRANSCRIBE -> Question.transcribe(topic, sq.prompt(), null, sq.audioText(), sq.explanation(), null,
                    sq.acceptedAnswers());
            case MATCH -> Question.match(topic, sq.prompt(), null, sq.explanation(), null,
                    sq.pairs().stream().map(p -> new QuestionPair(p.left(), p.right())).toList());
        };
    }

    private static Question keywordQuestionWithRussian(Topic topic) {
        return new Question(topic, "Which keyword?", "Какое слово?", 1, "Because B.", "Потому что B.",
                List.of(new QuestionOption("static", "статический"), new QuestionOption("final", "финальный"),
                        new QuestionOption("abstract", null), new QuestionOption("private", "приватный")));
    }

    @Test
    void shouldInsertCoursesTopicAndQuestionWithRussianTextWhenDatabaseIsEmpty() {
        when(courses.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));
        when(topics.save(any(Topic.class))).thenAnswer(inv -> inv.getArgument(0));
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards, CUSTOM_COURSES, CUSTOM_STARTER, List.of());

        Result result = seeder.upsert();

        assertThat(result).isEqualTo(new Result(2, 1, 1, 0, 0, 0, 0, 0));
        ArgumentCaptor<Course> courseCaptor = ArgumentCaptor.forClass(Course.class);
        verify(courses, times(2)).save(courseCaptor.capture());
        assertThat(courseCaptor.getAllValues())
                .extracting(Course::getSlug, Course::getPosition, Course::getKind)
                .containsExactly(tuple("java", 0, CourseKind.PROGRAMMING), tuple("english-it", 1, CourseKind.LANGUAGE));
        assertThat(courseCaptor.getAllValues().get(1).title(Lang.RU)).isEqualTo("Английский для IT");

        ArgumentCaptor<Topic> topicCaptor = ArgumentCaptor.forClass(Topic.class);
        ArgumentCaptor<Question> questionCaptor = ArgumentCaptor.forClass(Question.class);
        verify(topics, times(1)).save(topicCaptor.capture());
        verify(questions, times(1)).save(questionCaptor.capture());
        Topic topic = topicCaptor.getValue();
        Question question = questionCaptor.getValue();
        assertThat(topic.getSlug()).isEqualTo("java");
        assertThat(topic.getCourse().getSlug()).isEqualTo("java");
        assertThat(topic.getTitleRu()).isEqualTo("Основы Java");
        assertThat(topic.getDescriptionRu()).isEqualTo("Ключевые концепции");
        assertThat(question.prompt(Lang.RU)).isEqualTo("Какое слово?");
        assertThat(question.explanation(Lang.RU)).isEqualTo("Потому что B.");
        assertThat(question.getCorrectIndex()).isEqualTo(1);
        assertThat(question.optionTexts(Lang.RU))
                .containsExactly("статический", "финальный", "abstract", "приватный");
        // A new topic has no questions yet, so the seeder does not query them.
        verify(questions, never()).findByTopicSlugOrderByIdAsc(anyString());
    }

    @Test
    void shouldInsertSharedTopicWithoutCourse() {
        new FakeDb();
        List<StarterTopic> starter = List.of(new StarterTopic(StarterContent.SHARED, "git", "Git", "Git",
                "Version control", "Контроль версий", List.of()));
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards, CUSTOM_COURSES, starter, List.of());

        seeder.upsert();

        ArgumentCaptor<Topic> topicCaptor = ArgumentCaptor.forClass(Topic.class);
        verify(topics).save(topicCaptor.capture());
        assertThat(topicCaptor.getValue().getCourse()).isNull();
    }

    @Test
    void shouldInsertEveryStarterCourseTopicAndQuestionOfTheRealContentWhenDatabaseIsEmpty() {
        when(courses.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));
        when(topics.save(any(Topic.class))).thenAnswer(inv -> inv.getArgument(0));
        int expectedQuestions = StarterContent.TOPICS.stream().mapToInt(t -> t.questions().size()).sum();
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards);

        seeder.run();

        verify(courses, times(StarterContent.COURSES.size())).save(any(Course.class));
        verify(topics, times(StarterContent.TOPICS.size())).save(any(Topic.class));
        verify(questions, times(expectedQuestions)).save(any(Question.class));
    }

    @Test
    void shouldInsertOnlyTheMissingCourseTopicAndQuestionInAnExistingDatabase() {
        FakeDb db = new FakeDb();
        Course java = db.addCourse(new Course("java", "Java", "Java", CourseKind.PROGRAMMING, 0));
        Topic javaTopic = db.addTopic(new Topic("java", "Java Basics", "Core concepts", "Основы Java",
                "Ключевые концепции", java, 0));
        Question existing = db.addQuestion(javaTopic, keywordQuestionWithRussian(javaTopic));
        List<StarterTopic> starter = List.of(
                new StarterTopic("java", "java", "Java Basics", "Основы Java", "Core concepts", "Ключевые концепции",
                        List.of(KEYWORD_QUESTION, SECOND_QUESTION)),
                new StarterTopic("english-it", "it-vocabulary", "Core IT Vocabulary", "Базовая IT-лексика",
                        "Words", "Слова", List.of(SECOND_QUESTION)));
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards, CUSTOM_COURSES, starter, List.of());

        Result result = seeder.upsert();

        // english-it course; it-vocabulary topic; SECOND_QUESTION in java and in it-vocabulary.
        assertThat(result).isEqualTo(new Result(1, 1, 2, 0, 0, 0, 0, 0));
        assertThat(db.courseBySlug.get("english-it").getPosition()).isEqualTo(1);
        assertThat(db.topicBySlug.get("it-vocabulary").getCourse().getSlug()).isEqualTo("english-it");
        assertThat(db.questionsByTopic.get("java")).hasSize(2).startsWith(existing);
        assertThat(db.questionsByTopic.get("it-vocabulary")).extracting(Question::getPrompt)
                .containsExactly("Second?");
        verify(courses, never()).save(java);
        verify(topics, never()).save(javaTopic);
        verify(questions, never()).save(existing);
    }

    @Test
    void shouldInsertNothingWhenRunASecondTimeOnTheRealStarterContent() {
        FakeDb db = new FakeDb();
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards);

        Result first = seeder.upsert();
        Result second = seeder.upsert();

        int expectedQuestions = StarterContent.TOPICS.stream().mapToInt(t -> t.questions().size()).sum();
        assertThat(first).isEqualTo(new Result(StarterContent.COURSES.size(), StarterContent.TOPICS.size(),
                expectedQuestions, 0, 0, 0, StarterFlashcards.CARDS.size(), 0));
        assertThat(db.flashcardBySlug).hasSize(StarterFlashcards.CARDS.size());
        assertThat(second).isEqualTo(new Result(0, 0, 0, 0, 0, 0, 0, 0));
        assertThat(db.questionsByTopic.values().stream().mapToInt(List::size).sum()).isEqualTo(expectedQuestions);
    }

    @Test
    void shouldLinkExistingStarterTopicToItsCourseOnlyWhenItHasNone() {
        FakeDb db = new FakeDb();
        db.addCustomCourses();
        Course english = db.courseBySlug.get("english-it");
        // Existing database from before ADR 0005: "java" has no course.
        Topic unlinked = db.addTopic(new Topic("java", "Java Basics", "Core concepts", "Основы Java",
                "Ключевые концепции", null, 0));
        // Someone moved this topic to another course by hand: the seeder must keep that link.
        Topic linkedElsewhere = db.addTopic(new Topic("sql", "SQL", "Queries", "SQL", "Запросы", english, 1));
        List<StarterTopic> starter = List.of(
                new StarterTopic("java", "java", "Java Basics", "Основы Java", "Core concepts", "Ключевые концепции",
                        List.of()),
                new StarterTopic("java", "sql", "SQL", "SQL", "Queries", "Запросы", List.of()));
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards, CUSTOM_COURSES, starter, List.of());

        Result first = seeder.upsert();
        Result second = seeder.upsert();

        assertThat(first).isEqualTo(new Result(0, 0, 0, 1, 0, 0, 0, 0));
        assertThat(second).isEqualTo(new Result(0, 0, 0, 0, 0, 0, 0, 0));
        assertThat(unlinked.getCourse().getSlug()).isEqualTo("java");
        assertThat(linkedElsewhere.getCourse()).isSameAs(english);
        verify(topics, times(1)).save(unlinked);
        verify(topics, never()).save(linkedElsewhere);
    }

    @Test
    void shouldFillOnlyMissingRussianFieldsWhenDatabaseAlreadyHasStarterContent() {
        FakeDb db = new FakeDb();
        Course java = db.addCourse(new Course("java", "Java", null, CourseKind.PROGRAMMING, 0));
        db.addCourse(new Course("english-it", "English for IT", "Английский для IT", CourseKind.LANGUAGE, 1));
        Topic topic = db.addTopic(new Topic("java", "Java Basics", "Core concepts", null, "Уже есть", java, 0));
        Question question = db.addQuestion(topic, new Question(topic, "Which keyword?", null, 1, "Because B.",
                "Своё объяснение",
                List.of(new QuestionOption("static", null),
                        new QuestionOption("final", "финальный"),
                        new QuestionOption("abstract", null),
                        new QuestionOption("private", null))));
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards, CUSTOM_COURSES, CUSTOM_STARTER, List.of());

        Result result = seeder.upsert();

        // course title + topic title + question prompt + option "static" + option "private"
        // (abstract has no Russian text)
        assertThat(result).isEqualTo(new Result(0, 0, 0, 0, 5, 0, 0, 0));
        assertThat(java.getTitleRu()).isEqualTo("Java");
        assertThat(topic.getTitleRu()).isEqualTo("Основы Java");
        assertThat(topic.getDescriptionRu()).isEqualTo("Уже есть");
        assertThat(question.getPromptRu()).isEqualTo("Какое слово?");
        assertThat(question.getExplanationRu()).isEqualTo("Своё объяснение");
        assertThat(question.optionTexts(Lang.RU))
                .containsExactly("статический", "финальный", "abstract", "приватный");
        assertThat(topic.getTitle()).isEqualTo("Java Basics");
        assertThat(question.getPrompt()).isEqualTo("Which keyword?");
        verify(topics).save(topic);
        verify(questions).save(question);
    }

    @Test
    void shouldFillRussianAndLinkCoursesOnAnOldDatabaseAndChangeNothingOnTheSecondRun() {
        FakeDb db = new FakeDb();
        for (StarterTopic st : StarterContent.TOPICS) {
            // Simulate an existing database from before T8 and ADR 0005: no Russian text, no courses.
            Topic topic = db.addTopic(new Topic(st.slug(), st.title(), st.description(), null, null));
            st.questions().forEach(sq -> db.addQuestion(topic, starterQuestionWithoutRussian(topic, sq)));
        }
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards);

        Result first = seeder.upsert();
        Result second = seeder.upsert();

        long linkedTopics = StarterContent.TOPICS.stream().filter(t -> t.course() != null).count();
        assertThat(first.coursesInserted()).isEqualTo(StarterContent.COURSES.size());
        assertThat(first.topicsInserted()).isZero();
        assertThat(first.questionsInserted()).isZero();
        assertThat(first.linksSet()).isEqualTo((int) linkedTopics);
        assertThat(first.russianFilled()).isPositive();
        assertThat(first.positionsSet()).isEqualTo(StarterContent.TOPICS.size());
        assertThat(second).isEqualTo(new Result(0, 0, 0, 0, 0, 0, 0, 0));
        for (StarterTopic st : StarterContent.TOPICS) {
            Topic topic = db.topicBySlug.get(st.slug());
            assertThat(topic.getTitleRu()).isEqualTo(st.titleRu());
            if (st.course() == null) {
                assertThat(topic.getCourse()).as("course of %s", st.slug()).isNull();
            } else {
                assertThat(topic.getCourse().getSlug()).as("course of %s", st.slug()).isEqualTo(st.course());
            }
        }
    }

    @Test
    void shouldSetPositionsFromStarterOrderOnInsert() {
        FakeDb db = new FakeDb();
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards);

        seeder.upsert();

        for (int i = 0; i < StarterContent.TOPICS.size(); i++) {
            String slug = StarterContent.TOPICS.get(i).slug();
            assertThat(db.topicBySlug.get(slug).getPosition()).as("position of %s", slug).isEqualTo(i);
        }
    }

    @Test
    void shouldSetMissingAndCorrectWrongPositionsOnceAndLeaveNonStarterTopicsAlone() {
        FakeDb db = new FakeDb();
        Course java = db.addCustomCourses();
        Topic missing = db.addTopic(new Topic("java", "Java Basics", "Core concepts", "Основы Java",
                "Ключевые концепции", java));
        Topic wrong = db.addTopic(new Topic("java-streams", "Streams", "Streams API", "Стримы", "API стримов",
                java, 7));
        Topic correct = db.addTopic(new Topic("sql", "SQL", "Queries", "SQL", "Запросы", null, 2));
        Topic custom = db.addTopic(new Topic("docker", "Docker", "Containers"));
        List<StarterTopic> starter = List.of(
                new StarterTopic("java", "java", "Java Basics", "Основы Java", "Core concepts", "Ключевые концепции",
                        List.of()),
                new StarterTopic("java", "java-streams", "Streams", "Стримы", "Streams API", "API стримов",
                        List.of()),
                new StarterTopic(StarterContent.SHARED, "sql", "SQL", "SQL", "Queries", "Запросы", List.of()));
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards, CUSTOM_COURSES, starter, List.of());

        Result first = seeder.upsert();
        Result second = seeder.upsert();

        assertThat(first).isEqualTo(new Result(0, 0, 0, 0, 0, 2, 0, 0));
        assertThat(second).isEqualTo(new Result(0, 0, 0, 0, 0, 0, 0, 0));
        assertThat(missing.getPosition()).isEqualTo(0);
        assertThat(wrong.getPosition()).isEqualTo(1);
        assertThat(correct.getPosition()).isEqualTo(2);
        assertThat(custom.getPosition()).isNull();
        // Texts are never overwritten by a position update.
        assertThat(wrong.getTitle()).isEqualTo("Streams");
        assertThat(wrong.getTitleRu()).isEqualTo("Стримы");
        verify(topics, times(1)).save(missing);
        verify(topics, times(1)).save(wrong);
        verify(topics, never()).save(correct);
        verify(topics, never()).save(custom);
    }

    @Test
    void shouldNotTouchNonStarterTopicsAndQuestions() {
        FakeDb db = new FakeDb();
        Course java = db.addCustomCourses();
        Topic topic = db.addTopic(new Topic("java", "Java Basics", "Core concepts", "Основы Java",
                "Ключевые концепции", java, 0));
        db.addQuestion(topic, keywordQuestionWithRussian(topic));
        // A question added by someone else: its prompt differs from the starter prompt, so it is not touched.
        Question custom = db.addQuestion(topic, new Question(topic, "A different question?", null, 0, "Custom.",
                null, List.of(new QuestionOption("a", null), new QuestionOption("b", null))));
        Topic otherTopic = db.addTopic(new Topic("docker", "Docker", "Containers"));
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards, CUSTOM_COURSES, CUSTOM_STARTER, List.of());

        Result result = seeder.upsert();

        assertThat(result).isEqualTo(new Result(0, 0, 0, 0, 0, 0, 0, 0));
        assertThat(custom.getPromptRu()).isNull();
        assertThat(otherTopic.getCourse()).isNull();
        verify(topics, never()).save(any(Topic.class));
        verify(questions, never()).save(any(Question.class));
        verify(courses, never()).save(any(Course.class));
    }

    @Test
    void shouldSkipQuestionWhenItsOptionCountDiffersFromStarterData() {
        FakeDb db = new FakeDb();
        Course java = db.addCustomCourses();
        Topic topic = db.addTopic(new Topic("java", "Java Basics", "Core concepts", "Основы Java",
                "Ключевые концепции", java, 0));
        // Three options in the database, four in the starter data.
        Question question = db.addQuestion(topic, new Question(topic, "Which keyword?", null, 1, "Because B.", null,
                List.of(new QuestionOption("static", null),
                        new QuestionOption("final", null),
                        new QuestionOption("abstract", null))));
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards, CUSTOM_COURSES, CUSTOM_STARTER, List.of());

        Result result = seeder.upsert();

        // The question matches by prompt, so it is neither filled nor inserted a second time.
        assertThat(result).isEqualTo(new Result(0, 0, 0, 0, 0, 0, 0, 0));
        assertThat(question.getPromptRu()).isNull();
        assertThat(question.getExplanationRu()).isNull();
        verify(questions, never()).save(any(Question.class));
    }

    @Test
    void shouldFailWhenAStarterTopicRefersToAnUnknownCourse() {
        new FakeDb();
        List<StarterTopic> starter = List.of(new StarterTopic("cobol", "cobol-basics", "COBOL", "COBOL",
                "Old", "Старое", List.of()));
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards, CUSTOM_COURSES, starter, List.of());

        assertThatThrownBy(seeder::upsert)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("cobol");
        verify(topics, never()).save(any(Topic.class));
    }

    // --- flashcards (ADR 0006) ---

    private static final List<StarterFlashcard> CUSTOM_CARDS = List.of(
            new StarterFlashcard("english-it", "to-deploy", "to deploy", "to release", "развернуть",
                    "We deploy on Friday."),
            new StarterFlashcard("english-it", "a-bug", "a bug", "a defect", "баг", "I found a bug."));

    private ContentSeeder seederWithCards(List<StarterFlashcard> cards) {
        return new ContentSeeder(courses, topics, questions, flashcards, CUSTOM_COURSES, List.of(), cards);
    }

    @Test
    void shouldInsertFlashcardsWithCourseAndPositionOnceAndNothingOnTheSecondRun() {
        FakeDb db = new FakeDb();
        db.addCustomCourses();
        ContentSeeder seeder = seederWithCards(CUSTOM_CARDS);

        Result first = seeder.upsert();
        Result second = seeder.upsert();

        assertThat(first).isEqualTo(new Result(0, 0, 0, 0, 0, 0, 2, 0));
        assertThat(second).isEqualTo(new Result(0, 0, 0, 0, 0, 0, 0, 0));
        Flashcard deploy = db.flashcardBySlug.get("to-deploy");
        assertThat(deploy.getCourse().getSlug()).isEqualTo("english-it");
        assertThat(deploy.getPosition()).isZero();
        assertThat(deploy.getTerm()).isEqualTo("to deploy");
        assertThat(deploy.meaning(Lang.RU)).isEqualTo("развернуть");
        assertThat(deploy.getExample()).isEqualTo("We deploy on Friday.");
        assertThat(db.flashcardBySlug.get("a-bug").getPosition()).isEqualTo(1);
        verify(flashcards, times(2)).save(any(Flashcard.class));
    }

    @Test
    void shouldFillMissingRussianMeaningAndFixPositionButNeverOverwriteFlashcardTexts() {
        FakeDb db = new FakeDb();
        Course english = db.addCourse(new Course("english-it", "English for IT", "Английский для IT",
                CourseKind.LANGUAGE, 1));
        db.addCourse(new Course("java", "Java", "Java", CourseKind.PROGRAMMING, 0));
        // Edited by hand: own English texts, no Russian meaning, no position.
        Flashcard edited = db.addFlashcard(new Flashcard("to-deploy", english, "to deploy (v.)", "my meaning",
                null, "My example.", null));
        // Own Russian meaning and a wrong position.
        Flashcard misplaced = db.addFlashcard(new Flashcard("a-bug", english, "a bug", "a defect", "своё",
                "I found a bug.", 5));
        ContentSeeder seeder = seederWithCards(CUSTOM_CARDS);

        Result first = seeder.upsert();
        Result second = seeder.upsert();

        assertThat(first).isEqualTo(new Result(0, 0, 0, 0, 1, 0, 0, 2));
        assertThat(second).isEqualTo(new Result(0, 0, 0, 0, 0, 0, 0, 0));
        assertThat(edited.getMeaningRu()).isEqualTo("развернуть");
        assertThat(edited.getTerm()).isEqualTo("to deploy (v.)");
        assertThat(edited.getMeaning()).isEqualTo("my meaning");
        assertThat(edited.getExample()).isEqualTo("My example.");
        assertThat(edited.getPosition()).isZero();
        assertThat(misplaced.getMeaningRu()).isEqualTo("своё");
        assertThat(misplaced.getPosition()).isEqualTo(1);
        verify(flashcards, times(1)).save(edited);
        verify(flashcards, times(1)).save(misplaced);
    }

    @Test
    void shouldNotTouchFlashcardsThatAreNotStarterContent() {
        FakeDb db = new FakeDb();
        db.addCustomCourses();
        Course english = db.courseBySlug.get("english-it");
        Flashcard custom = db.addFlashcard(new Flashcard("a-sprint", english, "a sprint", "an iteration", null,
                "The sprint ends today.", null));
        ContentSeeder seeder = seederWithCards(List.of());

        Result result = seeder.upsert();

        assertThat(result).isEqualTo(new Result(0, 0, 0, 0, 0, 0, 0, 0));
        assertThat(custom.getPosition()).isNull();
        assertThat(custom.getMeaningRu()).isNull();
        verify(flashcards, never()).save(any(Flashcard.class));
    }

    @Test
    void shouldFailWhenAStarterFlashcardRefersToAnUnknownCourse() {
        new FakeDb();
        ContentSeeder seeder = seederWithCards(List.of(
                new StarterFlashcard("english", "a-typo", "a typo", "a small mistake", "опечатка", "A typo.")));

        assertThatThrownBy(seeder::upsert)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("a-typo");
        verify(flashcards, never()).save(any(Flashcard.class));
    }

    // --- exercise types (ADR 0007) ---

    private static final StarterQuestion TRANSLATE_QUESTION = StarterQuestion.translate(TranslationDirection.EN_RU,
            "The release is on Friday.", "Future plans.", "Планы.", "Релиз в пятницу.", "Выпуск в пятницу.");

    private static final StarterQuestion LISTEN_QUESTION = StarterQuestion.listen("Yesterday I fixed the build.",
            "What was fixed?", "Что исправили?", 1, "The build.", "Сборку.",
            List.of(new StarterOption("Tests", "Тесты"), new StarterOption("The build", "Сборка")));

    @Test
    void shouldInsertTranslateAndListenQuestionsWithTheirFields() {
        FakeDb db = new FakeDb();
        List<StarterTopic> starter = List.of(new StarterTopic("english-it", "english", "English", "Английский",
                "Words", "Слова", List.of(TRANSLATE_QUESTION, LISTEN_QUESTION)));
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards, CUSTOM_COURSES, starter, List.of());

        Result result = seeder.upsert();

        assertThat(result.questionsInserted()).isEqualTo(2);
        List<Question> saved = db.questionsByTopic.get("english");
        Question translate = saved.get(0);
        assertThat(translate.getType()).isEqualTo(QuestionType.TRANSLATE);
        assertThat(translate.getDirection()).isEqualTo(TranslationDirection.EN_RU);
        assertThat(translate.getAcceptedAnswers()).containsExactly("Релиз в пятницу.", "Выпуск в пятницу.");
        assertThat(translate.getOptions()).isEmpty();
        assertThat(translate.getCorrectIndex()).isEqualTo(-1);
        assertThat(translate.explanation(Lang.RU)).isEqualTo("Планы.");
        Question listen = saved.get(1);
        assertThat(listen.getType()).isEqualTo(QuestionType.LISTEN);
        assertThat(listen.getAudioText()).isEqualTo("Yesterday I fixed the build.");
        assertThat(listen.getCorrectIndex()).isEqualTo(1);
        assertThat(listen.optionTexts(Lang.RU)).containsExactly("Тесты", "Сборка");

        // A second run inserts nothing and changes nothing.
        Result second = seeder.upsert();
        assertThat(second.questionsInserted()).isZero();
        assertThat(second.russianFilled()).isZero();
        assertThat(db.questionsByTopic.get("english")).hasSize(2);
    }

    @Test
    void shouldNeverRewriteTheTypeOfAnExistingQuestionWithTheSamePrompt() {
        FakeDb db = new FakeDb();
        db.addCustomCourses();
        Topic topic = db.addTopic(new Topic("english", "English", "Words", "Английский", "Слова",
                db.courseBySlug.get("english-it"), 0));
        // An existing CHOICE row whose prompt equals the starter TRANSLATE source sentence.
        Question existing = db.addQuestion(topic, new Question(topic, "The release is on Friday.", null, 0,
                "Old.", "Старое.", List.of(new QuestionOption("a", null))));
        List<StarterTopic> starter = List.of(new StarterTopic("english-it", "english", "English", "Английский",
                "Words", "Слова", List.of(TRANSLATE_QUESTION)));
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards, CUSTOM_COURSES, starter, List.of());

        Result result = seeder.upsert();

        assertThat(result.questionsInserted()).isZero();
        assertThat(existing.getType()).isEqualTo(QuestionType.CHOICE);
        assertThat(existing.getAcceptedAnswers()).isEmpty();
        assertThat(existing.getCorrectIndex()).isZero();
    }

    // --- exercise types (ADR 0008) ---

    private static final StarterQuestion WORD_BANK_QUESTION = StarterQuestion.wordBank(TranslationDirection.RU_EN,
            "Я исправил баг.", "Past simple.", "Прошедшее время.", List.of("fix", "bugs"), "I fixed the bug.");

    private static final StarterQuestion TRANSCRIBE_GREEN = StarterQuestion.transcribe("The build is green.",
            "Green.", "Зелёный.");

    private static final StarterQuestion TRANSCRIBE_RED = StarterQuestion.transcribe("The build is red.",
            "Red.", "Красный.");

    private static final StarterQuestion MATCH_QUESTION = StarterQuestion.match("Match the pairs",
            "Сопоставьте пары", "Verbs.", "Глаголы.",
            new StarterContent.StarterPair("deploy", "развернуть"), new StarterContent.StarterPair("merge", "слить"));

    @Test
    void shouldInsertWordBankTranscribeAndMatchQuestionsOnceWithTheirFields() {
        FakeDb db = new FakeDb();
        List<StarterTopic> starter = List.of(new StarterTopic("english-it", "english", "English", "Английский",
                "Words", "Слова", List.of(WORD_BANK_QUESTION, TRANSCRIBE_GREEN, TRANSCRIBE_RED, MATCH_QUESTION)));
        ContentSeeder seeder = new ContentSeeder(courses, topics, questions, flashcards, CUSTOM_COURSES, starter,
                List.of());

        Result result = seeder.upsert();

        // Both TRANSCRIBE entries share the fixed prompt; the audio text tells them apart.
        assertThat(result.questionsInserted()).isEqualTo(4);
        List<Question> saved = db.questionsByTopic.get("english");
        assertThat(saved).extracting(Question::getType).containsExactly(QuestionType.WORD_BANK,
                QuestionType.TRANSCRIBE, QuestionType.TRANSCRIBE, QuestionType.MATCH);
        assertThat(saved.get(0).getBankWords()).extracting(BankWord::getWord)
                .containsExactly("I", "fixed", "the", "bug", "fix", "bugs");
        assertThat(saved.get(0).getAcceptedAnswers()).containsExactly("I fixed the bug.");
        assertThat(saved.get(1).getAudioText()).isEqualTo("The build is green.");
        assertThat(saved.get(2).getAudioText()).isEqualTo("The build is red.");
        assertThat(saved.get(3).getPairs()).hasSize(2);
        // Every new-type question gets a secret shuffle seed on insert; distinct seeds per question.
        assertThat(saved).extracting(Question::getShuffleSeed).doesNotContainNull().doesNotHaveDuplicates();
        Long seedBefore = saved.get(3).getShuffleSeed();

        Result second = seeder.upsert();
        assertThat(second.questionsInserted()).isZero();
        assertThat(second.russianFilled()).isZero();
        assertThat(db.questionsByTopic.get("english")).hasSize(4);
        assertThat(saved.get(3).getShuffleSeed()).isEqualTo(seedBefore);
    }

    @Test
    void shouldGiveEveryNewTypeStarterQuestionASeedAndOlderTypesNone() {
        Topic topic = new Topic("t", "T", "T");
        StarterContent.TOPICS.stream().flatMap(t -> t.questions().stream()).forEach(sq -> {
            Long seed = ContentSeeder.newQuestion(topic, sq).getShuffleSeed();
            if (sq.type() == QuestionType.WORD_BANK || sq.type() == QuestionType.TRANSCRIBE
                    || sq.type() == QuestionType.MATCH) {
                assertThat(seed).as("seed of %s", sq.prompt()).isNotNull();
            } else {
                assertThat(seed).as("seed of %s", sq.prompt()).isNull();
            }
        });
        for (StarterQuestion sq : List.of(WORD_BANK_QUESTION, TRANSCRIBE_GREEN, MATCH_QUESTION)) {
            assertThat(ContentSeeder.newQuestion(topic, sq).getShuffleSeed()).as(sq.prompt()).isNotNull();
        }
        assertThat(ContentSeeder.newQuestion(topic, KEYWORD_QUESTION).getShuffleSeed()).isNull();
    }

    @Test
    void shouldTreatAnExistingQuestionWithTheSamePromptButOtherAudioOrPairsAsDifferent() {
        Topic topic = new Topic("english", "English", "Words");
        Question choice = new Question(topic, StarterQuestion.TRANSCRIBE_PROMPT, 0, "E.", List.of("a"));
        Question green = ContentSeeder.newQuestion(topic, TRANSCRIBE_GREEN);
        Question otherPairs = Question.match(topic, "Match the pairs", null, "E.", null,
                List.of(new QuestionPair("deploy", "развернуть"), new QuestionPair("branch", "ветка")));

        assertThat(ContentSeeder.isSameQuestion(choice, TRANSCRIBE_GREEN)).isFalse();
        assertThat(ContentSeeder.isSameQuestion(green, TRANSCRIBE_GREEN)).isTrue();
        assertThat(ContentSeeder.isSameQuestion(green, TRANSCRIBE_RED)).isFalse();
        assertThat(ContentSeeder.isSameQuestion(otherPairs, MATCH_QUESTION)).isFalse();
        assertThat(ContentSeeder.isSameQuestion(ContentSeeder.newQuestion(topic, MATCH_QUESTION), MATCH_QUESTION))
                .isTrue();
    }
}
