package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.protobuf.Descriptors.FieldDescriptor;
import com.google.protobuf.Message;
import com.itlingo.content.ContentService.CourseView;
import com.itlingo.content.ContentService.FlashcardView;
import com.itlingo.content.ContentService.QuestionView;
import com.itlingo.content.ContentService.TopicView;
import com.itlingo.content.proto.ItlingoProto;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Round trip of every content message (ADR 0011): view -> message -> bytes -> parsed message, then the
 * parsed message is compared field by field with the JSON that Jackson writes for the same view. This
 * proves both formats carry the same fields and values. No database or Spring context is needed.
 */
class ContentProtoMapperTest {

    private final ObjectMapper json = new ObjectMapper();

    @Test
    void shouldRoundTripCoursesWithTheSameFieldsAsJson() throws Exception {
        List<CourseView> views = List.of(
                new CourseView("java", "Java", CourseKind.PROGRAMMING),
                new CourseView("english", "Английский для IT", CourseKind.LANGUAGE));

        ItlingoProto.CourseList parsed = ItlingoProto.CourseList.parseFrom(
                ContentProtoMapper.courses(views).toByteArray());

        assertListSameAsJson(parsed.getItemsList(), views);
        assertThat(parsed.getItems(1).getKind()).isEqualTo("LANGUAGE");
    }

    @Test
    void shouldRoundTripTopicsWithTheSameFieldsAsJson() throws Exception {
        List<TopicView> views = List.of(
                new TopicView("java-basics", "Основы Java", "Ключевые концепции"),
                new TopicView("oop", "OOP", ""));

        ItlingoProto.TopicList parsed = ItlingoProto.TopicList.parseFrom(
                ContentProtoMapper.topics(views).toByteArray());

        assertListSameAsJson(parsed.getItemsList(), views);
    }

    @Test
    void shouldRoundTripEveryQuestionTypeWithTheSameFieldsAsJson() throws Exception {
        List<QuestionView> views = List.of(
                new QuestionView(7L, "Which keyword?", List.of("static", "final")),
                new QuestionView(8L, "Я исправил баг.", List.of(), QuestionType.TRANSLATE,
                        TranslationDirection.RU_EN, null),
                new QuestionView(9L, "What is blocked?", List.of("Build", "Nothing"), QuestionType.LISTEN,
                        null, "The build is blocked."),
                new QuestionView(10L, "Собери фразу", List.of(), QuestionType.WORD_BANK,
                        TranslationDirection.EN_RU, null, List.of("I", "fixed", "the", "bug", "cat"),
                        List.of(), List.of()),
                new QuestionView(11L, "Type what you hear", List.of(), QuestionType.TRANSCRIBE, null,
                        "Deploy on Friday"),
                new QuestionView(12L, "Match", List.of(), QuestionType.MATCH, null, null, List.of(),
                        List.of("bug", "build"), List.of("сборка", "ошибка")),
                // A row without a type: JSON sends null, Protobuf leaves the optional field unset.
                new QuestionView(4_000_000_000L, "Legacy", List.of("a", "b"), null, null, null));

        ItlingoProto.QuestionList parsed = ItlingoProto.QuestionList.parseFrom(
                ContentProtoMapper.questions(views).toByteArray());

        assertListSameAsJson(parsed.getItemsList(), views);
        assertThat(parsed.getItems(6).hasType()).isFalse();
        assertThat(parsed.getItems(6).getId()).isEqualTo(4_000_000_000L);
        assertThat(parsed.getItems(1).hasAudioText()).isFalse();
        assertThat(parsed.getItems(2).getAudioText()).isEqualTo("The build is blocked.");
    }

    @Test
    void shouldRoundTripFlashcardsWithTheSameFieldsAsJson() throws Exception {
        List<FlashcardView> views = List.of(
                new FlashcardView("deploy", "deploy", "развернуть", "We deploy on Fridays."));

        ItlingoProto.FlashcardList parsed = ItlingoProto.FlashcardList.parseFrom(
                ContentProtoMapper.flashcards(views).toByteArray());

        assertListSameAsJson(parsed.getItemsList(), views);
    }

    @Test
    void shouldEncodeEmptyListsAsEmptyMessages() throws Exception {
        assertThat(ItlingoProto.QuestionList.parseFrom(ContentProtoMapper.questions(List.of()).toByteArray())
                .getItemsCount()).isZero();
        assertThat(ContentProtoMapper.topics(List.of()).toByteArray()).isEmpty();
    }

    @Test
    void shouldRoundTripTheGlossaryMap() throws Exception {
        ItlingoProto.Glossary glossary = ItlingoProto.Glossary.newBuilder()
                .putEntries("deploy", "развернуть")
                .putEntries("constructor", "конструктор")
                .build();

        ItlingoProto.Glossary parsed = ItlingoProto.Glossary.parseFrom(glossary.toByteArray());

        assertThat(parsed.getEntriesMap()).containsEntry("deploy", "развернуть")
                .containsEntry("constructor", "конструктор").hasSize(2);
    }

    private void assertListSameAsJson(List<? extends Message> messages, List<?> views) {
        assertThat(messages).hasSameSizeAs(views);
        for (int i = 0; i < views.size(); i++) {
            assertSameAsJson(messages.get(i), json.valueToTree(views.get(i)));
        }
    }

    // Same field names (JSON names of the message fields) and the same values; an unset optional field
    // corresponds to JSON null.
    private static void assertSameAsJson(Message message, JsonNode node) {
        Set<String> jsonNames = new HashSet<>();
        node.fieldNames().forEachRemaining(jsonNames::add);
        Set<String> protoNames = new HashSet<>();
        for (FieldDescriptor field : message.getDescriptorForType().getFields()) {
            protoNames.add(field.getJsonName());
            JsonNode value = node.get(field.getJsonName());
            assertThat(value).as(field.getJsonName()).isNotNull();
            if (field.isRepeated()) {
                List<String> expected = new ArrayList<>();
                for (Iterator<JsonNode> it = value.elements(); it.hasNext(); ) {
                    expected.add(it.next().asText());
                }
                assertThat(message.getField(field)).as(field.getJsonName()).isEqualTo(expected);
            } else if (field.hasPresence() && !message.hasField(field)) {
                assertThat(value.isNull()).as(field.getJsonName() + " is null in JSON").isTrue();
            } else if (field.getJavaType() == FieldDescriptor.JavaType.LONG) {
                assertThat(message.getField(field)).as(field.getJsonName()).isEqualTo(value.asLong());
            } else {
                assertThat(message.getField(field)).as(field.getJsonName()).isEqualTo(value.asText());
            }
        }
        assertThat(protoNames).as("message fields equal JSON fields").isEqualTo(jsonNames);
    }
}
