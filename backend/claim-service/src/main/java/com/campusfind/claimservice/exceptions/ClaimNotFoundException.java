package com.campusfind.claimservice.exceptions;

public class ClaimNotFoundException extends RuntimeException {

    public ClaimNotFoundException(String id) {
        super("Claim not found with id: " + id);
    }
}
