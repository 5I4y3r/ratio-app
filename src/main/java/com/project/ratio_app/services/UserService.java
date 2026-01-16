package com.project.ratio_app.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.project.ratio_app.exceptions.InvalidCredentialsException;
import com.project.ratio_app.exceptions.ResourceAlreadyExistsException;
import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.mapper.UserMapper;
import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.UserRepository;
import com.project.ratio_app.requests.UserLoginRequest;
import com.project.ratio_app.requests.UserPostRequest;
import com.project.ratio_app.requests.UserPutRequest;
import com.project.ratio_app.responses.UserResponse;
import com.project.ratio_app.user.Role;

import jakarta.transaction.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public Page<UserResponse> getUsers(Pageable pageable){
        return userRepository.findAll(pageable)
        .map(userMapper::toResponse);
    }

    public UserResponse getUserById(Long id){
        User user =  userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User with ID " + id + " not found"));
        return userMapper.toResponse(user);
    }

    public UserResponse getUserByUsername(String username){
        User user =  userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User with username " + username + " not found"));
        return userMapper.toResponse(user);
    }

    public User authenticateUser(UserLoginRequest userLoginRequest){
        User user = userRepository.findByUsername(userLoginRequest.getUsername())
            .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(userLoginRequest.getPassword(), user.getPassword())){
            throw new InvalidCredentialsException("Invalid credentials");
        }
        return user;
    }

    @Transactional
    public UserResponse postUser(UserPostRequest userRequest, Role role){
        validateUserForRegistration(userRequest);
        
        User user = userMapper.toEntity(userRequest);
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setRole(role);
        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    @Transactional
    public void deleteUserById(Long id){
        if(! userRepository.existsById(id)){
            throw new ResourceNotFoundException("User with ID " + id + " not found");
        }
        userRepository.deleteById(id);
    }

    private void validateUserForRegistration(UserPostRequest userRequest){

        if (userRepository.existsByUsername(userRequest.getUsername())){
            throw new ResourceAlreadyExistsException("This username is already registered");
        }
        if (userRepository.existsByEmail(userRequest.getEmail())){
            throw new ResourceAlreadyExistsException("This email is already registered");
        }
    }

    private void validateUserForUpdate(UserPutRequest request, User currentUser) {
        if ( request.getUsername() != null && !request.getUsername().equals(currentUser.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new ResourceAlreadyExistsException("This username is already registered");
            }
        }
        
        if ( request.getEmail() != null && !request.getEmail().equals(currentUser.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new ResourceAlreadyExistsException("This email is already registered");
            }
        }
    }

    @Transactional
    public  UserResponse updateUserById(Long id, UserPutRequest userRequest){
        User user = userRepository.findById(id)
        .orElseThrow(() ->
            new ResourceNotFoundException("User with ID " + id + " not found")
        );
        validateUserForUpdate(userRequest, user);

        userMapper.updateEntity(user, userRequest);
        if (userRequest.getPassword() != null && !userRequest.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }

        User updatedUser = userRepository.save(user);
        return userMapper.toResponse(updatedUser);
    }

    @Transactional
    public  UserResponse updateUserRoleById(Long id, Role role){
        User user = userRepository.findById(id)
        .orElseThrow(() ->
            new ResourceNotFoundException("User with ID " + id + " not found")
        );
        user.setRole(role);

        User updatedUser = userRepository.save(user);
        return userMapper.toResponse(updatedUser);
    }

    public User loadUserByUsername(String username){
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User '" + username + "'not found"));
    }
}
