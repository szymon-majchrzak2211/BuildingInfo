package pl.put.poznan.buildinginfo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Poziom (kondygnacja) – kompozyt zawierający pomieszczenia.
 * <p>
 * Metody obliczeniowe to na razie zaślepki ({@code TODO}) do uzupełnienia przez osoby odpowiedzialne
 * za elementy #2–#5 rejestru produktu. Dopóki zaślepka rzuca {@link UnsupportedOperationException},
 * REST API zwraca dla tej funkcji kod 501 (Not Implemented).
 */
public class Floor implements Location {

    private final String id;
    private final String name;
    private final List<Room> rooms = new ArrayList<>();

    /**
     * @param id   unikalny identyfikator
     * @param name nazwa (może być {@code null})
     */
    public Floor(String id, String name) {
        this.id = id;
        this.name = name;
    }

    /** @param room pomieszczenie dodawane do poziomu */
    public void addRoom(Room room) {
        rooms.add(room);
    }

    /** @param room pomieszczenie usuwane z poziomu */
    public void removeRoom(Room room) {
        rooms.remove(room);
    }

    /** @return niemodyfikowalna lista pomieszczeń (spoza UML – potrzebna np. do wyszukiwania po id) */
    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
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
        // TODO (element #2, zespół): suma getArea() pomieszczeń.
        throw new UnsupportedOperationException("Powierzchnia poziomu (element #2) nie jest jeszcze zaimplementowana");
    }

    @Override
    public float getCube() {
        // TODO (element #3, zespół): suma getCube() pomieszczeń.
        throw new UnsupportedOperationException("Kubatura poziomu (element #3) nie jest jeszcze zaimplementowana");
    }

    @Override
    public float getHeating() {
        // TODO (element #5, poza Sprintem #1).
        throw new UnsupportedOperationException("Ogrzewanie poziomu (element #5) nie jest jeszcze zaimplementowane");
    }

    @Override
    public float getLight() {
        // TODO (element #4, zespół): suma getLight() pomieszczeń.
        throw new UnsupportedOperationException("Moc oświetlenia poziomu (element #4) nie jest jeszcze zaimplementowana");
    }

    @Override
    public float getLightPerArea() {
        // TODO (element #4, zespół): średnia moc oświetlenia / m^2 na poziomie.
        throw new UnsupportedOperationException("Moc oświetlenia / m^2 (element #4) nie jest jeszcze zaimplementowana");
    }
}
