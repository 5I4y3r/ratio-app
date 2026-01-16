package com.project.ratio_app.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@AllArgsConstructor
public class UserResponse {

    private Long id;

    private String username;

    private String email;
}
