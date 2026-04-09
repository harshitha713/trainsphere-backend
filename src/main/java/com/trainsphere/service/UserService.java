package com.trainsphere.service;

import com.trainsphere.dto.FeedbackRequest;
import com.trainsphere.entity.*;
import com.trainsphere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserService {

    private final WorkshopRepository workshopRepository;
    private final RegistrationRepository registrationRepository;
    private final MaterialRepository materialRepository;
    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;

    public List<Map<String, Object>> getAllWorkshops() {
        List<Workshop> workshops = workshopRepository.findAll();
        return mapWorkshops(workshops);
    }

    public Map<String, Object> registerWorkshop(Long workshopId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new RuntimeException("Workshop not found"));

        if (workshop.getStatus() != Workshop.Status.UPCOMING) {
            throw new RuntimeException("Registration closed for this workshop");
        }
        if (registrationRepository.existsByUserAndWorkshop(user, workshop)) {
            throw new RuntimeException("Already registered");
        }

        Registration registration = Registration.builder()
                .user(user)
                .workshop(workshop)
                .build();
        registrationRepository.save(registration);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("status", "success");
        res.put("message", "Registered successfully");
        return res;
    }

    public List<Map<String, Object>> getMyWorkshops(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Registration> registrations = registrationRepository.findByUser(user);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Registration r : registrations) {
            Workshop w = r.getWorkshop();
            long regCount = registrationRepository.countByWorkshop(w);
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", w.getId());
            map.put("title", w.getTitle());
            map.put("description", w.getDescription());
            map.put("category", w.getCategory());
            map.put("date", w.getDate());
            map.put("time", w.getTime());
            map.put("duration", w.getDuration());
            map.put("teacherName", w.getTeacher() != null ? w.getTeacher().getName() : "TBA");
            map.put("status", w.getStatus().name());
            map.put("meetLink", w.getMeetLink());
            map.put("registrations", regCount);
            result.add(map);
        }
        return result;
    }

    public List<Map<String, Object>> getMaterials(Long workshopId) {
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new RuntimeException("Workshop not found"));
        List<Material> materials = materialRepository.findByWorkshop(workshop);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Material m : materials) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", m.getId());
            map.put("workshopId", workshopId);
            map.put("title", m.getTitle());
            map.put("fileUrl", m.getFileUrl());
            result.add(map);
        }
        return result;
    }

    public Map<String, Object> submitFeedback(FeedbackRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Workshop workshop = workshopRepository.findById(request.getWorkshopId())
                .orElseThrow(() -> new RuntimeException("Workshop not found"));

        if (workshop.getStatus() != Workshop.Status.COMPLETED) {
            throw new RuntimeException("Feedback allowed only for completed workshops");
        }
        if (!registrationRepository.existsByUserAndWorkshop(user, workshop)) {
            throw new RuntimeException("You must be registered to submit feedback");
        }

        Feedback feedback = Feedback.builder()
                .workshop(workshop)
                .user(user)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();
        feedbackRepository.save(feedback);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("status", "success");
        res.put("message", "Feedback submitted");
        return res;
    }

    private List<Map<String, Object>> mapWorkshops(List<Workshop> workshops) {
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
            map.put("teacherId", w.getTeacher() != null ? w.getTeacher().getId() : null);
            map.put("teacherName", w.getTeacher() != null ? w.getTeacher().getName() : "TBA");
            map.put("status", w.getStatus().name());
            map.put("meetLink", w.getMeetLink());
            map.put("registrations", regCount);
            result.add(map);
        }
        return result;
    }
}
