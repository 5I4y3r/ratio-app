package com.project.ratio_app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.ratio_app.model.RatioChecker;
import com.project.ratio_app.model.User;
import com.project.ratio_app.responses.RatioCheckerResponse;

@Repository
public interface RatioCheckerRepository extends JpaRepository <RatioChecker, Long> {
    List<RatioChecker> findAllByUser(User user);
    
    
    Optional <RatioChecker> findByIdAndUser(Long id, User user);

    @Query("""
        select new com.project.ratio_app.responses.RatioCheckerResponse(
            rc.id,
            cn.id, cn.name, rc.minorUnitAmount1,
            cd.id, cd.name, rc.minorUnitAmount2,
            u.id, u.username, u.email, rc.lastMessageMoment, rc.cooldownMinutes
        )
        from RatioChecker rc
        join rc.currencyNumerator cn
        join rc.currencyDenominator cd
        join rc.user u
    """)
    Page<RatioCheckerResponse> findAllAsResponse(Pageable pageable);

    @Query("""
    select new com.project.ratio_app.responses.RatioCheckerResponse(
        rc.id,
        cn.id, cn.name, rc.minorUnitAmount1,
        cd.id, cd.name, rc.minorUnitAmount2,
        u.id, u.username, u.email, rc.lastMessageMoment, rc.cooldownMinutes
    )
    from RatioChecker rc
    join rc.currencyNumerator cn
    join rc.currencyDenominator cd
    join rc.user u
    where u = :user
    """)
    List<RatioCheckerResponse> findAllByUserAsResponse(@Param("user") User user);

    @Query("""
        select rc
        from RatioChecker rc
        where rc.currencyNumerator.id in :currencyIds
        or rc.currencyDenominator.id in :currencyIds
    """)
    List<RatioChecker> findAllByCurrencyIds(List<Long> currencyIds);
}
