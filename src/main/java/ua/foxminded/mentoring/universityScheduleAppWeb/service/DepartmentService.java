package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Department;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.DepartmentRepository;

@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final Logger logger = LoggerFactory.getLogger(DepartmentService.class);

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public Department findById(Long id){
        return departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department with ID " + id + " not found"));

    }

    public Department findByDepartmentName(String departmentName){
        return departmentRepository.findByDepartmentName(departmentName)
                .orElseThrow(() -> new EntityNotFoundException("Department with Name " + departmentName + " not found"));
    }

    public Page<Department> findAllDepartment(Pageable pageable){
        return departmentRepository.findAll(pageable);
    }

    public boolean existsById(Long id){
        return departmentRepository.existsById(id);

    }

    public boolean existsByDepartmentName(String departmentName){
        return departmentRepository.existsByDepartmentName(departmentName);
    }
    @Transactional
    public Department createDepartment(Department department){
        if (existsByDepartmentName(department.getDepartmentName())){
            throw new IllegalArgumentException("Department with name " +
                    department.getDepartmentName() + " already exists");
        }
        try {
            Department saved = departmentRepository.save(department);
            logger.info("Department with Name '{}' successfully created", saved.getDepartmentName());
            return saved;
        }catch (DataIntegrityViolationException ex) {
            logger.error("Failed to create department '{}': {}", department.getDepartmentName(), ex.getMessage());
            throw ex;
        }
    }
    @Transactional
    public Department updateDepartment(Long id, Department updatedDepartment){
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Department with ID " + id + " not found"));
        existing.setDepartmentName(updatedDepartment.getDepartmentName());
        existing.setDepartmentDescription(updatedDepartment.getDepartmentDescription());

        try{
            Department updated = departmentRepository.save(existing);
            logger.info("Department with ID {} successfully updated", updated.getId());
            return  updated;
        } catch  (DataIntegrityViolationException ex) {
            logger.error("Failed to update department '{}': {}", updatedDepartment.getDepartmentName(), ex.getMessage());
            throw ex;
        }

    }
    @Transactional
    public void deleteDepartment(Long id){
        if (!existsById(id)){
            throw new IllegalArgumentException("Department with ID " + id + " not found");
        }
        try {
            departmentRepository.deleteById(id);
            logger.info("Department with ID {} successfully deleted", id);
        } catch (DataIntegrityViolationException ex){
            logger.error("Failed to delete department '{}': {}", id, ex.getMessage());
            throw ex;
        }
    }



}
