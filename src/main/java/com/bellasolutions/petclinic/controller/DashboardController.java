package com.bellasolutions.petclinic.controller;

import com.bellasolutions.petclinic.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final OwnerService ownerService;
    private final PetService petService;
    private final VetService vetService;
    private final VisitService visitService;
    private final AppointmentService appointmentService;

    public DashboardController(OwnerService ownerService, PetService petService, VetService vetService,
                               VisitService visitService, AppointmentService appointmentService) {
        this.ownerService = ownerService;
        this.petService = petService;
        this.vetService = vetService;
        this.visitService = visitService;
        this.appointmentService = appointmentService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("ownerCount", ownerService.count());
        model.addAttribute("petCount", petService.count());
        model.addAttribute("vetCount", vetService.count());
        model.addAttribute("visitCount", visitService.count());
        model.addAttribute("appointmentCount", appointmentService.count());
        model.addAttribute("recentVisits", visitService.findRecent());
        model.addAttribute("upcomingAppointments", appointmentService.findUpcoming());
        return "dashboard";
    }
}
