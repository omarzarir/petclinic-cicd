package com.bellasolutions.petclinic.repository;

import com.bellasolutions.petclinic.model.Vet;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VetRepository extends JpaRepository<Vet, Long> {
    List<Vet> findAllByOrderByLastNameAscFirstNameAsc();
    List<Vet> findByLastNameContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrSpecialtyContainingIgnoreCase(
            String lastName, String firstName, String specialty);
}
