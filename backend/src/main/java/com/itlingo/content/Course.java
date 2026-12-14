package com.itlingo.content;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A course groups topics: a programming language or English for IT (ADR 0005). */
@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "title_ru", length = 150)
    private String titleRu;

    // Plain VARCHAR through a converter, not @Enumerated, which gives a native MySQL ENUM that ddl-auto update
    // never alters (see EnumNameConverter, F5).
    @Convert(converter = CourseKindConverter.class)
    @Column(nullable = false, length = 20)
    private CourseKind kind;

    @Column(nullable = false)
    private int position;

    protected Course() {
    }

    public Course(String slug, String title, String titleRu, CourseKind kind, int position) {
        this.slug = slug;
        this.title = title;
        this.titleRu = titleRu;
        this.kind = kind;
        this.position = position;
    }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public String getTitle() { return title; }
    public String getTitleRu() { return titleRu; }
    public CourseKind getKind() { return kind; }
    public int getPosition() { return position; }

    public String title(Lang lang) {
        return lang.pick(title, titleRu);
    }

    /**
     * Sets the Russian title if it is still null; an existing value is never overwritten.
     *
     * @return the number of fields that were filled (0 or 1)
     */
    int fillMissingRussian(String newTitleRu) {
        if (titleRu == null && newTitleRu != null) {
            titleRu = newTitleRu;
            return 1;
        }
        return 0;
    }
}
