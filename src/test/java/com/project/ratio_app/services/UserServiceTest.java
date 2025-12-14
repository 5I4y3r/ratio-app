package com.project.ratio_app.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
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

import com.project.ratio_app.exceptions.ResourceAlreadyExistsException;
import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.mapper.UserMapper;
import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.UserRepository;
import com.project.ratio_app.requests.UserPostRequest;
import com.project.ratio_app.requests.UserPutRequest;
import com.project.ratio_app.responses.UserResponse;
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
            .hasSize(3)
            .extracting(UserResponse::getUsername)
            .contains("feitan", "finks", "machi");
    }

    @Test
    @DisplayName("getUserById returns User when successful")
    void getUserById_ReturnsUser_WhenSuccessful() {
        Long id = 44L;
        when(userRepositoryMock.findById(id)).thenReturn(
            Optional.of(UserCreator.createValidUser("hisoka", "joker@ryodan", id))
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
    void testPostUser_ReturnsUser_WhenSuccessful() {
        UserPostRequest req = new UserPostRequest("gon", "gon@hxh", "plainPass");
        User mappedUser = new User(null, "gon", "gon@hxh", "plainPass");
        User savedUser = new User(1L, "gon", "gon@hxh", "encodedPass");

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

        UserResponse userResponse = userService.postUser(req);
        Assertions.assertThat(userResponse.getId()).isNotNull();
        Assertions.assertThat(userResponse)
            .extracting(UserResponse::getUsername, UserResponse::getEmail)
            .containsExactly(req.getUsername(), req.getEmail());
        
        verify(passwordEncoder).encode("plainPass");
        verify(userRepositoryMock).save(mappedUser);
    }

    @Test
    @DisplayName("updateUserByID returns user when successful")
    void updateUserById_ReturnsUser_WhenSuccessful() {
        Long id = 55L;
        UserPutRequest req = new UserPutRequest("starbuck", "star@pequod", "password");
        User savedUser = new User(55L, "Starbuck", "starb@pequod", "oldPasswordEncoded");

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

}
