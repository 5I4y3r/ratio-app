package com.project.cotation_app.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Builder;

@Entity
@Table(name = "currencies")
public class Currency {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false, name = "cotation_per_satoshi")
    private Long cotationPerSatoshi;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime lastUpdated;

    protected Currency(){};

    @Builder
    public Currency(String name, Long cotationPerSatoshi){
        this.name = name;
        this.cotationPerSatoshi = cotationPerSatoshi;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCotationPerSatoshi() {
        return cotationPerSatoshi;
    }

    public void setCotationPerSatoshi(Long cotationPerSatoshi) {
        this.cotationPerSatoshi = cotationPerSatoshi;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    @Override
    public String toString() {
        return "Currency [id=" + id + ", name=" + name + ", cotationPerSatoshi=" + cotationPerSatoshi + ", lastUpdated="
                + lastUpdated + "]";
    };

}
