package com.trainsphere.controller;

import com.trainsphere.entity.Material;
import com.trainsphere.repository.MaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class MaterialController {

    private final MaterialRepository materialRepository;

    @PostMapping
    public Material uploadMaterial(@RequestBody Material material){
        return materialRepository.save(material);
    }

    @GetMapping
    public List<Material> getMaterials(){
        return materialRepository.findAll();
    }
}