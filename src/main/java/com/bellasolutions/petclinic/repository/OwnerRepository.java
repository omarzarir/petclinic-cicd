package com.bellasolutions.petclinic.repository;

import com.bellasolutions.petclinic.model.Owner;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OwnerRepository extends JpaRepository<Owner, Long> {
    List<Owner> findAllByOrderByLastNameAscFirstNameAsc();
    List<Owner> findByLastNameContainingIgnoreCaseOrFirstNameContainingIgnoreCase(String lastName, String firstName);
}
