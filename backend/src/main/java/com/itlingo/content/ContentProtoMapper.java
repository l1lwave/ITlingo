package com.itlingo.content;

import com.itlingo.content.ContentService.CourseView;
import com.itlingo.content.ContentService.FlashcardView;
import com.itlingo.content.ContentService.QuestionView;
import com.itlingo.content.ContentService.TopicView;
import com.itlingo.content.proto.ItlingoProto;
import java.util.List;

/**
 * Maps the content views to the Protobuf messages of {@code proto/itlingo.proto} (ADR 0011). Every field of
 * the JSON view is carried over: enums as their constant names (as Jackson writes them), nullable values
 * as unset optional fields (JSON null), lists as repeated fields. Protobuf does not accept null for plain
 * string fields, so a null string there becomes the empty string.
 */
final class ContentProtoMapper {

    private ContentProtoMapper() {
    }

    static ItlingoProto.CourseList courses(List<CourseView> views) {
        ItlingoProto.CourseList.Builder list = ItlingoProto.CourseList.newBuilder();
        for (CourseView view : views) {
            list.addItems(ItlingoProto.Course.newBuilder()
                    .setSlug(text(view.slug()))
                    .setTitle(text(view.title()))
                    .setKind(view.kind() == null ? "" : view.kind().name()));
        }
        return list.build();
    }

    static ItlingoProto.TopicList topics(List<TopicView> views) {
        ItlingoProto.TopicList.Builder list = ItlingoProto.TopicList.newBuilder();
        for (TopicView view : views) {
            list.addItems(ItlingoProto.Topic.newBuilder()
                    .setSlug(text(view.slug()))
                    .setTitle(text(view.title()))
                    .setDescription(text(view.description())));
        }
        return list.build();
    }

    static ItlingoProto.QuestionList questions(List<QuestionView> views) {
        ItlingoProto.QuestionList.Builder list = ItlingoProto.QuestionList.newBuilder();
        for (QuestionView view : views) {
            ItlingoProto.Question.Builder question = ItlingoProto.Question.newBuilder()
                    .setId(view.id())
                    .setPrompt(text(view.prompt()))
                    .addAllOptions(strings(view.options()))
                    .addAllBank(strings(view.bank()))
                    .addAllLeft(strings(view.left()))
                    .addAllRight(strings(view.right()));
            // Optional fields stay unset for null, which the client reads as null like the JSON value.
            if (view.type() != null) {
                question.setType(view.type().name());
            }
            if (view.direction() != null) {
                question.setDirection(view.direction().name());
            }
            if (view.audioText() != null) {
                question.setAudioText(view.audioText());
            }
            list.addItems(question);
        }
        return list.build();
    }

    static ItlingoProto.FlashcardList flashcards(List<FlashcardView> views) {
        ItlingoProto.FlashcardList.Builder list = ItlingoProto.FlashcardList.newBuilder();
        for (FlashcardView view : views) {
            list.addItems(ItlingoProto.Flashcard.newBuilder()
                    .setSlug(text(view.slug()))
                    .setTerm(text(view.term()))
                    .setMeaning(text(view.meaning()))
                    .setExample(text(view.example())));
        }
        return list.build();
    }

    private static String text(String value) {
        return value == null ? "" : value;
    }

    // A null list is sent as an empty repeated field (the views use empty lists, never null).
    private static List<String> strings(List<String> values) {
        return values == null ? List.of() : values.stream().map(ContentProtoMapper::text).toList();
    }
}
