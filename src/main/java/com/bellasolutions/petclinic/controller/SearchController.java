package com.bellasolutions.petclinic.controller;

import com.bellasolutions.petclinic.service.OwnerService;
import com.bellasolutions.petclinic.service.PetService;
import com.bellasolutions.petclinic.service.VetService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SearchController {

    private final OwnerService ownerService;
    private final PetService petService;
    private final VetService vetService;

    public SearchController(OwnerService ownerService, PetService petService, VetService vetService) {
        this.ownerService = ownerService;
        this.petService = petService;
        this.vetService = vetService;
    }

    @GetMapping("/search")
    public String search(@RequestParam(name = "q", required = false, defaultValue = "") String q, Model model) {
        String term = q.trim();
        model.addAttribute("q", term);
        if (!term.isEmpty()) {
            model.addAttribute("owners", ownerService.search(term));
            model.addAttribute("pets", petService.search(term));
            model.addAttribute("vets", vetService.search(term));
        }
        return "search";
    }
}
