package pl.put.poznan.buildinginfo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Budynek – kompozyt najwyższego poziomu, zawierający poziomy.
 * <p>
 * Metody obliczeniowe to na razie zaślepki ({@code TODO}) do uzupełnienia przez osoby odpowiedzialne
 * za elementy #2–#5 rejestru produktu. Dopóki zaślepka rzuca {@link UnsupportedOperationException},
 * REST API zwraca dla tej funkcji kod 501 (Not Implemented).
 */
public class Building implements Location {

    private final String id;
    private final String name;
    private final List<Floor> floors = new ArrayList<>();

    /**
     * @param id   unikalny identyfikator
     * @param name nazwa (może być {@code null})
     */
    public Building(String id, String name) {
        this.id = id;
        this.name = name;
    }

    /** @param floor poziom dodawany do budynku */
    public void addFloor(Floor floor) {
        floors.add(floor);
    }

    /** @param floor poziom usuwany z budynku */
    public void removeFloor(Floor floor) {
        floors.remove(floor);
    }

    /** @return niemodyfikowalna lista poziomów (spoza UML – potrzebna np. do wyszukiwania po id) */
    public List<Floor> getFloors() {
        return Collections.unmodifiableList(floors);
    }

    @Override
    public String getID() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public float getArea() {
        // TODO (element #2, zespół): suma getArea() poziomów.
        throw new UnsupportedOperationException("Powierzchnia budynku (element #2) nie jest jeszcze zaimplementowana");
    }

    @Override
    public float getCube() {
        // TODO (element #3, zespół): suma getCube() poziomów.
        throw new UnsupportedOperationException("Kubatura budynku (element #3) nie jest jeszcze zaimplementowana");
    }

    @Override
    public float getHeating() {
        // TODO (element #5, poza Sprintem #1).
        throw new UnsupportedOperationException("Ogrzewanie budynku (element #5) nie jest jeszcze zaimplementowane");
    }

    /**
     * Łączna moc oświetlenia budynku (element #4 rejestru produktu).
     *
     * @return suma {@link Floor#getLight()} wszystkich poziomów; {@code 0} dla budynku bez poziomów
     */
    @Override
    public float getLight() {
        float sum = 0f;
        for (Floor floor : floors) {
            sum += floor.getLight();
        }
        return sum;
    }

    /**
     * Moc oświetlenia na jednostkę powierzchni budynku (element #4 rejestru produktu).
     * <p>
     * Wyliczana jako <b>średnia arytmetyczna</b> mocy na m^2 poziomów ({@link Floor#getLightPerArea()}).
     * Poziomy, dla których moc na m^2 nie jest określona (bez pomieszczeń lub tylko z pomieszczeniami
     * o zerowej powierzchni – zob. {@link Floor#hasLightPerArea()}), są pomijane.
     * <p>
     * Przykład: poziomy o mocy 9 W/m^2 i 13 W/m^2 dają dla budynku {@code (9 + 13) / 2 = 11} W/m^2.
     *
     * @return średnia moc oświetlenia na m^2 z poziomów; {@code 0}, gdy żaden poziom nie ma
     *         pomieszczenia o niezerowej powierzchni
     */
    @Override
    public float getLightPerArea() {
        float sum = 0f;
        int count = 0;
        for (Floor floor : floors) {
            if (floor.hasLightPerArea()) {
                sum += floor.getLightPerArea();
                count++;
            }
        }
        return count == 0 ? 0f : sum / count;
    }
}
