package com.bellasolutions.petclinic.repository;

import com.bellasolutions.petclinic.model.Appointment;
import com.bellasolutions.petclinic.model.AppointmentStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findAllByOrderByAppointmentDateTimeAsc();
    List<Appointment> findTop5ByAppointmentDateTimeAfterAndStatusOrderByAppointmentDateTimeAsc(
            LocalDateTime after, AppointmentStatus status);
}
