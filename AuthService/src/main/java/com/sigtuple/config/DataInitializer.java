package com.sigtuple.config;

import com.sigtuple.entity.Role;
import com.sigtuple.entity.User;
import com.sigtuple.repositories.RoleRepository;
import com.sigtuple.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder encoder;

    public void run(String... args) {
        if(roleRepo.count()==0){
            roleRepo.save(new Role(null,"ADMIN"));
            roleRepo.save(new Role(null,"DOCTOR"));
            roleRepo.save(new Role(null,"PATIENT"));
        }

        if(userRepo.findByEmail("admin@health.com").isEmpty()){
            User admin = new User();
            admin.setEmail("admin@health.com");
            admin.setPassword(encoder.encode("admin123"));
            userRepo.save(admin);
        }
    }
}