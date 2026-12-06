package com.bellasolutions.petclinic.service;

import com.bellasolutions.petclinic.exception.ResourceNotFoundException;
import com.bellasolutions.petclinic.model.Owner;
import com.bellasolutions.petclinic.repository.OwnerRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OwnerService {

    private final OwnerRepository repository;

    public OwnerService(OwnerRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Owner> findAll() {
        return repository.findAllByOrderByLastNameAscFirstNameAsc();
    }

    @Transactional(readOnly = true)
    public Owner findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Owner", id));
    }

    @Transactional(readOnly = true)
    public List<Owner> search(String term) {
        return repository.findByLastNameContainingIgnoreCaseOrFirstNameContainingIgnoreCase(term, term);
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }

    /** Creates a new owner, or copies the form fields onto the stored owner so its pets are never lost. */
    public Owner save(Owner form) {
        if (form.getId() == null) {
            return repository.save(form);
        }
        Owner existing = findById(form.getId());
        existing.setFirstName(form.getFirstName());
        existing.setLastName(form.getLastName());
        existing.setAddress(form.getAddress());
        existing.setCity(form.getCity());
        existing.setTelephone(form.getTelephone());
        existing.setEmail(form.getEmail());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
