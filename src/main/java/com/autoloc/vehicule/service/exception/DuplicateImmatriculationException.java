package com.autoloc.vehicule.service.exception;

public class DuplicateImmatriculationException extends RuntimeException {
    public DuplicateImmatriculationException(String message) {
        super(message);
    }
}
