package com.project.ratio_app.model;

import java.time.Duration;
import java.time.Instant;

import org.hibernate.annotations.Check;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.project.ratio_app.ratioChecker.TriggerCondition;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ratio_checkers")
@Check(constraints = "currency_numerator_id <> currency_denominator_id")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RatioChecker {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "currency_numerator_id", nullable = false)
    private Currency currencyNumerator;

    @Column(nullable = false)
    @Positive
    Long minorUnitAmount1;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "currency_denominator_id", nullable = false)
    private Currency currencyDenominator;

    @Column(nullable = false)
    @Positive
    Long minorUnitAmount2;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TriggerCondition triggerCondition;

    @Column(nullable = true)
    String name;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = true)
    private Instant lastMessageMoment;

    @Column(nullable = false, updatable = true)
    private Long cooldownMinutes;
}
