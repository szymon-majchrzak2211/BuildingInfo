package pl.put.poznan.buildinginfo.json;

import java.util.List;

/**
 * Budynek w postaci JSON (obiekt transferowy). Odpowiada strukturze:
 * <pre>{ "id": "b1", "name": "...", "floors": [ ... ] }</pre>
 * Zamieniany na model obiektowy przez {@link BuildingJsonMapper#toModel(BuildingDto)}.
 */
public class BuildingDto {
    public String id;
    public String name;
    public List<FloorDto> floors;
}
