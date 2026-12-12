package pl.put.poznan.buildinginfo.json;

import java.util.List;

/**
 * Poziom w postaci JSON: <pre>{ "id": "f1", "name": "...", "rooms": [ ... ] }</pre>
 */
public class FloorDto {
    public String id;
    public String name;
    public List<RoomDto> rooms;
}
