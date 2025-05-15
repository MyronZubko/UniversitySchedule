package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Admin;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.AdminRepository;
@Service
public class AdminService {

    private final AdminRepository adminRepository;

    private final Logger logger = LoggerFactory.getLogger(AdminService.class);
    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    public Admin findById(Long id){
        return adminRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Admin with ID " + id + " not found"));
    }

    public Page<Admin> findAll(Pageable pageable){
        return adminRepository.findAll(pageable);
    }

    public boolean existsById(Long id){
        return adminRepository.existsById(id);
    }
    public boolean existsByUserName(String userName){
        return adminRepository.existsByUserName(userName);
    }

    @Transactional
    public Admin createAdmin(Admin admin){
        if (existsByUserName(admin.getUserName())){
            throw new IllegalArgumentException("Admin with Name " + admin.getUserName() + " already exists");
        }
        try {
            Admin savedAdmin = adminRepository.save(admin);
            logger.info("Admin with username '{}' successfully created", savedAdmin.getUserName());
            return savedAdmin;
        } catch (DataIntegrityViolationException ex){
            logger.error("Failed to create admin '{}': {}", admin.getUserName(), ex.getMessage());
            throw ex;
        }
    }

    @Transactional
    public Admin updateAdmin(Long id, Admin admin){

        Admin existing = adminRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Admin with ID " + id + " not found"));

        existing.setFirstName(admin.getFirstName());
        existing.setLastName(admin.getLastName());

        try{
            Admin updatedAdmin = adminRepository.save(existing);
            logger.info("Admin [{} {}] with ID {} successfully updated",
                    updatedAdmin.getFirstName(),
                    updatedAdmin.getLastName(),
                    updatedAdmin.getId());
            return updatedAdmin;
        }catch (DataIntegrityViolationException ex){
            logger.error("Failed to update admin with ID '{}': {}", existing.getId(), ex.getMessage());
            throw ex;
        }
    }

    @Transactional
    public void deleteAdmin(Long id){
        if (!existsById(id)){
            throw new IllegalArgumentException("Admin with ID " + id + " not found");
        }
        try {
            adminRepository.deleteById(id);
            logger.info("Admin with ID {} successfully deleted", id);
        } catch (DataIntegrityViolationException ex){
            logger.error("Failed to delete admin with ID '{}': {} ", id, ex.getMessage());
            throw ex;
        }
    }


}
