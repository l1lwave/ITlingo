package com.itlingo.content;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FlashcardRepository extends JpaRepository<Flashcard, Long> {

    Optional<Flashcard> findBySlug(String slug);

    /** Cards of one course, unordered: ContentService sorts them with one comparator. */
    List<Flashcard> findByCourseSlug(String courseSlug);
}
