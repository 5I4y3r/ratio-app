package com.project.ratio_app.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.ratio_app.model.RatioDigest;
import com.project.ratio_app.model.RatioDigestExecution;

@Repository
public interface RatioDigestExecutionRepository extends JpaRepository <RatioDigestExecution, Long>{
    @Query("""
    select e
    from RatioDigestExecution e
    join fetch e.digest d
    where e.minuteOfDay = :minute
      and (e.lastSentAt is null or e.lastSentAt < :cutoff)
    """)
    List<RatioDigestExecution> findExecutionsToRun(
        @Param("minute") int minuteOfDay,
        @Param("cutoff") Instant cutoff
    );

    Optional<RatioDigestExecution> findByDigestAndMinuteOfDay(RatioDigest ratioDigest, int minuteOfDay);
}
