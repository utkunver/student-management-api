package com.utku.studentmanagementapi.repository;

import com.utku.studentmanagementapi.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Override
    @EntityGraph(attributePaths = "department")
    Page<Student> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "department")
    Page<Student> findAllByActiveTrue(Pageable pageable);

    @EntityGraph(attributePaths = "department")
    Optional<Student> findByIdAndActiveTrue(Long id);

}
