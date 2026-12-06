package com.bellasolutions.petclinic.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.bellasolutions.petclinic.model.Owner;
import com.bellasolutions.petclinic.service.OwnerService;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OwnerController.class)
class OwnerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OwnerService ownerService;

    @Test
    void listShowsOwnersView() throws Exception {
        when(ownerService.findAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/owners"))
                .andExpect(status().isOk())
                .andExpect(view().name("owners/list"))
                .andExpect(model().attributeExists("owners"));
    }

    @Test
    void newFormIsDisplayed() throws Exception {
        mockMvc.perform(get("/owners/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("owners/form"));
    }

    @Test
    void invalidOwnerIsRejectedAndFormRedisplayed() throws Exception {
        mockMvc.perform(post("/owners/save")
                        .param("firstName", "")
                        .param("lastName", "")
                        .param("telephone", "abc"))
                .andExpect(status().isOk())
                .andExpect(view().name("owners/form"))
                .andExpect(model().attributeHasFieldErrors("owner", "firstName", "lastName", "telephone"));
    }

    @Test
    void validOwnerIsSavedAndUserRedirected() throws Exception {
        mockMvc.perform(post("/owners/save")
                        .param("firstName", "Asha")
                        .param("lastName", "Rao")
                        .param("telephone", "9876543210"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/owners"));

        verify(ownerService).save(any(Owner.class));
    }
}
