package com.trainsphere.service;

import com.trainsphere.dto.MaterialRequest;
import com.trainsphere.entity.*;
import com.trainsphere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final WorkshopRepository workshopRepository;
    private final RegistrationRepository registrationRepository;
    private final MaterialRepository materialRepository;
    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;

    public List<Map<String, Object>> getMyWorkshops(String email) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        List<Workshop> workshops = workshopRepository.findByTeacher(teacher);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Workshop w : workshops) {
            long regCount = registrationRepository.countByWorkshop(w);
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", w.getId());
            map.put("title", w.getTitle());
            map.put("description", w.getDescription());
            map.put("category", w.getCategory());
            map.put("date", w.getDate());
            map.put("time", w.getTime());
            map.put("duration", w.getDuration());
            map.put("status", w.getStatus().name());
            map.put("meetLink", w.getMeetLink());
            map.put("registrations", regCount);
            result.add(map);
        }
        return result;
    }

    public List<Map<String, Object>> getMaterials(Long workshopId, String email) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new RuntimeException("Workshop not found"));
        if (!workshop.getTeacher().getId().equals(teacher.getId())) {
            throw new RuntimeException("Forbidden");
        }
        List<Material> materials = materialRepository.findByWorkshop(workshop);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Material m : materials) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", m.getId());
            map.put("workshopId", workshop.getId());
            map.put("title", m.getTitle());
            map.put("fileUrl", m.getFileUrl());
            result.add(map);
        }
        return result;
    }

    public Map<String, Object> uploadMaterial(MaterialRequest request, String email) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        Workshop workshop = workshopRepository.findById(request.getWorkshopId())
                .orElseThrow(() -> new RuntimeException("Workshop not found"));
        if (!workshop.getTeacher().getId().equals(teacher.getId())) {
            throw new RuntimeException("Forbidden");
        }
        Material material = Material.builder()
                .workshop(workshop)
                .title(request.getTitle())
                .fileUrl(request.getFileUrl() != null ? request.getFileUrl() : "#")
                .uploadedByTeacher(teacher)
                .build();
        materialRepository.save(material);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("status", "success");
        res.put("message", "Material uploaded");
        return res;
    }

    public Map<String, Object> deleteMaterial(Long materialId, String email) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        Material material = materialRepository.findById(materialId)
                .orElseThrow(() -> new RuntimeException("Material not found"));
        if (!material.getUploadedByTeacher().getId().equals(teacher.getId())) {
            throw new RuntimeException("Forbidden");
        }
        materialRepository.delete(material);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("status", "success");
        res.put("message", "Material deleted");
        return res;
    }

    public List<Map<String, Object>> getParticipants(Long workshopId, String email) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new RuntimeException("Workshop not found"));
        if (!workshop.getTeacher().getId().equals(teacher.getId())) {
            throw new RuntimeException("Forbidden");
        }
        List<Registration> registrations = registrationRepository.findByWorkshop(workshop);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Registration r : registrations) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", r.getUser().getId());
            map.put("name", r.getUser().getName());
            map.put("email", r.getUser().getEmail());
            result.add(map);
        }
        return result;
    }

    public List<Map<String, Object>> getFeedback(String email) {
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        List<Workshop> workshops = workshopRepository.findByTeacher(teacher);
        List<Feedback> feedbackList = feedbackRepository.findByWorkshopIn(workshops);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Feedback f : feedbackList) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", f.getId());
            map.put("workshopId", f.getWorkshop().getId());
            map.put("workshopTitle", f.getWorkshop().getTitle());
            map.put("userId", f.getUser().getId());
            map.put("userName", f.getUser().getName());
            map.put("rating", f.getRating());
            map.put("comment", f.getComment());
            map.put("createdAt", f.getCreatedAt());
            result.add(map);
        }
        return result;
    }
}
