package com.project.cotation_app.services;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.project.cotation_app.exceptions.ResourceAlreadyExistsException;
import com.project.cotation_app.exceptions.ResourceNotFoundException;
import com.project.cotation_app.mapper.UserMapper;
import com.project.cotation_app.model.User;
import com.project.cotation_app.repository.UserRepository;
import com.project.cotation_app.requests.UserRequest;

import jakarta.transaction.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper){
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public Page<User> getUsers(Pageable pageable){
        return userRepository.findAll(pageable);
    }

    public User getUserById(Long id){
        return userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User with ID " + id + " not found"));
    }

    @Transactional
    public User postUser(UserRequest userRequest){
        validateUserForRegistration(userRequest);
        User user = userMapper.toEntity(userRequest);

        User savedUser = userRepository.save(user);
        return savedUser;
    }

    @Transactional
    public void deleteUserById(Long id){
        if(! userRepository.existsById(id)){
            throw new ResourceNotFoundException("User with ID " + id + " not found");
        }
        userRepository.deleteById(id);
    }

    public void validateUserForRegistration(UserRequest userRequest){

        if (userRepository.existsByUsername(userRequest.getUsername())){
            throw new ResourceAlreadyExistsException("This username is already registered");
        }
        if (userRepository.existsByEmail(userRequest.getEmail())){
            throw new ResourceAlreadyExistsException("This email is already registered");
        }
    }

    public void validateUserForUpdate(UserRequest request, User currentUser) {
        if (!request.getUsername().equals(currentUser.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new ResourceAlreadyExistsException("Username already taken");
            }
        }
        
        if (!request.getEmail().equals(currentUser.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new ResourceAlreadyExistsException("Email already registered");
            }
        }
    }

    @Transactional
    public  User updateUserById(Long id, UserRequest userRequest){
        User user = getUserById(id);
        validateUserForUpdate(userRequest, user);
        
        userMapper.updateEntity(user ,userRequest);
        User updatedUser = userRepository.save(user);
        return updatedUser;
    }

}
