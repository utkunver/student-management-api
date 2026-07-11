package com.utku.studentmanagementapi.repository;

import com.utku.studentmanagementapi.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    Page<Student> findAllByActiveTrue(Pageable pageable);

    Optional<Student> findByIdAndActiveTrue(Long id);

}
