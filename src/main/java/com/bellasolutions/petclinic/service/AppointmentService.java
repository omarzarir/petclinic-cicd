package com.bellasolutions.petclinic.service;

import com.bellasolutions.petclinic.exception.ResourceNotFoundException;
import com.bellasolutions.petclinic.model.Appointment;
import com.bellasolutions.petclinic.model.AppointmentStatus;
import com.bellasolutions.petclinic.repository.AppointmentRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository repository;

    public AppointmentService(AppointmentRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Appointment> findAll() {
        return repository.findAllByOrderByAppointmentDateTimeAsc();
    }

    @Transactional(readOnly = true)
    public List<Appointment> findUpcoming() {
        return repository.findTop5ByAppointmentDateTimeAfterAndStatusOrderByAppointmentDateTimeAsc(
                LocalDateTime.now(), AppointmentStatus.SCHEDULED);
    }

    @Transactional(readOnly = true)
    public Appointment findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Appointment", id));
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }

    /** Pet and vet must already be set on the form object by the controller. */
    public Appointment save(Appointment form) {
        if (form.getId() == null) {
            return repository.save(form);
        }
        Appointment existing = findById(form.getId());
        existing.setAppointmentDateTime(form.getAppointmentDateTime());
        existing.setReason(form.getReason());
        existing.setStatus(form.getStatus());
        existing.setPet(form.getPet());
        existing.setVet(form.getVet());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
