package com.bellasolutions.petclinic.service;

import com.bellasolutions.petclinic.exception.ResourceNotFoundException;
import com.bellasolutions.petclinic.model.Vet;
import com.bellasolutions.petclinic.repository.VetRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class VetService {

    private final VetRepository repository;

    public VetService(VetRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Vet> findAll() {
        return repository.findAllByOrderByLastNameAscFirstNameAsc();
    }

    @Transactional(readOnly = true)
    public Vet findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vet", id));
    }

    @Transactional(readOnly = true)
    public List<Vet> search(String term) {
        return repository.findByLastNameContainingIgnoreCaseOrFirstNameContainingIgnoreCaseOrSpecialtyContainingIgnoreCase(
                term, term, term);
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }

    public Vet save(Vet vet) {
        return repository.save(vet);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
        repository.flush(); // surface foreign-key violations here, not at commit time
    }
}
