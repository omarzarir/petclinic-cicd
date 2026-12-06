package com.bellasolutions.petclinic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bellasolutions.petclinic.model.Owner;
import com.bellasolutions.petclinic.model.Pet;
import com.bellasolutions.petclinic.model.Vet;
import com.bellasolutions.petclinic.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** Integration tests: full Spring context, real controllers, services and in-memory H2 database. */
@SpringBootTest
@AutoConfigureMockMvc
class PetClinicApplicationTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private OwnerRepository ownerRepository;
    @Autowired private PetRepository petRepository;
    @Autowired private VetRepository vetRepository;
    @Autowired private VisitRepository visitRepository;
    @Autowired private AppointmentRepository appointmentRepository;

    @Test
    void dashboardLoads() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Dashboard")));
    }

    @Test
    void ownerCrudFlow() throws Exception {
        mockMvc.perform(post("/owners/save")
                        .param("firstName", "Integration")
                        .param("lastName", "Tester")
                        .param("telephone", "9000000001")
                        .param("city", "Guwahati"))
                .andExpect(redirectedUrl("/owners"));

        Owner saved = ownerRepository.findByLastNameContainingIgnoreCaseOrFirstNameContainingIgnoreCase("Tester", "Tester").get(0);

        mockMvc.perform(get("/owners"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Integration Tester")));

        mockMvc.perform(post("/owners/save")
                        .param("id", String.valueOf(saved.getId()))
                        .param("firstName", "Updated")
                        .param("lastName", "Tester")
                        .param("telephone", "9000000001"))
                .andExpect(redirectedUrl("/owners"));
        assertThat(ownerRepository.findById(saved.getId()).get().getFirstName()).isEqualTo("Updated");

        mockMvc.perform(post("/owners/" + saved.getId() + "/delete"))
                .andExpect(redirectedUrl("/owners"));
        assertThat(ownerRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    void petVisitAppointmentAndSearchFlow() throws Exception {
        Owner owner = new Owner();
        owner.setFirstName("Flow");
        owner.setLastName("Owner");
        owner.setTelephone("9000000002");
        owner = ownerRepository.save(owner);

        Vet vet = new Vet();
        vet.setFirstName("Flow");
        vet.setLastName("Vet");
        vet.setSpecialty("Testing");
        vet = vetRepository.save(vet);

        mockMvc.perform(post("/pets/save")
                        .param("name", "Flowpet")
                        .param("species", "Cat")
                        .param("breed", "Siamese")
                        .param("birthDate", "2021-03-15")
                        .param("ownerId", String.valueOf(owner.getId())))
                .andExpect(redirectedUrl("/pets"));
        Pet pet = petRepository.findByNameContainingIgnoreCaseOrSpeciesContainingIgnoreCaseOrBreedContainingIgnoreCase("Flowpet", "Flowpet", "Flowpet").get(0);

        mockMvc.perform(post("/visits/save")
                        .param("petId", String.valueOf(pet.getId()))
                        .param("vetId", String.valueOf(vet.getId()))
                        .param("visitDate", "2026-01-10")
                        .param("description", "Routine check"))
                .andExpect(redirectedUrl("/visits"));
        assertThat(visitRepository.findAll()).extracting("description").contains("Routine check");

        mockMvc.perform(post("/appointments/save")
                        .param("petId", String.valueOf(pet.getId()))
                        .param("vetId", String.valueOf(vet.getId()))
                        .param("appointmentDateTime", "2030-01-01T10:30")
                        .param("reason", "Follow-up")
                        .param("status", "SCHEDULED"))
                .andExpect(redirectedUrl("/appointments"));
        assertThat(appointmentRepository.findAll()).extracting("reason").contains("Follow-up");

        mockMvc.perform(get("/search").param("q", "Flowpet"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Flowpet")));

        mockMvc.perform(get("/visits")).andExpect(status().isOk());
        mockMvc.perform(get("/appointments")).andExpect(status().isOk());
    }

    @Test
    void missingOwnerReturnsNotFound() throws Exception {
        mockMvc.perform(get("/owners/999999")).andExpect(status().isNotFound());
    }
}
