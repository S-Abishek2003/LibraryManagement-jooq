package com.app.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.app.entity.User;

public interface UserRepository extends JpaRepository<User, UUID> {

	 Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email); 
}
