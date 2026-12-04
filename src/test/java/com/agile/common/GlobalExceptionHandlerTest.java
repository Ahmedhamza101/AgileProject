package com.agile.common;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Teste le handler sans contexte Spring, sur un contrôleur factice. */
class GlobalExceptionHandlerTest {

    record Demande(@NotBlank(message = "obligatoire") String nom) {
    }

    @RestController
    static class FakeController {
        @GetMapping("/introuvable")
        void introuvable() {
            throw ApiException.notFound("Projet introuvable");
        }

        @GetMapping("/panne")
        void panne() {
            throw new IllegalStateException("détail interne");
        }

        @PostMapping("/valider")
        void valider(@Valid @RequestBody Demande demande) {
        }
    }

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new FakeController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void apiExceptionDonneSonStatutEtSonMessage() throws Exception {
        mvc.perform(get("/introuvable"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Projet introuvable"))
                .andExpect(jsonPath("$.path").value("/introuvable"));
    }

    @Test
    void validationDonne400AvecErreursParChamp() throws Exception {
        mvc.perform(post("/valider").contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.nom").value("obligatoire"));
    }

    @Test
    void corpsIllisibleDonne400() throws Exception {
        mvc.perform(post("/valider").contentType(MediaType.APPLICATION_JSON).content("{pas du json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void erreurInattendueDonne500SansDetailInterne() throws Exception {
        mvc.perform(get("/panne"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Erreur interne du serveur"));
    }
}
