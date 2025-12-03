package com.project.cotation_app.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.project.cotation_app.exceptions.EmailAlreadyExistsException;
import com.project.cotation_app.exceptions.UserNotFoundException;
import com.project.cotation_app.exceptions.UsernameAlreadyExistsException;
import com.project.cotation_app.model.User;
import com.project.cotation_app.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public List<User> listUsers(){
        return userRepository.findAll();
    }

    public User listUserById(long id){
        return userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));
    }

    public User registerUser(User user){
        validateUserForRegistration(user);
        User savedUser = userRepository.save(user);
        return savedUser;
    }

    public void deleteUser(long id){
        if(! userRepository.existsById(id)){
            throw new UserNotFoundException("User with ID " + id + " not found");
        }
        userRepository.deleteById(id);
    }

    public void validateUserForRegistration(User user){

        if (userRepository.existsByUsername(user.getUsername())){
            throw new UsernameAlreadyExistsException("This username is already registered");
        }
        if (userRepository.existsByEmail(user.getEmail())){
            throw new EmailAlreadyExistsException("This email is already registered");
        }
    }

}
