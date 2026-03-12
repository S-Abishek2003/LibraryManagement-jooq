package com.app.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.app.entity.BookCopy;

import jakarta.persistence.LockModeType;

public interface BookCopyRepository extends JpaRepository<BookCopy, UUID> {

    @Query("SELECT b.id FROM BookCopy b WHERE b.accessionNumber = :accessionNumber")
    boolean existsByAccessionNumber(String accessionNumber);

    Optional<BookCopy> findByAccessionNumber(String accessionNumber);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BookCopy b WHERE b.id = :id")
    Optional<BookCopy> lockBookCopy(UUID id);
}
