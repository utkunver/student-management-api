package com.utku.studentmanagementapi.exception;

public class DepartmentAlreadyExistsException extends RuntimeException {


    public DepartmentAlreadyExistsException(String code) {
        super("Department with code: " + code + " already exists");
    }

}
