package com.project.ratio_app.repository;


import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.ratio_app.model.RatioDigest;
import com.project.ratio_app.model.User;

@Repository
public interface RatioDigestRepository extends JpaRepository <RatioDigest, Long>{

    @EntityGraph(attributePaths = {
        "user",
        "targetCurrencies",
        "minutesOfDay"
    })
    Page<RatioDigest> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {
        "user",
        "targetCurrencies",
        "minutesOfDay"
    })
    Page <RatioDigest> findAllByUser_Id(Long userId, Pageable pageable);

    Optional<RatioDigest> findByIdAndUser(Long id, User user);
}
