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
     * Moc oświetlenia na m^2 (element #4 rejestru produktu).
     * Pomieszczenie: light / area; poziom: średnia z pomieszczeń; budynek: średnia z poziomów.
     * <p>Metoda spoza UML – dodana, bo jest potrzebna do endpointu {@code /api/light-per-area}.
     *
     * @return moc oświetlenia na jednostkę powierzchni
     */
    float getLightPerArea();
}
