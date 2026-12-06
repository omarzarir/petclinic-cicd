package com.bellasolutions.petclinic.service;

import com.bellasolutions.petclinic.exception.ResourceNotFoundException;
import com.bellasolutions.petclinic.model.Pet;
import com.bellasolutions.petclinic.repository.PetRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PetService {

    private final PetRepository repository;

    public PetService(PetRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Pet> findAll() {
        return repository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Pet findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pet", id));
    }

    @Transactional(readOnly = true)
    public List<Pet> search(String term) {
        return repository.findByNameContainingIgnoreCaseOrSpeciesContainingIgnoreCaseOrBreedContainingIgnoreCase(
                term, term, term);
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }

    /** The owner must already be set on the form object by the controller. */
    public Pet save(Pet form) {
        if (form.getId() == null) {
            return repository.save(form);
        }
        Pet existing = findById(form.getId());
        existing.setName(form.getName());
        existing.setSpecies(form.getSpecies());
        existing.setBreed(form.getBreed());
        existing.setBirthDate(form.getBirthDate());
        existing.setOwner(form.getOwner());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
