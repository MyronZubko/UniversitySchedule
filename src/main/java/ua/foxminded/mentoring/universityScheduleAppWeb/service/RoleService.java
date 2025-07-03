package ua.foxminded.mentoring.universityScheduleAppWeb.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.mentoring.universityScheduleAppWeb.entity.Role;
import ua.foxminded.mentoring.universityScheduleAppWeb.repository.RoleRepository;

@Service
@Transactional(readOnly = true)
public class RoleService {
    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Role getByName(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Role with name " + name + " not found"));
    }

    public Page<Role> findAll(Pageable pageable){
        return roleRepository.findAll(pageable);
    }

}
