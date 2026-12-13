package pl.put.poznan.buildinginfo.model;

/**
 * Lokacja – wspólny interfejs wzorca <b>Kompozyt</b> (DoD 9.1), zgodny z diagramem UML (gałąź {@code uml}).
 * <p>
 * Liśćmi są pomieszczenia ({@link Room}), kompozytami poziomy ({@link Floor}) i budynki ({@link Building}).
 * Każda operacja jest wywoływana tak samo niezależnie od rodzaju lokacji – kompozyt liczy wynik na podstawie
 * swoich elementów składowych.
 */
public interface Location {

    /** @return unikalny identyfikator lokacji */
    String getID();

    /** @return nazwa lokacji lub {@code null}, jeśli nie podano (pole opcjonalne) */
    String getName();

    /** @return powierzchnia w m^2 (element #2 rejestru produktu) */
    float getArea();

    /** @return kubatura w m^3 (element #3 rejestru produktu) */
    float getCube();

    /** @return poziom zużycia energii ogrzewania (element #5 – poza Sprintem #1) */
    float getHeating();

    /** @return łączna moc oświetlenia */
    float getLight();

    /**
     * Moc oświetlenia w przeliczeniu na jednostkę powierzchni (element #4 rejestru produktu).
     * <ul>
     *     <li>{@link Room pomieszczenie} – {@code light / area};</li>
     *     <li>{@link Floor poziom} – średnia moc na m^2 pomieszczeń poziomu;</li>
     *     <li>{@link Building budynek} – średnia moc na m^2 poziomów budynku.</li>
     * </ul>
     * Lokacje o zerowej powierzchni nie mają określonej mocy na m^2: zwracają {@code 0}
     * i są pomijane przy liczeniu średnich.
     * <p>Metoda spoza UML – dodana, bo jest potrzebna do endpointu {@code /api/light-per-area}.
     *
     * @return moc oświetlenia na jednostkę powierzchni (np. W/m^2)
     */
    float getLightPerArea();
}
