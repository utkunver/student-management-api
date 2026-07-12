package com.utku.studentmanagementapi.repository;

import com.utku.studentmanagementapi.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    List<Department> findAllByActiveTrue();

    Optional<Department> findByIdAndActiveTrue(Long id);


}