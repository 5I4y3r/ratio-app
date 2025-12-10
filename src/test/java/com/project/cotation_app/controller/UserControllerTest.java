package com.project.cotation_app.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.project.cotation_app.exceptions.ResourceNotFoundException;
import com.project.cotation_app.model.User;
import com.project.cotation_app.requests.UserRequest;
import com.project.cotation_app.services.UserService;
import com.project.cotation_app.util.UserCreator;

@ExtendWith(SpringExtension.class)
public class UserControllerTest {
    @InjectMocks
    private UserController userController;
    @Mock
    private UserService userServiceMock;
    
    
    private Page<User> buildMockUserPage(){
        List<User> content = List.of(UserCreator.createValidUser("feitan", "genei@ryodan", 1L), 
            UserCreator.createValidUser("finks", "geney@ryodan", 2L));

        PageRequest pageable = PageRequest.of(0, 10);
        return new PageImpl<>(content, pageable, content.size());
    }

    @Test
    @DisplayName("getUsers returns page of users when successful")
    void getUsers_ReturnsUserPageWithList_WhenSuccessful(){
        Page<User> mockPage = buildMockUserPage();
        when(userServiceMock.getUsers(any(Pageable.class))).thenReturn(mockPage);
        Pageable pageable = PageRequest.of(0, 10);

        ResponseEntity<Page<User>> response = userController.getUsers(pageable);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getContent())
            .hasSize(2)
            .extracting(User::getUsername)
            .contains("feitan", "finks");
    }

    @Test
    @DisplayName("getUserById returns user response when successful")
    void getUsersById_ReturnsUser_WhenSuccessful(){
        Long id = 44L;
        when(userServiceMock.getUserById(id)).thenReturn(
            UserCreator.createValidUser("kurapika", "hunta@kurta", id)
        );

        ResponseEntity<User> response = userController.getUserById(id);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(User::getId, User::getUsername)
            .containsExactly(id, "kurapika");
    }

    @Test
    @DisplayName("getUserById returns user response when successful")
    void getUsersById_ThrowsException_WhenUserNotFound(){
        Long id = 44L;

        when(userServiceMock.getUserById(id)).thenThrow(new ResourceNotFoundException("User with ID " + id + " not found"));

        Assertions.assertThatThrownBy(() -> userController.getUserById(id))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("User with ID " + id + " not found");
    }

    @Test
    @DisplayName("postUser returns user response when successful")
    void postUser_ReturnsUser_WhenSuccessful(){
        UserRequest userRequest = new UserRequest();
        userRequest.setUsername("kurapika");
        userRequest.setEmail("kurta@hunter");

        when(userServiceMock.postUser(any(UserRequest.class))).thenReturn(
            UserCreator.createValidUser(userRequest.getUsername(), userRequest.getEmail(), 44L)
        );

        ResponseEntity<User> response = userController.postUser(userRequest);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(response.getBody())
            .extracting(User::getUsername, User::getEmail, User::getId)
            .containsExactly(userRequest.getUsername(), userRequest.getEmail(), 44L);
    }

    @Test
    @DisplayName("deleteUserById returns no content when successful")
    void deleteUserById_ReturnsUser_WhenSuccessful(){
        
        doNothing().when(userServiceMock).deleteUserById(any());

        ResponseEntity<Void> response = userController.deleteUserById(1L);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    @DisplayName("updateUserById returns user when successful")
    void updateUserById_ReturnsUser_WhenSuccessful(){
        Long id = 44L;
        UserRequest userRequest = new UserRequest();
        userRequest.setUsername("kurapika");
        userRequest.setEmail("kurta@hunter");

        when(userServiceMock.updateUserById(eq(id), any(UserRequest.class))).thenReturn(
            UserCreator.createValidUser(userRequest.getUsername(), userRequest.getEmail(), id));
        
        ResponseEntity<User> response = userController.updateUserById(id, userRequest);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(User::getUsername, User::getEmail, User::getId)
            .containsExactly(userRequest.getUsername(), userRequest.getEmail(), id);
    }

    @Test
    @DisplayName("updateUserById throws ResourceNotFoundException when user does not exist")
    void updateUserById_ThrowsException_WhenUserNotFound() {
        Long id = 44L;
        UserRequest userRequest = new UserRequest();
        userRequest.setUsername("kurapika");
        userRequest.setEmail("kurta@hunter");

        when(userServiceMock.updateUserById(eq(id), any(UserRequest.class)))
            .thenThrow(new ResourceNotFoundException("User with ID " + id + " not found"));

        Assertions.assertThatThrownBy(() -> userController.updateUserById(id, userRequest))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("User with ID " + id + " not found");
    }
}
