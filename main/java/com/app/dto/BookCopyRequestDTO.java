package com.app.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class BookCopyRequestDTO {

    @NotNull(message = "LibraryId is required")
    private UUID libraryId;

    @NotNull(message = "BookId is required")
    private UUID bookId;

    @Positive(message = "Number of copies must be greater than 0")
    private int numberOfCopies;
}
