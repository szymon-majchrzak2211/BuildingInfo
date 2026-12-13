package pl.put.poznan.buildinginfo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Budynek – kompozyt najwyższego poziomu, zawierający poziomy.
 * <p>
 * Powierzchnia jest sumą powierzchni poziomów.
 * Kubatura jest sumą kubatur poziomów.
 * Pozostałe metody obliczeniowe są zaślepkami ({@code TODO}) do uzupełnienia przez osoby odpowiedzialne za elementy #3–#5
 * rejestru produktu.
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

    /**
     * Oblicza powierzchnię budynku jako sumę powierzchni jego poziomów.
     *
     * @return powierzchnia budynku w m^2
     */
    @Override
    public float getArea() {
        float area = 0.0f;
        for (Floor floor : floors) {
            area += floor.getArea();
        }
        return area;
    }

    /**
     * Oblicza kubaturę budynku jako sumę kubatur jego poziomów.
     * Funkcja podaje wynik zaokrąglony do 1 miejsca po przecinku.
     *
     * @return kubatura budynku w m^3
     */
    @Override
    public float getCube() {
        float cube = 0.0f;
        for (Floor floor : floors) {
            cube += floor.getCube();
        }
        float rounded = Math.round(cube*10.0f)/10.0f;
        return rounded;
    }

    @Override
    public float getHeating() {
        // TODO (element #5, poza Sprintem #1).
        throw new UnsupportedOperationException("Ogrzewanie budynku (element #5) nie jest jeszcze zaimplementowane");
    }

    @Override
    public float getLight() {
        // TODO (element #4, zespół): suma getLight() poziomów.
        throw new UnsupportedOperationException("Moc oświetlenia budynku (element #4) nie jest jeszcze zaimplementowana");
    }

    @Override
    public float getLightPerArea() {
        // TODO (element #4, zespół): średnia moc oświetlenia / m^2 z poziomów.
        throw new UnsupportedOperationException("Moc oświetlenia / m^2 (element #4) nie jest jeszcze zaimplementowana");
    }
}
