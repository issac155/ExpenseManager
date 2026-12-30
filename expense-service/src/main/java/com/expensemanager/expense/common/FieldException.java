package com.expensemanager.expense.common;

import org.springframework.http.HttpStatus;

public class FieldException extends ApiException {

    private final String field;

    public FieldException(String field,String message){
        super(HttpStatus.BAD_REQUEST,message);
        this.field=field;
    }
    public String getField(){
        return field;
    }

}
