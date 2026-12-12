package pl.put.poznan.buildinginfo.json;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import pl.put.poznan.buildinginfo.model.Building;
import pl.put.poznan.buildinginfo.model.Floor;
import pl.put.poznan.buildinginfo.model.Room;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Wczytywanie budynku z JSON-a i zapis wyników do JSON-a.
 * <p>
 * Klasa obsługuje oba warianty z planu sprintu:
 * <ul>
 *     <li><b>REST</b> – kontroler dostaje {@link BuildingDto} z ciała żądania i wywołuje {@link #toModel(BuildingDto)};</li>
 *     <li><b>pliki .json</b> – {@link #read(File)} / {@link #read(InputStream)} oraz {@link #write(File, Object)}.</li>
 * </ul>
 * Przy zamianie na model sprawdzana jest poprawność danych; błędy zgłaszane są jako
 * {@link InvalidBuildingException} ze ścieżką do błędnego pola, np. {@code floors[0].rooms[1].area}.
 * <p>
 * Przykład użycia poza Springiem:
 * <pre>
 * BuildingJsonMapper mapper = new BuildingJsonMapper();
 * Building building = mapper.read(new File("examples/building.json"));
 * mapper.write(new File("wynik.json"), Map.of("area", 120.0));
 * </pre>
 */
@Component
public class BuildingJsonMapper {

    private static final Logger logger = LoggerFactory.getLogger(BuildingJsonMapper.class);

    private final ObjectMapper objectMapper;

    /** Tworzy mapper z własnym, skonfigurowanym {@link ObjectMapper} (nieznane pola JSON są ignorowane). */
    public BuildingJsonMapper() {
        this.objectMapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Wczytuje budynek z pliku .json i zamienia go na model obiektowy.
     *
     * @param file plik z budynkiem w formacie JSON
     * @return budynek jako kompozyt lokacji
     * @throws IOException              gdy pliku nie da się odczytać lub nie jest poprawnym JSON-em
     * @throws InvalidBuildingException gdy JSON nie opisuje poprawnego budynku
     */
    public Building read(File file) throws IOException {
        logger.info("Reading building from file {}", file);
        return toModel(objectMapper.readValue(file, BuildingDto.class));
    }

    /**
     * Wczytuje budynek ze strumienia JSON i zamienia go na model obiektowy.
     *
     * @param in strumień z budynkiem w formacie JSON
     * @return budynek jako kompozyt lokacji
     * @throws IOException              gdy strumień nie zawiera poprawnego JSON-a
     * @throws InvalidBuildingException gdy JSON nie opisuje poprawnego budynku
     */
    public Building read(InputStream in) throws IOException {
        logger.info("Reading building from stream");
        return toModel(objectMapper.readValue(in, BuildingDto.class));
    }

    /**
     * Zapisuje dowolny obiekt (np. wynik obliczeń) do pliku .json.
     *
     * @param file  plik docelowy (zostanie nadpisany)
     * @param value obiekt do zapisania
     * @throws IOException gdy zapis się nie powiedzie
     */
    public void write(File file, Object value) throws IOException {
        logger.info("Writing result to file {}", file);
        objectMapper.writeValue(file, value);
    }

    /**
     * Zamienia obiekt na tekst JSON.
     *
     * @param value obiekt do zamiany
     * @return JSON jako tekst
     * @throws IOException gdy obiektu nie da się zserializować
     */
    public String writeToString(Object value) throws IOException {
        return objectMapper.writeValueAsString(value);
    }

    /**
     * Zamienia budynek w postaci JSON na model obiektowy (Kompozyt) i sprawdza poprawność danych.
     * Brak listy {@code floors}/{@code rooms} oznacza listę pustą.
     *
     * @param dto budynek wczytany z JSON-a
     * @return budynek jako kompozyt lokacji
     * @throws InvalidBuildingException gdy brakuje wymaganego pola, wartość liczbowa jest ujemna
     *                                  albo {@code id} się powtarza
     */
    public Building toModel(BuildingDto dto) {
        if (dto == null) {
            throw new InvalidBuildingException("Brak budynku w danych wejściowych");
        }
        Set<String> ids = new HashSet<>();
        Building building = new Building(requireId(dto.id, "id", ids), dto.name);

        List<FloorDto> floors = orEmpty(dto.floors);
        for (int f = 0; f < floors.size(); f++) {
            FloorDto floorDto = floors.get(f);
            String floorPath = "floors[" + f + "]";
            if (floorDto == null) {
                throw new InvalidBuildingException(floorPath + ": poziom nie może być null");
            }
            Floor floor = new Floor(requireId(floorDto.id, floorPath + ".id", ids), floorDto.name);

            List<RoomDto> rooms = orEmpty(floorDto.rooms);
            for (int r = 0; r < rooms.size(); r++) {
                floor.addRoom(toRoom(rooms.get(r), floorPath + ".rooms[" + r + "]", ids));
            }
            building.addFloor(floor);
        }

        logger.debug("Built building model id={} ({} floors, {} locations in total)",
                building.getID(), building.getFloors().size(), ids.size());
        return building;
    }

    private Room toRoom(RoomDto dto, String path, Set<String> ids) {
        if (dto == null) {
            throw new InvalidBuildingException(path + ": pomieszczenie nie może być null");
        }
        return new Room(
                requireId(dto.id, path + ".id", ids),
                dto.name,
                requireNonNegative(dto.area, path + ".area"),
                requireNonNegative(dto.cube, path + ".cube"),
                requireNonNegative(dto.heating, path + ".heating"),
                requireNonNegative(dto.light, path + ".light"));
    }

    private static String requireId(String id, String path, Set<String> ids) {
        if (id == null || id.trim().isEmpty()) {
            throw new InvalidBuildingException(path + ": pole wymagane");
        }
        if (!ids.add(id)) {
            throw new InvalidBuildingException(path + ": powtórzone id '" + id + "'");
        }
        return id;
    }

    private static float requireNonNegative(Float value, String path) {
        if (value == null) {
            throw new InvalidBuildingException(path + ": pole wymagane");
        }
        if (value < 0 || value.isNaN()) {
            throw new InvalidBuildingException(path + ": wartość nie może być ujemna");
        }
        return value;
    }

    private static <T> List<T> orEmpty(List<T> list) {
        return list == null ? Collections.emptyList() : list;
    }
}
