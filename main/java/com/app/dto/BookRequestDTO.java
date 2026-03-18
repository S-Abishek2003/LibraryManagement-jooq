package com.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class BookRequestDTO {

    @NotBlank(message = "Title is required")
    private String title;

    private String isbn;
    private String authors;
    private String publisher;
    private String edition;

    @Positive(message = "Edition year must be positive")
    private Integer editionYear;

    private String genre;
    private String subject;
    private String language;
    private String classificationCode;

    @Positive(message = "Price must be positive")
    private BigDecimal price;

    private String coverImageUrl;
    private String description;
    private List<String> tags;

    @NotNull(message = "Total copies required")
    @Positive(message = "Total copies must be greater than 0")
    private Integer totalCopies;
}