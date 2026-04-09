package com.trainsphere.controller;

import com.trainsphere.entity.Workshop;
import com.trainsphere.repository.WorkshopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workshops")
@RequiredArgsConstructor
@CrossOrigin("*")
public class WorkshopController {

    private final WorkshopRepository workshopRepository;

    // GET all workshops
    @GetMapping
    public ResponseEntity<List<Workshop>> getAllWorkshops(){
        return ResponseEntity.ok(workshopRepository.findAll());
    }

    // CREATE workshop
    @PostMapping
    public ResponseEntity<Workshop> createWorkshop(@RequestBody Workshop workshop){
        return ResponseEntity.ok(workshopRepository.save(workshop));
    }

    // UPDATE workshop
    @PutMapping("/{id}")
    public ResponseEntity<Workshop> updateWorkshop(
            @PathVariable Long id,
            @RequestBody Workshop workshopDetails){

        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Workshop not found"));

        workshop.setTitle(workshopDetails.getTitle());
        workshop.setDescription(workshopDetails.getDescription());
        workshop.setDate(workshopDetails.getDate());

        return ResponseEntity.ok(workshopRepository.save(workshop));
    }

    // DELETE workshop
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteWorkshop(@PathVariable Long id){

        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Workshop not found"));

        workshopRepository.delete(workshop);

        return ResponseEntity.ok("Workshop deleted successfully");
    }
}