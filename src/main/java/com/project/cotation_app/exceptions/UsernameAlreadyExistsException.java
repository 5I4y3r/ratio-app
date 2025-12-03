package com.project.cotation_app.exceptions;

public class UsernameAlreadyExistsException extends RuntimeException{
    
    public UsernameAlreadyExistsException(String message){
        super(message);
    }
}