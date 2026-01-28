package com.project.ratio_app.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "ratio_digest_execution",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"digest_id", "minute_of_day"}
    ),
    indexes = {
        @Index(name = "idx_digest_execution_minute", columnList = "minute_of_day"),
        @Index(name = "idx_digest_execution_last_sent", columnList = "last_sent_at")
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RatioDigestExecution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "digest_id")
    private RatioDigest digest;

    @Min(0)
    @Max(1435)
    @Column(name = "minute_of_day", nullable = false)
    private int minuteOfDay;

    @Column(name = "last_sent_at")
    private Instant lastSentAt;

    public boolean wasExecutedToday(ZonedDateTime nowLocal) {
        if (lastSentAt == null) {
            return false;
        }

        LocalDate lastDate = lastSentAt.atZone(nowLocal.getZone()).toLocalDate();

        return lastDate.equals(nowLocal.toLocalDate());
    }
}
