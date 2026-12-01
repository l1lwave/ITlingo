package com.itlingo.content;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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

    protected Topic() {
    }

    public Topic(String slug, String title, String description) {
        this(slug, title, description, null, null);
    }

    public Topic(String slug, String title, String description, String titleRu, String descriptionRu) {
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
}
