
package com.campusfind.itemservice.exceptions;

public class InvalidItemDateException extends RuntimeException {

    public InvalidItemDateException() {
        super("The incident date cannot be in the future.");
    }
}
