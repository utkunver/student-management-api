package com.utku.studentmanagementapi.repository;

import com.utku.studentmanagementapi.entity.Student;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class StudentRepository {

    private final Map<Long, Student> students = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Student save(Student student) {

        if (student.getId() == null) {
            student.setId(idGenerator.getAndIncrement());
        }

        students.put(student.getId(), student);
        return student;
    }

    public List<Student> findAll() {
        return students.values()
                .stream()
                .sorted(Comparator.comparing(Student::getId))
                .toList();
    }

    public List<Student> findAllActive() {
        return students.values()
                .stream()
                .filter(Student::isActive)
                .sorted(Comparator.comparing(Student::getId))
                .toList();
    }

    public Optional<Student> findById(Long id) {
        return Optional.ofNullable(students.get(id));
    }

    public void deleteById(Long id) {
        students.remove(id);
    }

    public boolean existsByEmail(String email) {
        return students.values().stream().anyMatch(student -> student.getEmail().equalsIgnoreCase(email));
    }

    public boolean existsByEmailAndIdNot(String email, Long id) {
        return students.values().stream().anyMatch(student -> student.getEmail().equalsIgnoreCase(email) && !student.getId().equals(id));
    }

}

