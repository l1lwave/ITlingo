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

@Entity
@Table(name = "topics")
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "title_ru", length = 150)
    private String titleRu;

    @Column(name = "description_ru", length = 500)
    private String descriptionRu;

    // Nullable: a topic without a course is a shared programming topic (ADR 0005). Added to existing
    // databases as a nullable column by ddl-auto: update, so old rows stay valid.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course course;

    protected Topic() {
    }

    public Topic(String slug, String title, String description) {
        this(slug, title, description, null, null);
    }

    public Topic(String slug, String title, String description, String titleRu, String descriptionRu) {
        this(slug, title, description, titleRu, descriptionRu, null);
    }

    public Topic(String slug, String title, String description, String titleRu, String descriptionRu,
                 Course course) {
        this.course = course;
        this.slug = slug;
        this.title = title;
        this.description = description;
        this.titleRu = titleRu;
        this.descriptionRu = descriptionRu;
    }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getTitleRu() { return titleRu; }
    public String getDescriptionRu() { return descriptionRu; }
    /** The course, or null for a shared programming topic. Lazy: use inside a transaction. */
    public Course getCourse() { return course; }

    public String title(Lang lang) {
        return lang.pick(title, titleRu);
    }

    public String description(Lang lang) {
        return lang.pick(description, descriptionRu);
    }

    /**
     * Sets the Russian fields that are still null; existing values are never overwritten.
     *
     * @return the number of fields that were filled
     */
    int fillMissingRussian(String newTitleRu, String newDescriptionRu) {
        int filled = 0;
        if (titleRu == null && newTitleRu != null) {
            titleRu = newTitleRu;
            filled++;
        }
        if (descriptionRu == null && newDescriptionRu != null) {
            descriptionRu = newDescriptionRu;
            filled++;
        }
        return filled;
    }

    /**
     * Links the topic to a course only if it has none yet; an existing link is never changed.
     *
     * @return true if the link was set
     */
    boolean linkCourseIfMissing(Course newCourse) {
        if (course == null && newCourse != null) {
            course = newCourse;
            return true;
        }
        return false;
    }
}
