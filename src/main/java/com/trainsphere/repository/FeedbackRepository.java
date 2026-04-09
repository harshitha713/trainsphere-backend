package com.trainsphere.repository;

import com.trainsphere.entity.Feedback;
import com.trainsphere.entity.User;
import com.trainsphere.entity.Workshop;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByWorkshop(Workshop workshop);
    List<Feedback> findByWorkshopIn(List<Workshop> workshops);
    boolean existsByUserAndWorkshop(User user, Workshop workshop);
}
