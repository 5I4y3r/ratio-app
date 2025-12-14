package com.project.ratio_app.mapper;

import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.project.ratio_app.model.User;
import com.project.ratio_app.requests.UserPostRequest;
import com.project.ratio_app.requests.UserPutRequest;
import com.project.ratio_app.responses.UserResponse;

@Mapper(componentModel = "spring"
)
public interface UserMapper {
    @Mapping(target = "id", ignore = true)
    User toEntity(UserPostRequest request);
    
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget User user, UserPutRequest request);

    UserResponse toResponse(User user);
}
