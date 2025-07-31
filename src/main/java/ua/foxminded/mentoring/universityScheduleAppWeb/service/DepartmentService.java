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
import ua.foxminded.mentoring.universityScheduleAppWeb.dto.DepartmentViewDto;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.mapper.DepartmentMapper;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.DepartmentRepository;

import static org.springframework.util.StringUtils.capitalize;
import static ua.foxminded.mentoring.universityScheduleAppWeb.service.AuditLogService.getPastTense;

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
        return departmentRepository.getReferenceById(departmentId);
    }

    public Page<Department> findAllDepartments(Pageable pageable) {
        return departmentRepository.findAll(pageable);
    }

    public Page<DepartmentViewDto> findAllDepartmentDtos(Pageable pageable){
        return departmentMapper.toDtoPage(findAllDepartments(pageable));
    }



    @Transactional
    @Secured("ROLE_ADMIN")
    public void createDepartment(DepartmentFormDto dto) {
        Department department = departmentMapper.toEntity(dto);

        try {
            Department saved = departmentRepository.save(department);
            logSuccess(saved.getId(), "create");
        } catch (DataIntegrityViolationException ex) {
            logFailure(dto.departmentName(), "create", ex);
            throw ex;
        }
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void updateDepartment(Long id, Department updatedDepartment) {
        Department existing = findById(id);
        existing.setDepartmentName(updatedDepartment.getDepartmentName());
        existing.setDepartmentDescription(updatedDepartment.getDepartmentDescription());
        try {
            departmentRepository.save(existing);
            logSuccess(id,"update");
        } catch (DataIntegrityViolationException ex){
            logFailure(id.toString(), "update", ex);
            throw ex;
        }

    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteDepartment(Long id) {

        try {
            departmentRepository.deleteById(id);
            logSuccess(id, "delete");
        } catch (EmptyResultDataAccessException ex) {
            throw new EntityNotFoundException("Department with ID " + id + " not found", ex);
        } catch (DataIntegrityViolationException ex) {
            logFailure(id.toString(), "delete", ex);
            throw ex;
        }
    }


    private void logSuccess(Long id, String action) {
        logger.info("Department with ID {} successfully {}.", id, action);
        auditLogService.log(
                capitalize(action) + " Department",
                "Department ID " + id,
                "Successfully " + getPastTense(action));
    }

    private void logFailure(String identifier, String action, Exception ex) {
        logger.error("Failed to {} Department with ID {}: {} ", action, identifier, ex.getMessage());
        auditLogService.log(
                capitalize(action) + " Department",
                "Department ID " + identifier,
                "Failure " + getPastTense(action));

    }



}
