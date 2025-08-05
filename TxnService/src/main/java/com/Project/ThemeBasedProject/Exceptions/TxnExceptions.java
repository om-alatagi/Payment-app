package com.Project.ThemeBasedProject.Exceptions;

import lombok.*;


public class TxnExceptions extends RuntimeException{
    public TxnExceptions(String message)
    {
        super(message);
    }
}
