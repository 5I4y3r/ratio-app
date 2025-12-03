package com.project.cotation_app.exceptions;

public class EmailAlreadyExistsException extends RuntimeException{
    
    public EmailAlreadyExistsException(String message){
        super(message);
    }
}
