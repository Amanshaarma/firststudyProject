package com.tms.Main.Expection;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import javax.xml.transform.sax.SAXResult;

@Getter
public class ConstraintViolationException extends RuntimeException {

    private final HttpStatus status;

    public ConstraintViolationException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

}
