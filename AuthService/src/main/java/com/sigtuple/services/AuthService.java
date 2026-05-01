package com.sigtuple.services;

import com.sigtuple.dto.LoginRequest;
import com.sigtuple.dto.RegisterRequest;
import com.sigtuple.entity.Role;
import com.sigtuple.entity.User;
import com.sigtuple.entity.UserRole;
import com.sigtuple.repositories.RoleRepository;
import com.sigtuple.repositories.UserRepository;
import com.sigtuple.repositories.UserRoleRepository;
import com.sigtuple.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private RoleRepository roleRepo;

    @Autowired
    private UserRoleRepository userRoleRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public String login(LoginRequest request) {
        User user = userRepo.findByEmail(request.getEmail())
                .orElseThrow();

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword()))
            throw new RuntimeException("Invalid credentials");

        String role = "PATIENT"; // fetch role mapping

        return jwtUtil.generateToken(user.getEmail(), role);
    }

    public void registerPatient(RegisterRequest request) {
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepo.save(user);

        Role role = roleRepo.findByRoleName("PATIENT").get();

        UserRole mapping = new UserRole();
        mapping.setUserId(user.getId());
        mapping.setRoleId(role.getId());

        userRoleRepo.save(mapping);
    }
}