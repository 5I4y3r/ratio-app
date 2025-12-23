package com.project.ratio_app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.ratio_app.model.RatioChecker;
import com.project.ratio_app.model.User;

@Repository
public interface RatioCheckerRepository extends JpaRepository <RatioChecker, Long> {
    List<RatioChecker> findAllByUser(User user);
    Optional <RatioChecker> findByIdAndUser(Long id, User user);
}
