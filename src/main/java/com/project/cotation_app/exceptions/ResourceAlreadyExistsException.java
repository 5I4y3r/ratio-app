package com.project.cotation_app.exceptions;

public class ResourceAlreadyExistsException extends RuntimeException{
    
    public ResourceAlreadyExistsException(String message){
        super(message);
    }
}
