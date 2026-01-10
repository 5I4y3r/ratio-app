package com.project.ratio_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.ratio_app.model.RatioDigest;

@Repository
public interface RatioDigestRepository extends JpaRepository <RatioDigest, Long>{
}
