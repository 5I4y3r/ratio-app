package com.project.cotation_app.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.project.cotation_app.exceptions.ResourceAlreadyExistsException;
import com.project.cotation_app.exceptions.ResourceNotFoundException;
import com.project.cotation_app.model.User;
import com.project.cotation_app.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public List<User> getUsers(){
        return userRepository.findAll();
    }

    public User getUserById(Long id){
        return userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User with ID " + id + " not found"));
    }

    @Transactional
    public User postUser(User user){
        validateUserForRegistration(user);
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

    public void validateUserForRegistration(User user){

        if (userRepository.existsByUsername(user.getUsername())){
            throw new ResourceAlreadyExistsException("This username is already registered");
        }
        if (userRepository.existsByEmail(user.getEmail())){
            throw new ResourceAlreadyExistsException("This email is already registered");
        }
    }

}
