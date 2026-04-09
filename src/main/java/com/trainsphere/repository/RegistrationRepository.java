package com.trainsphere.repository;

import com.trainsphere.entity.Registration;
import com.trainsphere.entity.User;
import com.trainsphere.entity.Workshop;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    List<Registration> findByUser(User user);
    List<Registration> findByWorkshop(Workshop workshop);
    boolean existsByUserAndWorkshop(User user, Workshop workshop);
    long countByWorkshop(Workshop workshop);
}
