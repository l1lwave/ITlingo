package com.itlingo.content;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * An IT English word card (ADR 0006). {@code term} and {@code example} are always English; only the
 * meaning is localized ({@link #meaning(Lang)} falls back to English).
 */
@Entity
@Table(name = "flashcards")
public class Flashcard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, length = 200)
    private String term;

    @Column(nullable = false, length = 500)
    private String meaning;

    @Column(name = "meaning_ru", length = 500)
    private String meaningRu;

    @Column(nullable = false, length = 500)
    private String example;

    // Order inside the course: the index in StarterFlashcards.CARDS, set by ContentSeeder. Nullable so cards
    // that are not starter content can exist without a place (they are listed last).
    @Column(name = "position")
    private Integer position;

    protected Flashcard() {
    }

    public Flashcard(String slug, Course course, String term, String meaning, String meaningRu, String example,
                     Integer position) {
        this.slug = slug;
        this.course = course;
        this.term = term;
        this.meaning = meaning;
        this.meaningRu = meaningRu;
        this.example = example;
        this.position = position;
    }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    /** Lazy: use inside a transaction. */
    public Course getCourse() { return course; }
    public String getTerm() { return term; }
    public String getMeaning() { return meaning; }
    public String getMeaningRu() { return meaningRu; }
    public String getExample() { return example; }
    public Integer getPosition() { return position; }

    public String meaning(Lang lang) {
        return lang.pick(meaning, meaningRu);
    }

    /**
     * Sets the Russian meaning if it is still null; an existing value is never overwritten.
     *
     * @return the number of fields that were filled (0 or 1)
     */
    int fillMissingRussian(String newMeaningRu) {
        if (meaningRu == null && newMeaningRu != null) {
            meaningRu = newMeaningRu;
            return 1;
        }
        return 0;
    }

    /**
     * Sets the position when it is null or differs (ordering metadata, not text).
     *
     * @return true if the position changed
     */
    boolean updatePosition(int newPosition) {
        if (position != null && position == newPosition) {
            return false;
        }
        position = newPosition;
        return true;
    }
}
