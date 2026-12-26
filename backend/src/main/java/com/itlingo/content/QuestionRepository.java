package com.itlingo.content;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByTopicSlugOrderByIdAsc(String slug);

    @Query("select q.id from Question q")
    List<Long> findAllIds();

    /** Every question id with its topic slug, ids ascending, in one query and without loading entities. */
    @Query("select new com.itlingo.content.TopicQuestionId(q.topic.slug, q.id) from Question q order by q.id")
    List<TopicQuestionId> findAllTopicQuestionIds();

    /** {@code slugs} must not be empty. */
    @Query("select q.id from Question q where q.topic.slug in :slugs")
    List<Long> findIdsByTopicSlugIn(@Param("slugs") Collection<String> slugs);

    /** Questions with their topic loaded in the same query, so reading the topic slug needs no extra query. */
    @Query("select q from Question q join fetch q.topic where q.id in :ids")
    List<Question> findWithTopicByIdIn(@Param("ids") Collection<Long> ids);
}
