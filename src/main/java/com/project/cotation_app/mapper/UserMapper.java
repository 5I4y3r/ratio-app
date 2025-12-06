package com.project.cotation_app.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.project.cotation_app.model.User;
import com.project.cotation_app.requests.UserRequest;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toEntity(UserRequest request);
    
    @Mapping(target = "id", ignore = true)
    void updateEntity(@MappingTarget User user, UserRequest request);
}
