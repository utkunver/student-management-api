package com.utku.studentmanagementapi.repository;

import com.utku.studentmanagementapi.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    List<Student> findAllByActiveTrue();

    Optional<Student> findByIdAndActiveTrue(Long id);
    
}
