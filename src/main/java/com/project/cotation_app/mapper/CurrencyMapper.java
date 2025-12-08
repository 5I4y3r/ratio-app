package com.project.cotation_app.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.project.cotation_app.model.Currency;
import com.project.cotation_app.requests.CurrencyRequest;

@Mapper(componentModel = "spring")
public interface CurrencyMapper {
    Currency toEntity(CurrencyRequest request);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "lastUpdated", ignore = true)
    void updateEntity(@MappingTarget Currency currency, CurrencyRequest request);
}
