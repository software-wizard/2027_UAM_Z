package pl.uam.chess.gamepreparation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PreparationSkillsTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        PreparationService service = new PreparationService((white, black) -> {}, new SkillStore());
        mockMvc = MockMvcBuilders.standaloneSetup(new PreparationController(service)).build();
    }

    @Test
    void listsEverySkill() throws Exception {
        mockMvc.perform(get("/api/preparation/skills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("WHAT_CLICKED"))
                .andExpect(jsonPath("$[0].cost").value(1))
                .andExpect(jsonPath("$[0].energyCost").value(1))
                .andExpect(jsonPath("$[0].description").value("Pokazuje kliknięte pole. Kosztuje 1 energii i zajmuje turę."));
    }

    @Test
    void returnsThePlayerWithOwnedSkills() throws Exception {
        mockMvc.perform(post("/api/preparation/open")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"white\":\"Anna\",\"black\":\"Bartek\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/preparation/skills/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"color\":\"WHITE\",\"skill\":\"WHAT_CLICKED\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/preparation/players/WHITE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.color").value("WHITE"))
                .andExpect(jsonPath("$.coins").value(9))
                .andExpect(jsonPath("$.skills.length()").value(1))
                .andExpect(jsonPath("$.skills[0].name").value("WHAT_CLICKED"));

        mockMvc.perform(get("/api/preparation/players/BLACK"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coins").value(10))
                .andExpect(jsonPath("$.skills.length()").value(0));
    }

    @Test
    void buyChargesThePlayerThroughPrepPlayer() throws Exception {
        mockMvc.perform(post("/api/preparation/open")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"white\":\"Anna\",\"black\":\"Bartek\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/preparation/skills/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"color\":\"WHITE\",\"skill\":\"WHAT_CLICKED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.color").value("WHITE"))
                .andExpect(jsonPath("$.coins").value(9))
                .andExpect(jsonPath("$.skills.length()").value(1))
                .andExpect(jsonPath("$.skills[0].name").value("WHAT_CLICKED"))
                .andExpect(jsonPath("$.skills[0].cost").value(1));
    }

    @Test
    void buyRejectsASkillThePlayerCannotAfford() throws Exception {
        mockMvc.perform(post("/api/preparation/open")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"white\":\"Anna\",\"black\":\"Bartek\"}"))
                .andExpect(status().isOk());

        for (int bought = 0; bought < PreparationService.STARTING_COINS; bought++) {
            mockMvc.perform(post("/api/preparation/skills/buy")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"color\":\"WHITE\",\"skill\":\"WHAT_CLICKED\"}"))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(post("/api/preparation/skills/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"color\":\"WHITE\",\"skill\":\"WHAT_CLICKED\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void finishingPreparationKeepsBoughtSkills() throws Exception {
        mockMvc.perform(post("/api/preparation/open")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"white\":\"Anna\",\"black\":\"Bartek\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/preparation/skills/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"color\":\"WHITE\",\"skill\":\"WHAT_CLICKED\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/preparation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"white\":\"Anna\",\"black\":\"Bartek\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("/game"));

        mockMvc.perform(get("/api/preparation/players/WHITE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coins").value(9))
                .andExpect(jsonPath("$.skills.length()").value(1));
    }

    @Test
    void factoryBuildsTheCatalog() {
        SkillFactory factory = new SkillFactory();

        assertThat(factory.all()).extracting(Skill::getName).containsExactly("WHAT_CLICKED");
        assertThat(factory.all()).extracting(Skill::getCost).containsExactly(1);
        assertThat(factory.all()).extracting(Skill::getEnergyCost).containsExactly(1);
        assertThat(factory.create("WHAT_CLICKED").getDescription())
                .isEqualTo("Pokazuje kliknięte pole. Kosztuje 1 energii i zajmuje turę.");
        assertThat(factory.create("WHAT_CLICKED").getEnergyCost()).isEqualTo(1);
    }
}
