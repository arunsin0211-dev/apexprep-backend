package com.anynomit.apexprepai.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class UnAuthorizedException extends RuntimeException {

    public UnAuthorizedException(){
        super("Unauthorized Request, Try again");
    }

    public UnAuthorizedException(String msg){
        super(msg);
    }
}
