package gympie.springboot.mmm.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import gympie.springboot.mmm.dto.HerbResponse;
import gympie.springboot.mmm.dto.NoteResponse;
import gympie.springboot.mmm.dto.UserAccountResponse;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.HerbCategory;
import gympie.springboot.mmm.entity.Role;
import gympie.springboot.mmm.service.HerbService;
import gympie.springboot.mmm.service.NoteService;
import gympie.springboot.mmm.service.RegistrationService;
import gympie.springboot.mmm.service.RecipeService;
import gympie.springboot.mmm.service.UseCaseService;
import gympie.springboot.mmm.service.UserManagementService;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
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
    @MockitoBean
    private RegistrationService registrationService;
    @MockitoBean
    private UserManagementService userManagementService;
    @MockitoBean
    private NoteService noteService;

    @Test
    void rendersSearchableHerbCatalogue() throws Exception {
        HerbResponse herb = new HerbResponse(1L, "Calendula", "Calendula officinalis", PlantType.HERB, HerbCategory.REMEDIAL,
                "A flowering plant.", "Check safety.", null, null, null, "https://example.test/source", List.of());
        when(herbService.findAll("skin", null, null)).thenReturn(List.of(herb));

        mockMvc.perform(get("/herbs").queryParam("search", "skin"))
                .andExpect(status().isOk())
                .andExpect(view().name("herbs/list"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Calendula")));
    }

    @Test
    void rendersSourceAndCreditLedger() throws Exception {
        mockMvc.perform(get("/sources"))
                .andExpect(status().isOk())
                .andExpect(view().name("sources"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Where thousands of plants can be read about")));
    }

    @Test
    void rendersHomeAndHerbProfileWithImageCredit() throws Exception {
        HerbResponse herb = new HerbResponse(1L, "Calendula", "Calendula officinalis", PlantType.HERB, HerbCategory.REMEDIAL,
                "A flowering plant.", "Check safety.", "https://example.test/calendula.jpg",
                "Example creator · CC0", "https://example.test/image-credit", "https://example.test/source", List.of());
        when(herbService.findAll(null, null, null)).thenReturn(List.of(herb));
        when(recipeService.findAll()).thenReturn(List.of());
        when(herbService.findById(1L)).thenReturn(herb);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("A minuscule of herb groundwork")));

        mockMvc.perform(get("/herbs/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("herbs/detail"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Example creator")));
    }

    @Test
    void rendersRemedyPage() throws Exception {
        when(recipeService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/remedies"))
                .andExpect(status().isOk())
                .andExpect(view().name("remedies/list"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Remedies, held with care")));
    }

    @Test
    @WithMockUser(username = "garden-reader")
    void rendersSimpleProfileForSignedInReader() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Hello,")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("garden-reader")));
    }

    @Test
    @WithMockUser(username = "garden-reader")
    void rendersPrivateRecordWorkspace() throws Exception {
        when(recipeService.findMine("garden-reader")).thenReturn(List.of());
        when(noteService.findMine("garden-reader")).thenReturn(List.of(new NoteResponse(1L, 2L, "Lavender", "Check source.", java.time.Instant.now())));

        mockMvc.perform(get("/my-records").with(user("garden-reader")))
                .andExpect(status().isOk())
                .andExpect(view().name("records/list"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("My remedy records")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Lavender")));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN", "USER"})
    void rendersAccountManagementTable() throws Exception {
        when(userManagementService.findAll()).thenReturn(List.of(
                new UserAccountResponse(1L, "garden-reader", "Garden Reader", "reader@example.test", Set.of(Role.USER))));

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/users/list"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Account garden")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("garden-reader")));
    }

    @Test
    void rendersAndSubmitsSignupForm() throws Exception {
        mockMvc.perform(get("/signup"))
                .andExpect(status().isOk())
                .andExpect(view().name("signup"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Create account")));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/signup")
                        .param("displayName", "Garden Reader")
                        .param("username", "garden-reader")
                        .param("email", "reader@example.test")
                        .param("password", "a-safe-password")
                        .param("confirmPassword", "a-safe-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/login?registered"));
    }
}
