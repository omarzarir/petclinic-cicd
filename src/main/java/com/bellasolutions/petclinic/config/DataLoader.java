package com.bellasolutions.petclinic.config;

import com.bellasolutions.petclinic.model.*;
import com.bellasolutions.petclinic.repository.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Inserts demonstration data on first start (only when the owners table is empty). */
@Component
public class DataLoader implements CommandLineRunner {

    private final OwnerRepository owners;
    private final VetRepository vets;
    private final VisitRepository visits;
    private final AppointmentRepository appointments;
    private final boolean enabled;

    public DataLoader(OwnerRepository owners, VetRepository vets, VisitRepository visits,
                      AppointmentRepository appointments,
                      @Value("${petclinic.seed-data:true}") boolean enabled) {
        this.owners = owners;
        this.vets = vets;
        this.visits = visits;
        this.appointments = appointments;
        this.enabled = enabled;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled || owners.count() > 0) {
            return;
        }

        Vet shawn = vet("Shawn", "Miller", "General Practice");
        Vet priya = vet("Priya", "Nair", "Surgery");
        Vet liam = vet("Liam", "Carter", "Dermatology");

        Owner o1 = owner("Rahul", "Sharma", "12 MG Road", "Guwahati", "9876543210", "rahul.sharma@example.com");
        Owner o2 = owner("Anita", "Das", "45 GS Road", "Guwahati", "9123456780", "anita.das@example.com");
        Owner o3 = owner("John", "Mathew", "7 Park Street", "Shillong", "9988776655", "john.mathew@example.com");

        Pet bruno = pet(o1, "Bruno", "Dog", "Labrador", LocalDate.now().minusYears(4));
        Pet misty = pet(o1, "Misty", "Cat", "Persian", LocalDate.now().minusYears(2));
        Pet coco = pet(o2, "Coco", "Dog", "Beagle", LocalDate.now().minusYears(6));
        Pet tweety = pet(o3, "Tweety", "Bird", "Canary", LocalDate.now().minusYears(1));
        Pet rocky = pet(o3, "Rocky", "Dog", "German Shepherd", LocalDate.now().minusYears(3));

        owners.save(o1);
        owners.save(o2);
        owners.save(o3);

        visit(bruno, shawn, LocalDate.now().minusDays(30), "Annual vaccination");
        visit(misty, liam, LocalDate.now().minusDays(20), "Skin allergy check-up");
        visit(coco, priya, LocalDate.now().minusDays(10), "Dental surgery follow-up");
        visit(rocky, shawn, LocalDate.now().minusDays(3), "Limping on front left leg");

        appointment(bruno, shawn, LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0), "Booster shot");
        appointment(tweety, shawn, LocalDateTime.now().plusDays(4).withHour(15).withMinute(30).withSecond(0).withNano(0), "Wing examination");
        appointment(coco, priya, LocalDateTime.now().plusDays(7).withHour(11).withMinute(0).withSecond(0).withNano(0), "Post-surgery review");
    }

    private Vet vet(String first, String last, String specialty) {
        Vet v = new Vet();
        v.setFirstName(first);
        v.setLastName(last);
        v.setSpecialty(specialty);
        return vets.save(v);
    }

    private Owner owner(String first, String last, String address, String city, String phone, String email) {
        Owner o = new Owner();
        o.setFirstName(first);
        o.setLastName(last);
        o.setAddress(address);
        o.setCity(city);
        o.setTelephone(phone);
        o.setEmail(email);
        return o;
    }

    private Pet pet(Owner owner, String name, String species, String breed, LocalDate birth) {
        Pet p = new Pet();
        p.setName(name);
        p.setSpecies(species);
        p.setBreed(breed);
        p.setBirthDate(birth);
        owner.addPet(p);
        return p;
    }

    private void visit(Pet pet, Vet vet, LocalDate date, String description) {
        Visit v = new Visit();
        v.setPet(pet);
        v.setVet(vet);
        v.setVisitDate(date);
        v.setDescription(description);
        visits.save(v);
    }

    private void appointment(Pet pet, Vet vet, LocalDateTime when, String reason) {
        Appointment a = new Appointment();
        a.setPet(pet);
        a.setVet(vet);
        a.setAppointmentDateTime(when);
        a.setReason(reason);
        a.setStatus(AppointmentStatus.SCHEDULED);
        appointments.save(a);
    }
}
