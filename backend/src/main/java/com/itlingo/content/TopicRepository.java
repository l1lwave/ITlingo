package com.itlingo.content;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicRepository extends JpaRepository<Topic, Long> {

    Optional<Topic> findBySlug(String slug);

    // No ORDER BY here on purpose: ContentService sorts every topic listing with one comparator
    // (ContentService.LEARNING_ORDER), so the order is defined in a single place.

    /** Topics that belong to the given course, unordered. */
    List<Topic> findByCourseSlug(String courseSlug);

    /** Shared programming topics (no course), unordered. */
    List<Topic> findByCourseIsNull();
}
