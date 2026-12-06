package com.bellasolutions.petclinic.controller;

import com.bellasolutions.petclinic.model.Owner;
import com.bellasolutions.petclinic.service.OwnerService;
import javax.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/owners")
public class OwnerController {

    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("owners", ownerService.findAll());
        return "owners/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("owner", new Owner());
        return "owners/form";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("owner", ownerService.findById(id));
        return "owners/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("owner", ownerService.findById(id));
        return "owners/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("owner") Owner owner, BindingResult result,
                       RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "owners/form";
        }
        ownerService.save(owner);
        redirect.addFlashAttribute("message", "Owner saved successfully.");
        return "redirect:/owners";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        ownerService.delete(id);
        redirect.addFlashAttribute("message", "Owner and their pets were deleted.");
        return "redirect:/owners";
    }
}
