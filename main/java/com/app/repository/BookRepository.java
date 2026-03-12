package com.app.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.app.entity.Book;

public interface BookRepository extends JpaRepository<Book, UUID> {

  
    Page<Book> findByLibraryIdAndTitleContainingIgnoreCase(
            UUID libraryId,
            String title,
            Pageable pageable
    );

   
    Optional<Book> findByIdAndLibraryId(
            UUID id,
            UUID libraryId
    );

    
    Optional<Book> findByLibraryIdAndIsbn(
            UUID libraryId,
            String isbn
    );
    

   
    Page<Book> findByLibrary_Id(UUID libraryId, Pageable pageable);

    Page<Book> findByLibrary_IdAndTitleContainingIgnoreCase(
            UUID libraryId,
            String title,
            Pageable pageable
    );
}