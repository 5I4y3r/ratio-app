package com.project.ratio_app.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.requests.UserPostRequest;
import com.project.ratio_app.requests.UserPutRequest;
import com.project.ratio_app.responses.UserResponse;
import com.project.ratio_app.services.UserService;
import com.project.ratio_app.user.Role;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {
    @InjectMocks
    private UserController userController;
    @Mock
    private UserService userServiceMock;
    
    @Test
    @DisplayName("getUsers returns page of users when successful")
    void getUsers_ReturnsUserPage_WhenSuccessful(){
        List<UserResponse> content = List.of(new UserResponse(9L, "feitan", "genei@ryodan"),
            new UserResponse(3L, "frank", "gene@ryodan"), new UserResponse(8L, "pakunoda", "gene@ryodan"));
        PageRequest pageable = PageRequest.of(0, 10);
        Page<UserResponse> mockPage = new PageImpl<>(content, pageable, content.size());

        when(userServiceMock.getUsers(any(Pageable.class))).thenReturn(mockPage);

        ResponseEntity<Page<UserResponse>> response = userController.getUsers(pageable);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getContent())
            .hasSize(3)
            .extracting(UserResponse::getUsername)
            .contains("feitan", "frank", "pakunoda");
    }

    @Test
    @DisplayName("getUserById returns user response when successful")
    void getUserById_ReturnsUser_WhenSuccessful(){
        Long id = 44L;
        when(userServiceMock.getUserById(id)).thenReturn(
            new UserResponse(id, "kurapika", "hunta@kurta")
        );

        ResponseEntity<UserResponse> response = userController.getUserById(id);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(UserResponse::getId, UserResponse::getUsername)
            .containsExactly(id, "kurapika");
    }

    @Test
    @DisplayName("getUserById throws exception when user not found")
    void getUserById_ThrowsException_WhenUserNotFound(){
        Long id = 44L;

        when(userServiceMock.getUserById(id)).thenThrow(new ResourceNotFoundException("User with ID " + id + " not found"));

        Assertions.assertThatThrownBy(() -> userController.getUserById(id))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("User with ID " + id + " not found");
    }

    @Test
    @DisplayName("getUserByUsername returns user response when successful")
    void getUserByUsername_ReturnsUser_WhenSuccessful(){
        String username = "Ziggy";
        when(userServiceMock.getUserByUsername(username)).thenReturn(
            new UserResponse( 10L, "Ziggy", "star@dust")
        );

        ResponseEntity<UserResponse> response = userController.getUserByUsername(username);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(UserResponse::getUsername, UserResponse::getEmail)
            .containsExactly("Ziggy", "star@dust");
    }

    @Test
    @DisplayName("postUser returns user response when successful")
    void postUser_ReturnsUser_WhenSuccessful(){
        UserPostRequest userRequest = new UserPostRequest("kurapika", "kurta@hunter", "password");
        

        when(userServiceMock.postUser(any(UserPostRequest.class), any(Role.class))).thenReturn(
            new UserResponse(44L, userRequest.getUsername(), userRequest.getEmail())
        );

        ResponseEntity<UserResponse> response = userController.postUser(userRequest);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(response.getBody())
            .extracting(UserResponse::getUsername, UserResponse::getEmail, UserResponse::getId)
            .containsExactly(userRequest.getUsername(), userRequest.getEmail(), 44L);
    }

    @Test
    @DisplayName("postUser returns user response when successful")
    void postUAdmin_ReturnsUser_WhenSuccessful(){
        UserPostRequest userRequest = new UserPostRequest("kurapika", "kurta@hunter", "password");
        

        when(userServiceMock.postUser(any(UserPostRequest.class), any(Role.class))).thenReturn(
            new UserResponse(44L, userRequest.getUsername(), userRequest.getEmail())
        );

        ResponseEntity<UserResponse> response = userController.postAdmin(userRequest);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(response.getBody())
            .extracting(UserResponse::getUsername, UserResponse::getEmail, UserResponse::getId)
            .containsExactly(userRequest.getUsername(), userRequest.getEmail(), 44L);
    }

    @Test
    @DisplayName("deleteUserById returns no content response when successful")
    void deleteUserById_ReturnsNoContent_WhenSuccessful(){
        
        doNothing().when(userServiceMock).deleteUserById(any());

        ResponseEntity<Void> response = userController.deleteUserById(1L);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    @DisplayName("updateUserById returns user when successful")
    void updateUserById_ReturnsUser_WhenSuccessful(){
        Long id = 44L;
        UserPutRequest userRequest = new UserPutRequest("kurapika", "kurta@hunter", "newPassword");

        when(userServiceMock.updateUserById(eq(id), any(UserPutRequest.class))).thenReturn(
            new UserResponse(44L, userRequest.getUsername(), userRequest.getEmail())
        );
        
        ResponseEntity<UserResponse> response = userController.updateUserById(id, userRequest);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(UserResponse::getUsername, UserResponse::getEmail, UserResponse::getId)
            .containsExactly(userRequest.getUsername(), userRequest.getEmail(), id);
    }
}
