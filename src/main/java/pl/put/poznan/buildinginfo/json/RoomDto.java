package pl.put.poznan.buildinginfo.json;

/**
 * Pomieszczenie w postaci JSON:
 * <pre>{ "id": "r1", "name": "...", "area": 20.0, "cube": 55.0, "heating": 40.0, "light": 300.0 }</pre>
 * Pola liczbowe są typu obiektowego, żeby dało się wykryć ich brak (→ błąd 400).
 */
public class RoomDto {
    public String id;
    public String name;
    public Float area;
    public Float cube;
    public Float heating;
    public Float light;
}
