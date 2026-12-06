package com.bellasolutions.petclinic.repository;

import com.bellasolutions.petclinic.model.Pet;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findAllByOrderByNameAsc();
    List<Pet> findByNameContainingIgnoreCaseOrSpeciesContainingIgnoreCaseOrBreedContainingIgnoreCase(
            String name, String species, String breed);
}
