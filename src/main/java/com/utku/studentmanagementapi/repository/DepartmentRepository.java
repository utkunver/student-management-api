package com.utku.studentmanagementapi.repository;

import com.utku.studentmanagementapi.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    boolean existsByCodeIgnoreCase(String code);

    List<Department> findAllByActiveTrue();
}