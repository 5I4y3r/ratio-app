package com.project.ratio_app.model;

import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Data;

@Entity
@Table(name = "ratio_digests")
@Data
@Builder
public class RatioDigest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "base_currency_name", nullable = false)
    private String baseCurrencyName;

    @Column(nullable = false)
    @Positive
    Long unitAmount;

    @ElementCollection
    @CollectionTable(
        name = "ratio_digest_targets",
        joinColumns = @JoinColumn(name = "ratio_digest_id")
    )
    @Column(name = "currency_name", nullable = false)
    private Set<String> targetCurrencyNames;

    @ElementCollection
    @CollectionTable(
        name = "ratio_digest_minutes",
        joinColumns = @JoinColumn(name = "ratio_digest_id")
    )
    @Column(name = "minute_of_day", nullable = false)
    
    private Set<@Min(0) @Max(1435) Integer> minutesOfDay;

    @Column(name = "timezone", nullable = false)
    private String timeZone;

    @Column(name = "alias")
    private String alias;
}
