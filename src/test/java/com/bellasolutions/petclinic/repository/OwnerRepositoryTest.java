package com.bellasolutions.petclinic.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.bellasolutions.petclinic.model.Owner;
import com.bellasolutions.petclinic.model.Pet;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class OwnerRepositoryTest {

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private PetRepository petRepository;

    private Owner newOwner(String first, String last) {
        Owner o = new Owner();
        o.setFirstName(first);
        o.setLastName(last);
        o.setTelephone("9876543210");
        o.setCity("Guwahati");
        return o;
    }

    private Pet newPet(String name) {
        Pet p = new Pet();
        p.setName(name);
        p.setSpecies("Dog");
        p.setBirthDate(LocalDate.now().minusYears(2));
        return p;
    }

    @Test
    void savesOwnerWithPetsAndFindsByPartialName() {
        Owner owner = newOwner("Kabir", "Hussain");
        owner.addPet(newPet("Rex"));
        ownerRepository.saveAndFlush(owner);

        List<Owner> found = ownerRepository.findByLastNameContainingIgnoreCaseOrFirstNameContainingIgnoreCase("huss", "huss");

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getPets()).hasSize(1);
        assertThat(petRepository.findAll()).extracting(Pet::getName).contains("Rex");
    }

    @Test
    void deletingOwnerAlsoDeletesTheirPets() {
        Owner owner = newOwner("Mira", "Bora");
        owner.addPet(newPet("Luna"));
        owner = ownerRepository.saveAndFlush(owner);

        ownerRepository.delete(owner);
        ownerRepository.flush();

        assertThat(petRepository.findAll()).extracting(Pet::getName).doesNotContain("Luna");
    }
}
