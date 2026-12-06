package com.bellasolutions.petclinic.repository;

import com.bellasolutions.petclinic.model.Visit;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitRepository extends JpaRepository<Visit, Long> {
    List<Visit> findAllByOrderByVisitDateDesc();
    List<Visit> findTop5ByOrderByVisitDateDesc();
}
