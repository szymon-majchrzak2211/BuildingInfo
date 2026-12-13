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

    /**
     * Łączna moc oświetlenia poziomu (element #4 rejestru produktu).
     *
     * @return suma {@link Room#getLight()} wszystkich pomieszczeń poziomu; {@code 0} dla poziomu bez pomieszczeń
     */
    @Override
    public float getLight() {
        float sum = 0f;
        for (Room room : rooms) {
            sum += room.getLight();
        }
        return sum;
    }

    /**
     * Moc oświetlenia na jednostkę powierzchni poziomu (element #4 rejestru produktu).
     * <p>
     * Wyliczana jako <b>średnia arytmetyczna</b> mocy na m^2 ({@link Room#getLightPerArea()})
     * pomieszczeń poziomu. Pomieszczenia o zerowej powierzchni są pomijane, bo moc na m^2
     * nie jest dla nich określona.
     * <p>
     * Przykład: pomieszczenia 300 W / 20 m^2 (15 W/m^2) i 120 W / 40 m^2 (3 W/m^2)
     * dają dla poziomu {@code (15 + 3) / 2 = 9} W/m^2.
     *
     * @return średnia moc oświetlenia na m^2 na poziomie; {@code 0}, gdy poziom nie ma
     *         żadnego pomieszczenia o niezerowej powierzchni
     * @see #hasLightPerArea()
     */
    @Override
    public float getLightPerArea() {
        float sum = 0f;
        int count = 0;
        for (Room room : rooms) {
            if (room.hasArea()) {
                sum += room.getLightPerArea();
                count++;
            }
        }
        return count == 0 ? 0f : sum / count;
    }

    /**
     * Sprawdza, czy dla poziomu da się wyznaczyć moc oświetlenia na m^2, czyli czy ma
     * co najmniej jedno pomieszczenie o niezerowej powierzchni.
     *
     * @return {@code true}, gdy poziom bierze udział w średniej liczonej dla budynku
     */
    public boolean hasLightPerArea() {
        for (Room room : rooms) {
            if (room.hasArea()) {
                return true;
            }
        }
        return false;
    }
}
