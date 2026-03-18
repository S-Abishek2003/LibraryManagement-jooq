package com.app.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import org.hibernate.annotations.DynamicUpdate;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "books",
        indexes = {
                @Index(name = "idx_books_library", columnList = "library_id"),
                @Index(name = "idx_books_isbn", columnList = "library_id,isbn")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@DynamicUpdate
public class Book extends BaseEntity {

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "library_id", nullable = false)
    @NotNull(message = "Library is required")
    private Library library;

    @Column(nullable = false, length = 500)
    @NotNull(message = "Title is required")
    @Size(max = 500)
    private String title;

    @Column(length = 20)
    @Size(max = 20)
    private String isbn;

    @Column(length = 500)
    @Size(max = 500)
    private String authors;

    @Column(length = 255)
    private String publisher;

    @Column(length = 50)
    private String edition;

    @Column(name = "edition_year")
    private Integer editionYear;

    @Column(length = 100)
    private String genre;

    @Column(length = 100)
    private String subject;

    @Column(length = 50)
    @Builder.Default
    private String language = "English";

    @Column(name = "classification_code", length = 50)
    private String classificationCode;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "cover_image_url", columnDefinition = "TEXT")
    private String coverImageUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ElementCollection
    @CollectionTable(name = "book_tags", joinColumns = @JoinColumn(name = "book_id"))
    @Column(name = "tag")
    private List<String> tags;

    @Column(name = "total_copies", nullable = false)
    @Builder.Default
    private Integer totalCopies = 0;

    @Column(name = "available_copies", nullable = false)
    @Builder.Default
    private Integer availableCopies = 0;

}