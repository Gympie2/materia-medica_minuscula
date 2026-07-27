package gympie.springboot.mmm.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import gympie.springboot.mmm.dto.HerbResponse;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.service.HerbService;
import gympie.springboot.mmm.service.RecipeService;
import gympie.springboot.mmm.service.UseCaseService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WebPageController.class)
@AutoConfigureMockMvc(addFilters = false)
class WebPageControllerTests {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private HerbService herbService;
    @MockitoBean
    private UseCaseService useCaseService;
    @MockitoBean
    private RecipeService recipeService;

    @Test
    void rendersSearchableHerbCatalogue() throws Exception {
        HerbResponse herb = new HerbResponse(1L, "Calendula", "Calendula officinalis", PlantType.HERB,
                "A flowering plant.", "Check safety.", null, "https://example.test/source", List.of());
        when(herbService.findAll("skin", null)).thenReturn(List.of(herb));

        mockMvc.perform(get("/herbs").queryParam("search", "skin"))
                .andExpect(status().isOk())
                .andExpect(view().name("herbs/list"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Calendula")));
    }
}
