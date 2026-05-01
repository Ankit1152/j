package com.sigtuple.controller;

import com.sigtuple.dto.RegisterRequest;
import com.sigtuple.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @PostMapping("/create-doctor")
    public String createDoctor(@RequestBody RegisterRequest request) {
        userService.createDoctor(request);
        return "Doctor created";
    }


}
