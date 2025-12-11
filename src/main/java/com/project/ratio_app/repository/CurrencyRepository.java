package com.project.ratio_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.ratio_app.model.Currency;

@Repository
public interface CurrencyRepository extends JpaRepository<Currency, Long>{
    boolean existsByName(String name);
}
