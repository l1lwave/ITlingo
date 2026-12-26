package com.itlingo.content;

/** The id of a question with the slug of its topic: a projection that loads no {@link Question} entity. */
record TopicQuestionId(String topicSlug, Long questionId) {
}
