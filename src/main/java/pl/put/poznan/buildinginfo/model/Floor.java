package pl.put.poznan.buildinginfo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Poziom (kondygnacja) – kompozyt zawierający pomieszczenia.
 * <p>
 * Powierzchnia jest sumą powierzchni pomieszczeń.
 * Kubatura jest sumą kubatur poziomów.
 * Pozostałe metody obliczeniowe sązaślepkami ({@code TODO}) do uzupełnienia przez osoby odpowiedzialne za elementy #3–#5
 * rejestru produktu.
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

    /**
     * Oblicza powierzchnię poziomu jako sumę powierzchni jego pomieszczeń.
     *
     * @return powierzchnia poziomu w m^2
     */
    @Override
    public float getArea() {
        float area = 0.0f;
        for (Room room : rooms) {
            area += room.getArea();
        }
        return area;
    }

    /**
     * Oblicza kubaturę poziomu jako sumę kubatur jego pomieszczeń.
     * Funkcja podaje wynik zaokrąglony do 1 miejsca po przecinku.
     *
     * @return kubatura poziomu w m^3
     */
    @Override
    public float getCube() {
        float cube = 0.0f;
        for (Room room : rooms) {
            cube += room.getCube();
        }
        float rounded = Math.round(cube*10.0f)/10.0f;
        return rounded;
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
