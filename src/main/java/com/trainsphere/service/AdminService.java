package com.trainsphere.service;

import com.trainsphere.dto.ConductRequest;
import com.trainsphere.dto.WorkshopRequest;
import com.trainsphere.entity.*;
import com.trainsphere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final WorkshopRepository workshopRepository;
    private final RegistrationRepository registrationRepository;

    public List<Map<String, Object>> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (User u : users) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", u.getId());
            map.put("name", u.getName());
            map.put("email", u.getEmail());
            map.put("role", u.getRole().name());
            map.put("createdAt", u.getCreatedAt());
            result.add(map);
        }
        return result;
    }

    public List<Map<String, Object>> getTeachers() {
        List<User> teachers = userRepository.findByRole(User.Role.TEACHER);
        List<Map<String, Object>> result = new ArrayList<>();
        for (User t : teachers) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", t.getId());
            map.put("name", t.getName());
            map.put("email", t.getEmail());
            map.put("role", t.getRole().name());
            result.add(map);
        }
        return result;
    }

    public List<Map<String, Object>> getAllRegistrations() {
        List<Registration> registrations = registrationRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Registration r : registrations) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", r.getId());
            map.put("userId", r.getUser().getId());
            map.put("userName", r.getUser().getName());
            map.put("workshopId", r.getWorkshop().getId());
            map.put("workshopTitle", r.getWorkshop().getTitle());
            map.put("registrationDate", r.getRegistrationDate());
            result.add(map);
        }
        return result;
    }

    public List<Map<String, Object>> getAllWorkshops() {
        List<Workshop> workshops = workshopRepository.findAll();
        return mapWorkshops(workshops);
    }

    public Map<String, Object> createWorkshop(WorkshopRequest request, Long adminId) {
        User teacher = userRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        Workshop.Status status = Workshop.Status.UPCOMING;
        if (request.getStatus() != null) {
            try { status = Workshop.Status.valueOf(request.getStatus().toUpperCase()); }
            catch (IllegalArgumentException ignored) {}
        }

        Workshop workshop = Workshop.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .date(request.getDate())
                .time(request.getTime())
                .duration(request.getDuration())
                .teacher(teacher)
                .status(status)
                .meetLink(request.getMeetLink() != null ? request.getMeetLink() : "")
                .createdByAdmin(admin)
                .build();

        workshopRepository.save(workshop);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("status", "success");
        res.put("message", "Workshop created successfully");
        return res;
    }

    public Map<String, Object> updateWorkshop(Long id, WorkshopRequest request) {
        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Workshop not found"));

        User teacher = userRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        Workshop.Status status = workshop.getStatus();
        if (request.getStatus() != null) {
            try { status = Workshop.Status.valueOf(request.getStatus().toUpperCase()); }
            catch (IllegalArgumentException ignored) {}
        }

        workshop.setTitle(request.getTitle());
        workshop.setDescription(request.getDescription());
        workshop.setCategory(request.getCategory());
        workshop.setDate(request.getDate());
        workshop.setTime(request.getTime());
        workshop.setDuration(request.getDuration());
        workshop.setTeacher(teacher);
        workshop.setStatus(status);
        if (request.getMeetLink() != null) workshop.setMeetLink(request.getMeetLink());

        workshopRepository.save(workshop);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("status", "success");
        res.put("message", "Workshop updated successfully");
        return res;
    }

    public Map<String, Object> deleteWorkshop(Long id) {
        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Workshop not found"));
        registrationRepository.deleteAll(registrationRepository.findByWorkshop(workshop));
        workshopRepository.delete(workshop);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("status", "success");
        res.put("message", "Workshop deleted successfully");
        return res;
    }

    public Map<String, Object> conductWorkshop(Long id, ConductRequest request) {
        Workshop workshop = workshopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Workshop not found"));
        workshop.setStatus(Workshop.Status.ONGOING);
        workshop.setMeetLink(request.getMeetLink());
        workshopRepository.save(workshop);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("status", "success");
        res.put("message", "Workshop is now live");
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
