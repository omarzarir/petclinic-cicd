package com.bellasolutions.petclinic.service;

import com.bellasolutions.petclinic.exception.ResourceNotFoundException;
import com.bellasolutions.petclinic.model.Visit;
import com.bellasolutions.petclinic.repository.VisitRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class VisitService {

    private final VisitRepository repository;

    public VisitService(VisitRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Visit> findAll() {
        return repository.findAllByOrderByVisitDateDesc();
    }

    @Transactional(readOnly = true)
    public List<Visit> findRecent() {
        return repository.findTop5ByOrderByVisitDateDesc();
    }

    @Transactional(readOnly = true)
    public Visit findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Visit", id));
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }

    /** Pet (and optional vet) must already be set on the form object by the controller. */
    public Visit save(Visit form) {
        if (form.getId() == null) {
            return repository.save(form);
        }
        Visit existing = findById(form.getId());
        existing.setVisitDate(form.getVisitDate());
        existing.setDescription(form.getDescription());
        existing.setPet(form.getPet());
        existing.setVet(form.getVet());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
