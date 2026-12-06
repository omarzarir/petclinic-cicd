package com.bellasolutions.petclinic.controller;

import com.bellasolutions.petclinic.model.Appointment;
import com.bellasolutions.petclinic.model.AppointmentStatus;
import com.bellasolutions.petclinic.service.AppointmentService;
import com.bellasolutions.petclinic.service.PetService;
import com.bellasolutions.petclinic.service.VetService;
import javax.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PetService petService;
    private final VetService vetService;

    public AppointmentController(AppointmentService appointmentService, PetService petService, VetService vetService) {
        this.appointmentService = appointmentService;
        this.petService = petService;
        this.vetService = vetService;
    }

    private String form(Model model, Appointment appointment, Long petId, Long vetId) {
        model.addAttribute("appointment", appointment);
        model.addAttribute("pets", petService.findAll());
        model.addAttribute("vets", vetService.findAll());
        model.addAttribute("statuses", AppointmentStatus.values());
        model.addAttribute("selectedPetId", petId);
        model.addAttribute("selectedVetId", vetId);
        return "appointments/form";
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("appointments", appointmentService.findAll());
        return "appointments/list";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long petId, Model model) {
        return form(model, new Appointment(), petId, null);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Appointment a = appointmentService.findById(id);
        return form(model, a, a.getPet().getId(), a.getVet().getId());
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("appointment") Appointment appointment, BindingResult result,
                       @RequestParam(required = false) Long petId,
                       @RequestParam(required = false) Long vetId,
                       Model model, RedirectAttributes redirect) {
        if (petId == null) {
            result.rejectValue("pet", "required", "Please select a pet");
        }
        if (vetId == null) {
            result.rejectValue("vet", "required", "Please select a doctor");
        }
        if (result.hasErrors()) {
            return form(model, appointment, petId, vetId);
        }
        appointment.setPet(petService.findById(petId));
        appointment.setVet(vetService.findById(vetId));
        appointmentService.save(appointment);
        redirect.addFlashAttribute("message", "Appointment saved successfully.");
        return "redirect:/appointments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        appointmentService.delete(id);
        redirect.addFlashAttribute("message", "Appointment deleted.");
        return "redirect:/appointments";
    }
}
