package com.project.ratio_app.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.project.ratio_app.exceptions.InvalidCredentialsException;
import com.project.ratio_app.exceptions.ResourceAlreadyExistsException;
import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.mapper.UserMapper;
import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.UserRepository;
import com.project.ratio_app.requests.UserLoginRequest;
import com.project.ratio_app.requests.UserPostRequest;
import com.project.ratio_app.requests.UserPutRequest;
import com.project.ratio_app.requests.UserRoleUpdateRequest;
import com.project.ratio_app.responses.UserResponse;
import com.project.ratio_app.user.Role;
import com.project.ratio_app.util.UserCreator;

@ExtendWith(SpringExtension.class)
public class UserServiceTest {
    
    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepositoryMock;

    @Mock
    private UserMapper userMapperMock;

    @Mock
    private PasswordEncoder passwordEncoder;
    

    @Test
    @DisplayName("getUsers returns page of users when successful")
    void getUsers_ReturnUserPage_WhenSuccessful() {
        Page <User> mockPage = UserCreator.buildMockUserPage();

        when(userRepositoryMock.findAll(any(Pageable.class))).thenReturn(
            mockPage
        );
        when(userMapperMock.toResponse(any(User.class))).thenAnswer( invocation -> {
            User user = invocation.getArgument(0);
            return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail()
            );
        });
        Pageable pageable = PageRequest.of(0, 10);

        Page <UserResponse> response = userService.getUsers(pageable);

        Assertions.assertThat(response.toList())
            .isNotEmpty()
            .hasSize(2)
            .extracting(UserResponse::getUsername)
            .contains("user", "admin");
    }

    @Test
    @DisplayName("getUserById returns User when successful")
    void getUserById_ReturnsUser_WhenSuccessful() {
        Long id = 44L;
        when(userRepositoryMock.findById(id)).thenReturn(
            Optional.of(UserCreator.createValidUser(id, "hisoka", "joker@ryodan", null))
        );
        when(userMapperMock.toResponse(any(User.class))).thenAnswer( invocation -> {
            User user = invocation.getArgument(0);
            return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail()
            );
        });

        UserResponse userResponse = userService.getUserById(id);

        Assertions.assertThat(userResponse)
            .extracting(UserResponse::getUsername, UserResponse::getEmail, UserResponse::getId)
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
    @DisplayName("getUserByUsername returns User when successful")
    void getUserByUsername_ReturnsUser_WhenSuccessful() {
        String username = "hisoka";
        when(userRepositoryMock.findByUsername(username)).thenReturn(
            Optional.of(UserCreator.createValidUser(44L, "hisoka", "joker@ryodan", "password"))
        );
        when(userMapperMock.toResponse(any(User.class))).thenAnswer( invocation -> {
            User user = invocation.getArgument(0);
            return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail()
            );
        });

        UserResponse userResponse = userService.getUserByUsername(username);

        Assertions.assertThat(userResponse)
            .extracting(UserResponse::getUsername, UserResponse::getEmail, UserResponse::getId)
            .containsExactly("hisoka", "joker@ryodan", 44L);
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
    @DisplayName("postUser returns valid user when successful")
    void postUser_ReturnsUser_WhenSuccessful() {
        UserPostRequest req = new UserPostRequest("gon", "gon@hxh", "plainPass");
        User mappedUser = UserCreator.createValidUser(null, "gon", "gon@hxh", "plainPass");
        User savedUser = UserCreator.createValidUser(1L, "gon", "gon@hxh", "encodedPass");

        when(userRepositoryMock.existsByUsername(req.getUsername())).thenReturn(false);
        when(userRepositoryMock.existsByEmail(req.getEmail())).thenReturn(false);
        when(userMapperMock.toEntity(req)).thenReturn(mappedUser);
        when(passwordEncoder.encode("plainPass")).thenReturn(
            "encodedPass"
        );
        when(userRepositoryMock.save(mappedUser)).thenReturn(savedUser);
        when(userMapperMock.toResponse(any(User.class))).thenAnswer( invocation -> {
            User user = invocation.getArgument(0);
            return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail()
            );
        });

        UserResponse userResponse = userService.postUser(req, Role.USER);
        Assertions.assertThat(userResponse.getId()).isNotNull();
        Assertions.assertThat(userResponse)
            .extracting(UserResponse::getUsername, UserResponse::getEmail)
            .containsExactly(req.getUsername(), req.getEmail());
        
        verify(passwordEncoder).encode("plainPass");
        verify(userRepositoryMock).save(mappedUser);
    }

    @Test
    @DisplayName("postUser throws ResourceAlreadyExists exception when username is taken")
    void postUser_ThrowsException_WhenUsernameAlreadyExists() {
        UserPostRequest req = new UserPostRequest("gon", "gon@hxh", "plainPass");

        when(userRepositoryMock.existsByUsername(req.getUsername())).thenReturn(true);
     
        Assertions.assertThatThrownBy(() -> userService.postUser(req, Role.USER))
            .isInstanceOf(ResourceAlreadyExistsException.class)
            .hasMessage("This username is already registered");

        verify(userRepositoryMock, never()).save(any());
        verify(userMapperMock, never()).toEntity(any());
    }

    @Test
    @DisplayName("postUser throws ResourceAlreadyExists exception when email is taken")
    void postUser_ThrowsException_WhenEmailAlreadyExists() {
        UserPostRequest req = new UserPostRequest("gon", "gon@hxh", "plainPass");

        when(userRepositoryMock.existsByUsername(req.getUsername())).thenReturn(false);
        when(userRepositoryMock.existsByEmail(req.getEmail())).thenReturn(true);
     
        Assertions.assertThatThrownBy(() -> userService.postUser(req, Role.USER))
            .isInstanceOf(ResourceAlreadyExistsException.class)
            .hasMessage("This email is already registered");
        
        verify(userRepositoryMock, never()).save(any());
        verify(userMapperMock, never()).toEntity(any());
    }

    @Test
    @DisplayName("updateUserByID returns user when successful")
    void updateUserById_ReturnsUser_WhenSuccessful() {
        Long id = 55L;
        UserPutRequest req = new UserPutRequest("starbuck", "star@pequod", "password");
        User savedUser = UserCreator.createValidUser(55L, "Starbuck", "starb@pequod", "oldPasswordEncoded");

        when(userRepositoryMock.findById(eq(id))).thenReturn(Optional.of(savedUser));
        when(userRepositoryMock.existsByUsername(any(String.class))).thenReturn(false);
        when(userRepositoryMock.existsByEmail(any(String.class))).thenReturn(false);
        
        doAnswer(invocation -> {
            User target = invocation.getArgument(0);
            UserPutRequest source = invocation.getArgument(1);
            target.setUsername(source.getUsername());
            target.setEmail(source.getEmail());
            return null;
        }).when(userMapperMock).updateEntity(any(User.class), any(UserPutRequest.class));
        
        when(passwordEncoder.encode("password")).thenReturn(
            "encodedPassword"
        );
        when(userRepositoryMock.save(savedUser)).thenReturn(savedUser);
        when(userMapperMock.toResponse(any(User.class))).thenAnswer( invocation -> {
            User user = invocation.getArgument(0);
            return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail()
            );
        });

        UserResponse userResponse = userService.updateUserById(id, req);
        
        Assertions.assertThat(savedUser.getPassword()).isEqualTo("encodedPassword");
        Assertions.assertThat(userResponse)
            .extracting(UserResponse::getUsername, UserResponse::getEmail, UserResponse::getId)
            .containsExactly("starbuck", "star@pequod", 55L);

        verify(passwordEncoder).encode("password");
        verify(userRepositoryMock).save(savedUser);
    }

    @Test
    @DisplayName("updateUserByID returns user when not changing password")
    void updateUserById_ReturnsUser_WhenNotChangingPassword() {
        Long id = 55L;
        UserPutRequest req = new UserPutRequest("starbuck", "star@pequod", null);
        User savedUser = UserCreator.createValidUser(55L, "Starbuck", "starb@pequod", "oldPasswordEncoded");

        when(userRepositoryMock.findById(eq(id))).thenReturn(Optional.of(savedUser));
        when(userRepositoryMock.existsByUsername(any(String.class))).thenReturn(false);
        when(userRepositoryMock.existsByEmail(any(String.class))).thenReturn(false);
        
        doAnswer(invocation -> {
            User target = invocation.getArgument(0);
            UserPutRequest source = invocation.getArgument(1);
            target.setUsername(source.getUsername());
            target.setEmail(source.getEmail());
            return null;
        }).when(userMapperMock).updateEntity(any(User.class), any(UserPutRequest.class));
        
        when(userRepositoryMock.save(savedUser)).thenReturn(savedUser);
        when(userMapperMock.toResponse(any(User.class))).thenAnswer( invocation -> {
            User user = invocation.getArgument(0);
            return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail()
            );
        });

        UserResponse userResponse = userService.updateUserById(id, req);
        
        Assertions.assertThat(savedUser.getPassword()).isEqualTo("oldPasswordEncoded");
        Assertions.assertThat(userResponse)
            .extracting(UserResponse::getUsername, UserResponse::getEmail, UserResponse::getId)
            .containsExactly("starbuck", "star@pequod", 55L);

        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepositoryMock).save(savedUser);
    }

    @Test
    @DisplayName("updateUserById throws ResourceAlreadyExistsException when username already taken")
    void updateUserById_ThrowsException_WhenUsernameAlreadyTaken() {
        Long id = 55L;
        UserPutRequest req = new UserPutRequest("starbuck", "star@pequod", "password");
        User savedUser = UserCreator.createValidUser(55L, "Starbuck", "starb@pequod", "oldPasswordEncoded");

        when(userRepositoryMock.findById(id)).thenReturn(
            Optional.of(savedUser)
        );
        when(userRepositoryMock.existsByUsername(eq("starbuck"))).thenReturn(true);

        Assertions.assertThatThrownBy(() -> userService.updateUserById(id, req))
            .isInstanceOf(ResourceAlreadyExistsException.class)
            .hasMessage("This username is already registered");
    }

    @Test
    @DisplayName("updateUserById throws ResourceAlreadyExistsException when email already taken")
    void updateUserById_ThrowsException_WhenEmailAlreadyTaken() {
        Long id = 55L;
        UserPutRequest req = new UserPutRequest("starbuck", "star@pequod", "password");
        User savedUser = UserCreator.createValidUser(55L, "Starbuck", "starb@pequod", "oldPasswordEncoded");

        when(userRepositoryMock.findById(id)).thenReturn(
            Optional.of(savedUser)
        );
        when(userRepositoryMock.existsByUsername(eq("starbuck"))).thenReturn(false);
        when(userRepositoryMock.existsByEmail(eq("star@pequod"))).thenReturn(true);

        Assertions.assertThatThrownBy(() -> userService.updateUserById(id, req))
            .isInstanceOf(ResourceAlreadyExistsException.class)
            .hasMessage("This email is already registered");
    }

    @Test
    @DisplayName("authenticateUser returns user when successful")
    void authenticateUser_ReturnsUser_WhenSuccessful(){
        UserLoginRequest request = new UserLoginRequest("spiders", "fromMars");
        String encodedPassword = "encodedFromMars";
        User user = UserCreator.createValidUser(3L, "spiders", "from@mars", encodedPassword);

        when(userRepositoryMock.findByUsername(request.getUsername())).thenReturn(
            Optional.of(user)
        );
        when(passwordEncoder.matches(request.getPassword(), encodedPassword)).thenReturn( true );

        User returnUser = userService.authenticateUser(request);

        Assertions.assertThat(returnUser).isEqualTo(user);
    }

    @Test
    @DisplayName("authenticateUser throw invalid credentials exceptions when user is not found")
    void authenticateUser_throwsException_WhenUserNotFound(){
        UserLoginRequest request = new UserLoginRequest("spiders", "fromMars");


        when(userRepositoryMock.findByUsername(request.getUsername())).thenReturn(
            Optional.empty()
        );

        Assertions.assertThatThrownBy(() -> userService.authenticateUser(request))
            .isInstanceOf(InvalidCredentialsException.class)
            .hasMessage("Invalid credentials");
    }

    @Test
    @DisplayName("authenticateUser throw invalid credentials exceptions when password does not match")
    void authenticateUser_throwsException_WhenPasswordDoesNotMatch(){
        UserLoginRequest request = new UserLoginRequest("spiders", "fromMars");
        String encodedPassword = "encodedFromMars";
        User user = UserCreator.createValidUser(3L, "spiders", "from@mars", encodedPassword);

        when(userRepositoryMock.findByUsername(request.getUsername())).thenReturn(
            Optional.of(user)
        );
        when(passwordEncoder.matches(request.getPassword(), encodedPassword)).thenReturn( false );

        Assertions.assertThatThrownBy(() -> userService.authenticateUser(request))
            .isInstanceOf(InvalidCredentialsException.class)
            .hasMessage("Invalid credentials");
    }


    @Test
    @DisplayName("updateUserRoleById returns user response when successful")
    void updateUserRoleById_ReturnsUserResponse_WhenSuccessful() {
        Long id = 55L;
        User savedUser = UserCreator.createValidUser(id, "Starbuck", "starb@pequod", "password");
        UserResponse expectedResponse = new UserResponse(id, "Starbuck", "starb@pequod");

        when(userRepositoryMock.findById(id)).thenReturn(
            Optional.of(savedUser)
        );
        when(userRepositoryMock.save(savedUser))
            .thenReturn(savedUser);
        when(userMapperMock.toResponse(savedUser)).thenReturn(
            expectedResponse
        );
        
        UserResponse response = userService.updateUserRoleById(id, Role.ADMIN);
        Assertions.assertThat(response.getId()).isEqualTo(savedUser.getId());
        Assertions.assertThat(savedUser.getRole()).isEqualTo(Role.ADMIN);
    }
}
