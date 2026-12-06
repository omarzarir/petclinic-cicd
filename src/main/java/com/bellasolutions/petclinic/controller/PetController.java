package com.bellasolutions.petclinic.controller;

import com.bellasolutions.petclinic.model.Pet;
import com.bellasolutions.petclinic.service.OwnerService;
import com.bellasolutions.petclinic.service.PetService;
import javax.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pets")
public class PetController {

    private final PetService petService;
    private final OwnerService ownerService;

    public PetController(PetService petService, OwnerService ownerService) {
        this.petService = petService;
        this.ownerService = ownerService;
    }

    private String form(Model model, Pet pet, Long selectedOwnerId) {
        model.addAttribute("pet", pet);
        model.addAttribute("owners", ownerService.findAll());
        model.addAttribute("selectedOwnerId", selectedOwnerId);
        return "pets/form";
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pets", petService.findAll());
        return "pets/list";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long ownerId, Model model) {
        return form(model, new Pet(), ownerId);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Pet pet = petService.findById(id);
        return form(model, pet, pet.getOwner().getId());
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("pet") Pet pet, BindingResult result,
                       @RequestParam(required = false) Long ownerId,
                       Model model, RedirectAttributes redirect) {
        if (ownerId == null) {
            result.rejectValue("owner", "required", "Please select an owner");
        }
        if (result.hasErrors()) {
            return form(model, pet, ownerId);
        }
        pet.setOwner(ownerService.findById(ownerId));
        petService.save(pet);
        redirect.addFlashAttribute("message", "Pet saved successfully.");
        return "redirect:/pets";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        petService.delete(id);
        redirect.addFlashAttribute("message", "Pet and its visits/appointments were deleted.");
        return "redirect:/pets";
    }
}
