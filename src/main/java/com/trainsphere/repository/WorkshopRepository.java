package com.trainsphere.repository;

import com.trainsphere.entity.Workshop;
import com.trainsphere.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {
    List<Workshop> findByTeacher(User teacher);
    List<Workshop> findByStatus(Workshop.Status status);
}
