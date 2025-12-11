package com.project.cotation_app.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.project.cotation_app.exceptions.ResourceAlreadyExistsException;
import com.project.cotation_app.exceptions.ResourceNotFoundException;
import com.project.cotation_app.mapper.UserMapper;
import com.project.cotation_app.model.User;
import com.project.cotation_app.repository.UserRepository;
import com.project.cotation_app.requests.UserRequest;
import com.project.cotation_app.util.UserCreator;

@ExtendWith(SpringExtension.class)
public class UserServiceTest {
    
    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepositoryMock;

    @Mock
    private UserMapper userMapperMock;
    

    @Test
    @DisplayName("getUsers returns page of users when successful")
    void getUsers_ReturnUserPage_WhenSuccessful() {
        Page <User> mockPage = UserCreator.buildMockUserPage();

        when(userRepositoryMock.findAll(any(Pageable.class))).thenReturn(
            mockPage
        );
        Pageable pageable = PageRequest.of(0, 10);

        Page <User> result = userService.getUsers(pageable);

        Assertions.assertThat(result.toList())
            .isNotEmpty()
            .hasSize(3)
            .extracting(User::getUsername)
            .contains("feitan", "finks", "machi");
    }

    @Test
    @DisplayName("getUserById returns User when successful")
    void getUserById_ReturnsUser_WhenSuccessful() {
        Long id = 44L;
        when(userRepositoryMock.findById(id)).thenReturn(
            Optional.of(UserCreator.createValidUser("hisoka", "joker@ryodan", id))
        );

        User user = userService.getUserById(id);

        Assertions.assertThat(user)
            .extracting(User::getUsername, User::getEmail, User::getId)
            .containsExactly("hisoka", "joker@ryodan", 44L);
    }

    @Test
    @DisplayName("getUserById throws ResourceNotFoundException when user not found")
    void getUserById_ThrowsException_WhenNotFound() {
        Long id = 44L;
        when(userRepositoryMock.findById(id)).thenReturn(
            Optional.empty()
        );

        Assertions.assertThatThrownBy(() -> userService.getUserById(id))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("User with ID " + id + " not found");
    }


    @Test
    @DisplayName("deleteUserById returns void when successful")
    void deleteUserById_doesNothing_WhenSuccessful(){
        
        when(userRepositoryMock.existsById(any(Long.class))).thenReturn(true);
        doNothing().when(userRepositoryMock).deleteById(any(Long.class));


        Assertions.assertThatCode(() -> userService.deleteUserById(1L))
          .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("deleteUserById throws ResourceNotFoundException when user not found")
    void deleteUserById_ThrowsException_WhenUserNotFound(){
        Long id = 1L;
        when(userRepositoryMock.existsById(any(Long.class))).thenReturn(false);

        Assertions.assertThatThrownBy(() -> userService.deleteUserById(id))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("User with ID " + id + " not found");
    }

    @Test
    @DisplayName("testValidateUserForRegistration returns void when successful")
    void testValidateUserForRegistration_DoesNothing_WhenSuccessful() {
        when(userRepositoryMock.existsByUsername(any(String.class))).thenReturn(false);
        when(userRepositoryMock.existsByEmail(any(String.class))).thenReturn(false);

        UserRequest userRequest = new UserRequest();
        userRequest.setUsername("ahab");
        userRequest.setEmail("cap@pequod");
        Assertions.assertThatCode(() -> userService.validateUserForRegistration(userRequest))
            .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("testValidateUserForRegistration throws ResourceAlreadyExists exception when username is already registered")
    void testValidateUserForRegistration_ThrowsException_WhenUsernameExists() {
        when(userRepositoryMock.existsByUsername(any(String.class))).thenReturn(true);
        when(userRepositoryMock.existsByEmail(any(String.class))).thenReturn(false);

        UserRequest userRequest = new UserRequest();
        userRequest.setUsername("ahab");
        userRequest.setEmail("cap@pequod");
        Assertions.assertThatThrownBy(() -> userService.validateUserForRegistration(userRequest))
            .isInstanceOf(ResourceAlreadyExistsException.class)
            .hasMessage("This username is already registered");
    }

    @Test
    @DisplayName("testValidateUserForRegistration throws ResourceAlreadyExists exception when email is already registered")
    void testValidateUserForRegistration_ThrowsException_WhenEmailExists() {
        when(userRepositoryMock.existsByUsername(any(String.class))).thenReturn(false);
        when(userRepositoryMock.existsByEmail(any(String.class))).thenReturn(true);

        UserRequest userRequest = new UserRequest();
        userRequest.setUsername("ahab");
        userRequest.setEmail("cap@pequod");
        Assertions.assertThatThrownBy(() -> userService.validateUserForRegistration(userRequest))
            .isInstanceOf(ResourceAlreadyExistsException.class)
            .hasMessage("This email is already registered");
    }

    @Test
    @DisplayName("postUser returns valid user when successful")
    void testPostUser_ReturnsUser_WhenSuccessful() {
        UserRequest req = new UserRequest("gon", "gon@hxh");
        User mappedUser = new User(null, "gon", "gon@hxh");
        User savedUser = new User(1L, "gon", "gon@hxh");

        when(userRepositoryMock.existsByUsername(req.getUsername())).thenReturn(false);
        when(userRepositoryMock.existsByEmail(req.getEmail())).thenReturn(false);
        when(userMapperMock.toEntity(req)).thenReturn(mappedUser);
        when(userRepositoryMock.save(mappedUser)).thenReturn(savedUser);

        User result = userService.postUser(req);
        Assertions.assertThat(result)
            .extracting(User::getUsername, User::getEmail)
            .containsExactly(req.getUsername(), req.getEmail());
        Assertions.assertThat(result.getId()).isNotNull();
    }

    @Test
    @DisplayName("testValidateUserForUpdate returns void when successful")
    void testValidateUserForUpdate_DoesNothing_WhenSuccessful() {
        when(userRepositoryMock.existsByUsername(any(String.class))).thenReturn(false);
        when(userRepositoryMock.existsByEmail(any(String.class))).thenReturn(false);

        UserRequest userRequest = new UserRequest("ahab", "cap@pequod");
        User currentUser = new User(33L,"Ahab", "capt@pequod");
        
        Assertions.assertThatCode(() -> userService.validateUserForUpdate(userRequest, currentUser))
            .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("testValidateUserForUpdate throws ResourceNotFoundException when username already taken")
    void testValidateUserForUpdate_DoesNothing_WhenUsernameAlreadyUsed() {
        when(userRepositoryMock.existsByUsername(any(String.class))).thenReturn(true);
        when(userRepositoryMock.existsByEmail(any(String.class))).thenReturn(false);

        UserRequest userRequest = new UserRequest("ahab", "cap@pequod");
        User currentUser = new User(33L,"Ahab", "capt@pequod");
        
        Assertions.assertThatThrownBy(() -> userService.validateUserForUpdate(userRequest, currentUser))
            .isInstanceOf(ResourceAlreadyExistsException.class)
            .hasMessage("Username already taken");
    }

    @Test
    @DisplayName("testValidateUserForUpdate throws ResourceNotFoundException when email already taken")
    void testValidateUserForUpdate_DoesNothing_WhenEmailAlreadyUsed() {
        when(userRepositoryMock.existsByUsername(any(String.class))).thenReturn(false);
        when(userRepositoryMock.existsByEmail(any(String.class))).thenReturn(true);

        UserRequest userRequest = new UserRequest("ahab", "cap@pequod");
        User currentUser = new User(33L,"Ahab", "capt@pequod");
        
        Assertions.assertThatThrownBy(() -> userService.validateUserForUpdate(userRequest, currentUser))
            .isInstanceOf(ResourceAlreadyExistsException.class)
            .hasMessage("Email already taken");
    }

    @Test
    @DisplayName("updateUserByID returns user when successful")
    void updateUserById_ReturnsUser_WhenSuccessful() {
        Long id = 55L;
        UserRequest req = new UserRequest("starbuck", "star@pequod");
        User savedUser = new User(55L, "Starbuck", "starb@pequod");
        User mappedUser = new User(55L, "starbuck", "star@pequod");

        when(userRepositoryMock.findById(eq(id))).thenReturn(Optional.of(savedUser));
        when(userRepositoryMock.existsByUsername(any(String.class))).thenReturn(false);
        when(userRepositoryMock.existsByEmail(any(String.class))).thenReturn(false);
        doAnswer(invocation -> {
            User target = invocation.getArgument(0);
            UserRequest source = invocation.getArgument(1);
            target.setUsername(source.getUsername());
            target.setEmail(source.getEmail());
            return null;
        }).when(userMapperMock).updateEntity(savedUser, req);
        when(userRepositoryMock.save(savedUser)).thenReturn(mappedUser);

        User response = userService.updateUserById(id, req);
        
        Assertions.assertThat(response)
            .extracting(User::getUsername, User::getEmail, User::getId)
            .containsExactly("starbuck", "star@pequod", 55L);
    }

}
