package com.project.ratio_app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.ratio_app.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
    
    Optional<User> findByUsername(String username);
}
