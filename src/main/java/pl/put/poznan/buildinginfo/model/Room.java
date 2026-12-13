package pl.put.poznan.buildinginfo.model;

/**
 * Pomieszczenie – liść wzorca Kompozyt. Przechowuje dane wejściowe: powierzchnię, kubaturę,
 * ogrzewanie i moc oświetlenia.
 */
public class Room implements Location {

    private final String id;
    private final String name;
    private final float area;
    private final float cube;
    private final float heating;
    private final float light;

    /**
     * @param id      unikalny identyfikator
     * @param name    nazwa (może być {@code null})
     * @param area    powierzchnia w m^2
     * @param cube    kubatura w m^3
     * @param heating poziom zużycia energii ogrzewania
     * @param light   łączna moc oświetlenia
     */
    public Room(String id, String name, float area, float cube, float heating, float light) {
        this.id = id;
        this.name = name;
        this.area = area;
        this.cube = cube;
        this.heating = heating;
        this.light = light;
    }

    @Override
    public String getID() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    /**
     * Zwraca powierzchnię pomieszczenia.
     *
     * @return powierzchnia pomieszczenia w m^2
     */
    @Override
    public float getArea() {
        return area;
    }

    /**
     * Zwraca kubaturę pomieszczenia.
     *
     * @return kubatura pomieszczenia w m^3
     */
    @Override
    public float getCube() {
        return cube;
    }

    @Override
    public float getHeating() {
        return heating;
    }

    @Override
    public float getLight() {
        return light;
    }

    @Override
    public float getLightPerArea() {
        // TODO (element #4, zespół): light / area dla pomieszczenia (uwaga na area == 0).
        throw new UnsupportedOperationException("Moc oświetlenia / m^2 (element #4) nie jest jeszcze zaimplementowana");
    }
}
