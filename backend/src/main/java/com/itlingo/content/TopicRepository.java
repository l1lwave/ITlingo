package com.itlingo.content;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicRepository extends JpaRepository<Topic, Long> {

    Optional<Topic> findBySlug(String slug);

    /** All topics ordered by English title. */
    List<Topic> findAllByOrderByTitleAsc();

    /** Topics that belong to the given course, ordered by English title. */
    List<Topic> findByCourseSlugOrderByTitleAsc(String courseSlug);

    /** Shared programming topics (no course), ordered by English title. */
    List<Topic> findByCourseIsNullOrderByTitleAsc();
}
