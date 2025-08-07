package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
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

@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final AuditLogService auditLogService;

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

        Department saved = departmentRepository.save(department);

        auditLogService.logSuccess("Department", saved.getId().toString(), "create");
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void updateDepartment(Long id, Department updatedDepartment) {
        Department existing = findById(id);

        existing.setDepartmentName(updatedDepartment.getDepartmentName());
        existing.setDepartmentDescription(updatedDepartment.getDepartmentDescription());

        auditLogService.logSuccess("Department", id.toString(),"update");
    }

    @Transactional
    @Secured("ROLE_ADMIN")
    public void deleteDepartment(Long id) {
        departmentRepository.deleteById(id);

        auditLogService.logSuccess("Department",id.toString(), "delete");
    }
}
