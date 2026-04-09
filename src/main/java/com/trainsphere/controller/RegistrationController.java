package com.trainsphere.controller;

import com.trainsphere.entity.Registration;
import com.trainsphere.repository.RegistrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registrations")
@CrossOrigin(origins = "http://localhost:5174")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationRepository registrationRepository;

    @PostMapping
    public Registration registerWorkshop(@RequestBody Registration registration){
        return registrationRepository.save(registration);
    }
}