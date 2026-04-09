package com.trainsphere.repository;

import com.trainsphere.entity.Material;
import com.trainsphere.entity.Workshop;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    List<Material> findByWorkshop(Workshop workshop);
}
