package com.bellasolutions.petclinic.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bellasolutions.petclinic.exception.ResourceNotFoundException;
import com.bellasolutions.petclinic.model.Owner;
import com.bellasolutions.petclinic.model.Pet;
import com.bellasolutions.petclinic.repository.OwnerRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OwnerServiceTest {

    @Mock
    private OwnerRepository repository;

    @InjectMocks
    private OwnerService service;

    private Owner owner(Long id, String first, String last) {
        Owner o = new Owner();
        o.setId(id);
        o.setFirstName(first);
        o.setLastName(last);
        o.setTelephone("9876543210");
        return o;
    }

    @Test
    void saveNewOwnerDelegatesToRepository() {
        Owner form = owner(null, "Asha", "Rao");
        when(repository.save(form)).thenReturn(form);

        Owner saved = service.save(form);

        assertThat(saved).isSameAs(form);
        verify(repository).save(form);
    }

    @Test
    void saveExistingOwnerUpdatesFieldsButKeepsPets() {
        Owner existing = owner(1L, "Old", "Name");
        existing.addPet(new Pet());
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Owner.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Owner saved = service.save(owner(1L, "New", "Surname"));

        assertThat(saved.getFirstName()).isEqualTo("New");
        assertThat(saved.getLastName()).isEqualTo("Surname");
        assertThat(saved.getPets()).hasSize(1);
    }

    @Test
    void findByIdThrowsWhenOwnerDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void fullNameCombinesFirstAndLastName() {
        assertThat(owner(1L, "Asha", "Rao").getFullName()).isEqualTo("Asha Rao");
    }
}
