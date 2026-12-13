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

    /**
     * Moc oświetlenia na jednostkę powierzchni pomieszczenia (element #4 rejestru produktu).
     * <p>
     * Wyliczana jako {@code light / area}. Dla pomieszczenia o zerowej powierzchni moc na m^2
     * nie jest określona – metoda zwraca wtedy {@code 0}, a pomieszczenie jest pomijane przy
     * liczeniu średniej dla poziomu (zob. {@link #hasArea()}).
     *
     * @return moc oświetlenia na m^2 lub {@code 0}, gdy powierzchnia wynosi {@code 0}
     */
    @Override
    public float getLightPerArea() {
        if (!hasArea()) {
            return 0f;
        }
        return light / area;
    }

    /**
     * Sprawdza, czy pomieszczenie ma niezerową powierzchnię, czyli czy da się dla niego
     * wyznaczyć moc oświetlenia na m^2.
     *
     * @return {@code true}, gdy {@code area > 0}
     */
    public boolean hasArea() {
        return area > 0;
    }
}
