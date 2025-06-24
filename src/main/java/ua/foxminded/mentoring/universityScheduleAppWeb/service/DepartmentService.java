package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentFormDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Group;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.DepartmentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.DepartmentRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final AuditLogService auditLogService;
    private final Logger logger = LoggerFactory.getLogger(DepartmentService.class);

    public DepartmentService(DepartmentRepository departmentRepository,
                             DepartmentMapper departmentMapper,
                             AuditLogService auditLogService) {
        this.departmentRepository = departmentRepository;
        this.departmentMapper = departmentMapper;
        this.auditLogService = auditLogService;
    }

    public Department findById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department with ID " + id + " not found"));
    }

    public Department getReferenceById(Long departmentId) {
        if (!departmentRepository.existsById(departmentId)) {
            throw new EntityNotFoundException("Department with ID " + departmentId + " not found");
        }
        return departmentRepository.getReferenceById(departmentId);
    }

    public Department findByDepartmentName(String departmentName) {
        return departmentRepository.findByDepartmentName(departmentName)
                .orElseThrow(() -> new EntityNotFoundException("Department with Name " + departmentName + " not found"));
    }

    public Page<Department> findAllDepartment(Pageable pageable) {
        return departmentRepository.findAll(pageable);
    }

    public List<Department> findAllDepartmentAsList(){
        return departmentRepository.findAll();
    }
    public boolean existsById(Long id) {
        return departmentRepository.existsById(id);

    }

    public boolean existsByDepartmentName(String departmentName) {
        return departmentRepository.existsByDepartmentName(departmentName);
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public Department createDepartment(Department department) {

        try {
            Department saved = departmentRepository.save(department);
            logger.info("Department with Name '{}' successfully created", saved.getDepartmentName());
            auditLogService.log("CREATE", "Department");
            return saved;
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to create department '{}': {}", department.getDepartmentName(), ex.getMessage());
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public Department updateDepartment(Long id, Department updatedDepartment) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department with ID " + id + " not found"));
        existing.setDepartmentName(updatedDepartment.getDepartmentName());
        existing.setDepartmentDescription(updatedDepartment.getDepartmentDescription());

        return existing;
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteDepartment(Long id) {

        try {
            departmentRepository.deleteById(id);
            logger.info("Department with ID {} successfully deleted", id);
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("Department with ID " + id + " not found", ex);
        } catch (DataIntegrityViolationException ex) {
            logger.error("Failed to delete department '{}': {}", id, ex.getMessage());
            throw ex;
        }
    }

    public Department registerDepartment(DepartmentFormDto dto){
        return departmentMapper.toEntity(dto);
    }




}
