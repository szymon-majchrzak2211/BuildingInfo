package pl.put.poznan.buildinginfo.json;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pl.put.poznan.buildinginfo.model.Building;
import pl.put.poznan.buildinginfo.model.Floor;
import pl.put.poznan.buildinginfo.model.Room;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuildingJsonMapperTest {

    private final BuildingJsonMapper mapper = new BuildingJsonMapper();

    private Building readString(String json) throws Exception {
        return mapper.read(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void readsNestedBuildingFromFileIntoComposite() throws Exception {
        Building building;
        try (InputStream in = getClass().getResourceAsStream("/building.json")) {
            building = mapper.read(in);
        }

        assertEquals("b1", building.getID());
        assertEquals("Budynek A", building.getName());
        assertEquals(2, building.getFloors().size());

        Floor parter = building.getFloors().get(0);
        assertEquals("f1", parter.getID());
        assertEquals(2, parter.getRooms().size());

        Room r1 = parter.getRooms().get(0);
        assertEquals("r1", r1.getID());
        assertEquals(20.0f, r1.getArea());
        assertEquals(55.0f, r1.getCube());
        assertEquals(40.0f, r1.getHeating());
        assertEquals(300.0f, r1.getLight());
    }

    @Test
    void nameIsOptionalAndMissingListsAreEmpty() throws Exception {
        Building building = readString("{\"id\":\"b1\",\"floors\":[{\"id\":\"f1\"}]}");

        assertNull(building.getName());
        assertTrue(building.getFloors().get(0).getRooms().isEmpty());
    }

    @Test
    void unknownFieldsAreIgnored() throws Exception {
        Building building = readString("{\"id\":\"b1\",\"address\":\"ul. Piotrowo 3\"}");
        assertEquals("b1", building.getID());
    }

    @Test
    void missingIdIsRejectedWithPath() {
        InvalidBuildingException e = assertThrows(InvalidBuildingException.class,
                () -> readString("{\"id\":\"b1\",\"floors\":[{\"rooms\":[]}]}"));
        assertEquals("floors[0].id: pole wymagane", e.getMessage());
    }

    @Test
    void missingRoomValueIsRejectedWithPath() {
        InvalidBuildingException e = assertThrows(InvalidBuildingException.class, () -> readString(
                "{\"id\":\"b1\",\"floors\":[{\"id\":\"f1\",\"rooms\":[{\"id\":\"r1\",\"cube\":1,\"heating\":1,\"light\":1}]}]}"));
        assertEquals("floors[0].rooms[0].area: pole wymagane", e.getMessage());
    }

    @Test
    void negativeValueIsRejected() {
        InvalidBuildingException e = assertThrows(InvalidBuildingException.class, () -> readString(
                "{\"id\":\"b1\",\"floors\":[{\"id\":\"f1\",\"rooms\":[{\"id\":\"r1\",\"area\":-1,\"cube\":1,\"heating\":1,\"light\":1}]}]}"));
        assertTrue(e.getMessage().startsWith("floors[0].rooms[0].area"));
    }

    @Test
    void duplicateIdIsRejected() {
        InvalidBuildingException e = assertThrows(InvalidBuildingException.class,
                () -> readString("{\"id\":\"b1\",\"floors\":[{\"id\":\"x\"},{\"id\":\"x\"}]}"));
        assertEquals("floors[1].id: powtórzone id 'x'", e.getMessage());
    }

    @Test
    void writesResultToJsonFile(@TempDir Path dir) throws Exception {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("locationId", "r1");
        result.put("area", 20.0f);
        File out = dir.resolve("wynik.json").toFile();

        mapper.write(out, result);

        String json = new String(Files.readAllBytes(out.toPath()), StandardCharsets.UTF_8);
        assertTrue(json.contains("\"locationId\" : \"r1\""));
        assertTrue(json.contains("\"area\" : 20.0"));
    }
}
