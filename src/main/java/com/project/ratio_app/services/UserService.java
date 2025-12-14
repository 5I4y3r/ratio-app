package com.project.ratio_app.services;



import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.project.ratio_app.exceptions.ResourceAlreadyExistsException;
import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.mapper.UserMapper;
import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.UserRepository;
import com.project.ratio_app.requests.UserPostRequest;
import com.project.ratio_app.requests.UserPutRequest;
import com.project.ratio_app.responses.UserResponse;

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

    @Transactional
    public UserResponse postUser(UserPostRequest userRequest){
        validateUserForRegistration(userRequest);
        
        User user = userMapper.toEntity(userRequest);
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));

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
                throw new ResourceAlreadyExistsException("Username already taken");
            }
        }
        
        if ( request.getEmail() != null && !request.getEmail().equals(currentUser.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new ResourceAlreadyExistsException("Email already taken");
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

}
