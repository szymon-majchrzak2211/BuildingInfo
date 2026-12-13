package pl.put.poznan.buildinginfo.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import pl.put.poznan.buildinginfo.app.BuildingInfoApplication;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testy REST API na pełnym kontekście Springa (MockMvc, bez uruchamiania serwera).
 * <p>
 * Uwaga dla zespołu: testy oczekujące 501 dotyczą funkcji, które w modelu są jeszcze zaślepkami.
 * Po zaimplementowaniu funkcji w modelu zamieńcie je na test sprawdzający wynik (200 + wartość).
 */
@SpringBootTest(classes = BuildingInfoApplication.class)
@AutoConfigureMockMvc
class BuildingInfoControllerTest {

    @Autowired
    private MockMvc mvc;

    private static String building() throws Exception {
        return new String(Files.readAllBytes(Paths.get("src/test/resources/building.json")), StandardCharsets.UTF_8);
    }

    private ResultActions postJson(String url, String body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void areaOfRoomReturnsJson() throws Exception {
        postJson("/api/area?locationId=r1", building())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locationId").value("r1"))
                .andExpect(jsonPath("$.area").value(20.0));
    }

    @Test
    void cubeOfRoomReturnsJson() throws Exception {
        postJson("/api/cube?locationId=r2", building())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locationId").value("r2"))
                .andExpect(jsonPath("$.cube").value(99.4));
    }

    @Test
    void unknownLocationGives404() throws Exception {
        postJson("/api/area?locationId=nie-ma", building())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Nie znaleziono lokacji o id 'nie-ma'"));
    }

    @Test
    void malformedJsonGives400() throws Exception {
        postJson("/api/area", "{ to nie jest json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void wrongTypeGives400() throws Exception {
        postJson("/api/area?locationId=r1",
                "{\"id\":\"b1\",\"floors\":[{\"id\":\"f1\",\"rooms\":[{\"id\":\"r1\",\"area\":\"dużo\",\"cube\":1,\"heating\":1,\"light\":1}]}]}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidBuildingGives400WithFieldPath() throws Exception {
        postJson("/api/area", "{\"name\":\"bez id\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("id: pole wymagane"));
    }

    @Test
    void areaOfFloorReturnsJson() throws Exception {
        postJson("/api/area?locationId=f1", building())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locationId").value("f1"))
                .andExpect(jsonPath("$.area").value(55.5));
    }

    @Test
    void areaOfBuildingReturnsJson() throws Exception {
        postJson("/api/area", building())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locationId").value("b1"))
                .andExpect(jsonPath("$.area").value(73.5));
    }

    @Test
    void cubeOfFloorReturnsJson() throws Exception {
        postJson("/api/cube?locationId=f1", building())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locationId").value("f1"))
                .andExpect(jsonPath("$.cube").value(154.4));
    }

    @Test
    void cubeOfBuildingReturnsJson() throws Exception {
        postJson("/api/cube", building())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locationId").value("b1"))
                .andExpect(jsonPath("$.cube").value(204.8));
    }

    // --- funkcje jeszcze niezaimplementowane w modelu (zaślepki TODO) ---

    @Test
    void lightPerAreaIsNotImplementedYet() throws Exception {
        postJson("/api/light-per-area?locationId=f2", building()).andExpect(status().isNotImplemented());
    }
}
