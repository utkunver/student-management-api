package com.utku.studentmanagementapi.exception;

public class DepartmentInUseException extends RuntimeException {


    public DepartmentInUseException(Long id) {
        super("Department cannot be deleted because it has active students. Department id: " + id);

    }

}
