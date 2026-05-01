package com.sigtuple.services;

import com.sigtuple.dto.RegisterRequest;
import com.sigtuple.entity.Role;
import com.sigtuple.entity.User;
import com.sigtuple.entity.UserRole;
import com.sigtuple.repositories.RoleRepository;
import com.sigtuple.repositories.UserRepository;
import com.sigtuple.repositories.UserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private RoleRepository roleRepo;

    @Autowired
    private UserRoleRepository userRoleRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public void createDoctor(RegisterRequest request) {

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepo.save(user);

        Role role = roleRepo.findByRoleName("DOCTOR")
                .orElseThrow(() -> new RuntimeException("Role not found"));

        UserRole mapping = new UserRole();
        mapping.setUserId(user.getId());
        mapping.setRoleId(role.getId());

        userRoleRepo.save(mapping);
    }
}
