package com.bellasolutions.petclinic.controller;

import com.bellasolutions.petclinic.model.Vet;
import com.bellasolutions.petclinic.service.VetService;
import javax.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vets")
public class VetController {

    private final VetService vetService;

    public VetController(VetService vetService) {
        this.vetService = vetService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("vets", vetService.findAll());
        return "vets/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("vet", new Vet());
        return "vets/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("vet", vetService.findById(id));
        return "vets/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("vet") Vet vet, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "vets/form";
        }
        vetService.save(vet);
        redirect.addFlashAttribute("message", "Veterinary doctor saved successfully.");
        return "redirect:/vets";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            vetService.delete(id);
            redirect.addFlashAttribute("message", "Veterinary doctor deleted.");
        } catch (DataIntegrityViolationException ex) {
            redirect.addFlashAttribute("error",
                    "This doctor is referenced by visits or appointments. Reassign or delete those first.");
        }
        return "redirect:/vets";
    }
}
