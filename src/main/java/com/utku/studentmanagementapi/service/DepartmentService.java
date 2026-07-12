package com.utku.studentmanagementapi.service;

import com.utku.studentmanagementapi.dto.request.DepartmentCreateRequest;
import com.utku.studentmanagementapi.dto.request.DepartmentUpdateRequest;
import com.utku.studentmanagementapi.dto.response.DepartmentResponse;
import com.utku.studentmanagementapi.entity.Department;
import com.utku.studentmanagementapi.exception.DepartmentAlreadyExistsException;
import com.utku.studentmanagementapi.exception.DepartmentInUseException;
import com.utku.studentmanagementapi.exception.DepartmentNotFoundException;
import com.utku.studentmanagementapi.mapper.DepartmentMapper;
import com.utku.studentmanagementapi.repository.DepartmentRepository;
import com.utku.studentmanagementapi.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final StudentRepository studentRepository;

    public DepartmentService(DepartmentRepository departmentRepository, DepartmentMapper departmentMapper, StudentRepository studentRepository) {
        this.departmentRepository = departmentRepository;
        this.departmentMapper = departmentMapper;
        this.studentRepository = studentRepository;
    }


    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAllByActiveTrue()
                .stream()
                .map(departmentMapper::toResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
                .filter(Department::isActive)
                .orElseThrow(
                        () -> new DepartmentNotFoundException(id)
                );

        return departmentMapper.toResponse(department);
    }

    public DepartmentResponse createDepartment(DepartmentCreateRequest request) {
        String normalizedCode = request.code().trim().toUpperCase();

        if (departmentRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new DepartmentAlreadyExistsException(normalizedCode);
        }

        Department department = departmentMapper.toDepartment(request);
        department.setActive(true);
        Department savedDepartment = departmentRepository.save(department);
        return departmentMapper.toResponse(savedDepartment);

    }

    public DepartmentResponse updateDepartment(Long id, DepartmentUpdateRequest request) {

        Department department = findActiveDepartmentById(id);

        String normalizedCode = request.code().trim().toUpperCase();

        if (departmentRepository.existsByCodeIgnoreCaseAndIdNot(normalizedCode, id)) {
            throw new DepartmentAlreadyExistsException(normalizedCode);
        }

        departmentMapper.updateDepartmentFromRequest(department, request);

        return departmentMapper.toResponse(department);
    }

    public void deleteDepartment(Long id) {
        Department department = findActiveDepartmentById(id);
        if (studentRepository.existsByDepartment_IdAndActiveTrue(id)) {
            throw new DepartmentInUseException(id);
        }
        department.setActive(false);
    }

    private Department findActiveDepartmentById(Long id) {
        return departmentRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new DepartmentNotFoundException(id));
    }


}
