package com.app.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.app.entity.Circulation;

public interface CirculationRepository extends JpaRepository<Circulation, UUID>,CirculationRepositoryCustom  {

    boolean existsByBookCopyIdAndReturnedAtIsNull(UUID bookCopyId);

    @Query("""
           SELECT c FROM Circulation c
           WHERE (:email IS NULL OR c.user.email = :email)
             AND (:keyword IS NULL 
                OR LOWER(c.bookCopy.book.title) 
                LIKE LOWER(CONCAT('%', :keyword, '%')))
           """)
    List<Circulation> searchMyCirculation(String email, String keyword);

    List<Circulation> findByUser_Email(
            String email  	
    );
    

}