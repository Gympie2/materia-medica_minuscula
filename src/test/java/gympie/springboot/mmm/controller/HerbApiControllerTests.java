package gympie.springboot.mmm.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import gympie.springboot.mmm.controller.api.HerbApiController;
import gympie.springboot.mmm.config.CredentialAwareAuthenticationFailureHandler;
import gympie.springboot.mmm.config.SecurityConfig;
import gympie.springboot.mmm.dto.HerbResponse;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.HerbCategory;
import gympie.springboot.mmm.service.HerbService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HerbApiController.class)
@AutoConfigureMockMvc
@Import(SecurityConfig.class)
class HerbApiControllerTests {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private HerbService herbService;
    @MockitoBean
    private CredentialAwareAuthenticationFailureHandler failureHandler;

    @Test
    void returnsSearchResultsAsJson() throws Exception {
        HerbResponse herb = new HerbResponse(1L, "Calendula", "Calendula officinalis", PlantType.HERB, HerbCategory.REMEDIAL,
                "A flowering plant.", "Check safety.", null, null, null, "https://example.test/source", List.of());
        when(herbService.findAll("skin", null, null)).thenReturn(List.of(herb));

        mockMvc.perform(get("/api/herbs").queryParam("search", "skin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].commonName").value("Calendula"))
                .andExpect(jsonPath("$[0].scientificName").value("Calendula officinalis"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCannotCreateSharedHerbs() throws Exception {
        mockMvc.perform(post("/api/herbs").with(SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(validHerbJson()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN", "USER"})
    void administratorCanCreateSharedHerbs() throws Exception {
        HerbResponse created = new HerbResponse(9L, "Calendula", "Calendula officinalis", PlantType.HERB,
                HerbCategory.REMEDIAL, "A flowering plant.", "Check safety.", "https://example.test/image.jpg",
                "Example creator", "https://example.test/credit", "https://example.test/source", List.of());
        when(herbService.create(any())).thenReturn(created);

        mockMvc.perform(post("/api/herbs").with(SecurityMockMvcRequestPostProcessors.csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(validHerbJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(9));
    }

    private String validHerbJson() {
        return """
                {"commonName":"Calendula","scientificName":"Calendula officinalis","plantType":"HERB",
                "category":"REMEDIAL","description":"A flowering plant.","safetySummary":"Check safety.",
                "imageUrl":"https://example.test/image.jpg","imageCredit":"Example creator",
                "imageCreditUrl":"https://example.test/credit","primarySourceUrl":"https://example.test/source",
                "useCaseIds":[1]}
                """;
    }
}
