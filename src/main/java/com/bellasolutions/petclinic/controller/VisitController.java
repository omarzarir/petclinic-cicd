package com.bellasolutions.petclinic.controller;

import com.bellasolutions.petclinic.model.Visit;
import com.bellasolutions.petclinic.service.PetService;
import com.bellasolutions.petclinic.service.VetService;
import com.bellasolutions.petclinic.service.VisitService;
import javax.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/visits")
public class VisitController {

    private final VisitService visitService;
    private final PetService petService;
    private final VetService vetService;

    public VisitController(VisitService visitService, PetService petService, VetService vetService) {
        this.visitService = visitService;
        this.petService = petService;
        this.vetService = vetService;
    }

    private String form(Model model, Visit visit, Long petId, Long vetId) {
        model.addAttribute("visit", visit);
        model.addAttribute("pets", petService.findAll());
        model.addAttribute("vets", vetService.findAll());
        model.addAttribute("selectedPetId", petId);
        model.addAttribute("selectedVetId", vetId);
        return "visits/form";
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("visits", visitService.findAll());
        return "visits/list";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long petId, Model model) {
        return form(model, new Visit(), petId, null);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Visit visit = visitService.findById(id);
        return form(model, visit, visit.getPet().getId(), visit.getVet() == null ? null : visit.getVet().getId());
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("visit") Visit visit, BindingResult result,
                       @RequestParam(required = false) Long petId,
                       @RequestParam(required = false) Long vetId,
                       Model model, RedirectAttributes redirect) {
        if (petId == null) {
            result.rejectValue("pet", "required", "Please select a pet");
        }
        if (result.hasErrors()) {
            return form(model, visit, petId, vetId);
        }
        visit.setPet(petService.findById(petId));
        visit.setVet(vetId == null ? null : vetService.findById(vetId));
        visitService.save(visit);
        redirect.addFlashAttribute("message", "Clinic visit saved successfully.");
        return "redirect:/visits";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        visitService.delete(id);
        redirect.addFlashAttribute("message", "Clinic visit deleted.");
        return "redirect:/visits";
    }
}
