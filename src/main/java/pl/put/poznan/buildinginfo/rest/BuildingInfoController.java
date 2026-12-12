package pl.put.poznan.buildinginfo.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.buildinginfo.json.BuildingDto;
import pl.put.poznan.buildinginfo.json.BuildingJsonMapper;
import pl.put.poznan.buildinginfo.model.Building;
import pl.put.poznan.buildinginfo.model.Location;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Kontroler REST API aplikacji BuildingInfo (element #1 rejestru produktu).
 * <p>
 * API jest <b>bezstanowe</b>: każde żądanie niesie w ciele cały budynek w formacie JSON
 * (budynek → {@code floors} → {@code rooms}), dlatego wszystkie funkcje są wywoływane metodą {@code POST}.
 * Ciało żądania jest zamieniane na model obiektowy (wzorzec Kompozyt, {@link Location}) przez
 * {@link BuildingJsonMapper}, a następnie wywoływana jest odpowiednia metoda modelu dla wybranej lokacji.
 * Kontroler nie zawiera logiki obliczeń – deleguje ją do modelu.
 *
 * <h2>Endpointy</h2>
 * <table border="1">
 *     <caption>Funkcje dostępne przez REST</caption>
 *     <tr><th>Funkcja</th><th>Żądanie</th><th>Odpowiedź</th></tr>
 *     <tr><td>Powierzchnia (#2)</td><td>{@code POST /api/area?locationId=}</td>
 *         <td>{@code {"locationId":"f1","area":120.0}}</td></tr>
 *     <tr><td>Kubatura (#3)</td><td>{@code POST /api/cube?locationId=}</td>
 *         <td>{@code {"locationId":"f1","cube":300.0}}</td></tr>
 *     <tr><td>Oświetlenie / m^2 (#4)</td><td>{@code POST /api/light-per-area?locationId=}</td>
 *         <td>{@code {"locationId":"f1","lightPerArea":12.5}}</td></tr>
 * </table>
 * Parametr {@code locationId} jest opcjonalny – gdy go brak, obliczenia dotyczą całego budynku.
 *
 * <h2>Błędy</h2>
 * Obsługiwane przez {@link RestExceptionHandler}: 400 – niepoprawny JSON lub dane budynku,
 * 404 – nieznane {@code locationId}, 501 – funkcja jeszcze niezaimplementowana w modelu.
 *
 * <h2>Logowanie (SLF4J)</h2>
 * INFO – wywołanie endpointu; DEBUG – parametry i wynik.
 */
@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class BuildingInfoController {

    private static final Logger logger = LoggerFactory.getLogger(BuildingInfoController.class);

    private final BuildingJsonMapper mapper;

    /**
     * @param mapper mapper zamieniający JSON z ciała żądania na model obiektowy (wstrzykiwany przez Springa)
     */
    public BuildingInfoController(BuildingJsonMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Łączna powierzchnia lokacji w m^2 (element #2).
     *
     * @param building   budynek w formacie JSON (ciało żądania)
     * @param locationId id budynku, poziomu lub pomieszczenia; brak = cały budynek
     * @return {@code {"locationId": ..., "area": ...}}
     */
    @PostMapping("/area")
    public Map<String, Object> area(@RequestBody BuildingDto building,
                                    @RequestParam(required = false) String locationId) {
        return calculate("area", building, locationId, Location::getArea);
    }

    /**
     * Łączna kubatura lokacji w m^3 (element #3).
     *
     * @param building   budynek w formacie JSON (ciało żądania)
     * @param locationId id budynku, poziomu lub pomieszczenia; brak = cały budynek
     * @return {@code {"locationId": ..., "cube": ...}}
     */
    @PostMapping("/cube")
    public Map<String, Object> cube(@RequestBody BuildingDto building,
                                    @RequestParam(required = false) String locationId) {
        return calculate("cube", building, locationId, Location::getCube);
    }

    /**
     * Moc oświetlenia na m^2 (element #4): dla poziomu średnia z pomieszczeń, dla budynku średnia z poziomów.
     *
     * @param building   budynek w formacie JSON (ciało żądania)
     * @param locationId id budynku, poziomu lub pomieszczenia; brak = cały budynek
     * @return {@code {"locationId": ..., "lightPerArea": ...}}
     */
    @PostMapping("/light-per-area")
    public Map<String, Object> lightPerArea(@RequestBody BuildingDto building,
                                            @RequestParam(required = false) String locationId) {
        return calculate("lightPerArea", building, locationId, Location::getLightPerArea);
    }

    /**
     * Wspólny przebieg każdego endpointu: JSON → model → wyszukanie lokacji → obliczenie → odpowiedź.
     * Nowe funkcje (np. #5 ogrzewanie) dodaje się jako kolejną metodę z {@code @PostMapping},
     * która wywołuje tę metodę z odpowiednią operacją modelu.
     *
     * @param resultName nazwa pola z wynikiem w odpowiedzi JSON
     * @param dto        budynek z ciała żądania
     * @param locationId id lokacji lub {@code null} (cały budynek)
     * @param operation  operacja modelu wywoływana na znalezionej lokacji
     * @return odpowiedź {@code {"locationId": ..., resultName: wynik}}
     */
    private Map<String, Object> calculate(String resultName, BuildingDto dto, String locationId,
                                          Function<Location, Float> operation) {
        logger.info("Request {} for location {}", resultName, locationId == null ? "(whole building)" : locationId);

        Building building = mapper.toModel(dto);
        Location location = LocationFinder.find(building, locationId);
        Float value = operation.apply(location);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("locationId", location.getID());
        response.put(resultName, value);
        logger.debug("Result {} for location {}: {}", resultName, location.getID(), value);
        return response;
    }
}
