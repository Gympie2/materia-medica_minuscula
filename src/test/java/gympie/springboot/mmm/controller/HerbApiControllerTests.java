package gympie.springboot.mmm.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import gympie.springboot.mmm.controller.api.HerbApiController;
import gympie.springboot.mmm.dto.HerbResponse;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.HerbCategory;
import gympie.springboot.mmm.service.HerbService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HerbApiController.class)
@AutoConfigureMockMvc(addFilters = false)
class HerbApiControllerTests {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private HerbService herbService;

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
}
