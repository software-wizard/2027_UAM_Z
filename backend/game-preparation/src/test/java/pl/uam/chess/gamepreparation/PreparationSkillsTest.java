package pl.uam.chess.gamepreparation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.uam.chess.communication.GameService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PreparationSkillsTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        PreparationService service = new PreparationService(
                new DomainConverter(),
                new GameService(),
                new SkillStore());
        mockMvc = MockMvcBuilders.standaloneSetup(new PreparationController(service)).build();
    }

    @Test
    void listsEverySkill() throws Exception {
        mockMvc.perform(get("/api/preparation/skills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].name").value("A"))
                .andExpect(jsonPath("$[0].cost").value(1))
                .andExpect(jsonPath("$[0].description").value("To jest skill A, tu powinien być opis"))
                .andExpect(jsonPath("$[1].name").value("B"))
                .andExpect(jsonPath("$[1].cost").value(5))
                .andExpect(jsonPath("$[2].name").value("C"))
                .andExpect(jsonPath("$[2].cost").value(9));
    }

    @Test
    void returnsThePlayerWithOwnedSkills() throws Exception {
        mockMvc.perform(post("/api/preparation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"white\":\"Anna\",\"black\":\"Bartek\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/preparation/skills/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"color\":\"WHITE\",\"skill\":\"A\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/preparation/players/WHITE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.color").value("WHITE"))
                .andExpect(jsonPath("$.coins").value(9))
                .andExpect(jsonPath("$.skills.length()").value(1))
                .andExpect(jsonPath("$.skills[0].name").value("A"));

        mockMvc.perform(get("/api/preparation/players/BLACK"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coins").value(10))
                .andExpect(jsonPath("$.skills.length()").value(0));
    }

    @Test
    void buyChargesThePlayerThroughPrepPlayer() throws Exception {
        mockMvc.perform(post("/api/preparation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"white\":\"Anna\",\"black\":\"Bartek\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/preparation/skills/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"color\":\"WHITE\",\"skill\":\"A\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.color").value("WHITE"))
                .andExpect(jsonPath("$.coins").value(9))
                .andExpect(jsonPath("$.skills.length()").value(1))
                .andExpect(jsonPath("$.skills[0].name").value("A"))
                .andExpect(jsonPath("$.skills[0].cost").value(1));
    }

    @Test
    void buyRejectsASkillThePlayerCannotAfford() throws Exception {
        mockMvc.perform(post("/api/preparation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"white\":\"Anna\",\"black\":\"Bartek\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/preparation/skills/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"color\":\"WHITE\",\"skill\":\"C\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coins").value(1));

        mockMvc.perform(post("/api/preparation/skills/buy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"color\":\"WHITE\",\"skill\":\"B\"}"))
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
                        .content("{\"color\":\"WHITE\",\"skill\":\"A\"}"))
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
    void factoryBuildsTheThreeSkills() {
        SkillFactory factory = new SkillFactory();

        assertThat(factory.all()).extracting(Skill::getName).containsExactly("A", "B", "C");
        assertThat(factory.all()).extracting(Skill::getCost).containsExactly(1, 5, 9);
        assertThat(factory.create("B").getDescription()).isEqualTo("To jest skill B, tu powinien być opis");
    }
}
