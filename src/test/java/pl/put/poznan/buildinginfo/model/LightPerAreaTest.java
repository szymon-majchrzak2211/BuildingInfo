package pl.put.poznan.buildinginfo.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testy jednostkowe obliczania mocy oświetlenia na jednostkę powierzchni (element #4 rejestru produktu)
 * dla pomieszczenia, poziomu i budynku.
 */
class LightPerAreaTest {

    private static final float DELTA = 1e-4f;

    /**
     * Tworzy pomieszczenie, w którym znaczenie mają tylko powierzchnia i moc oświetlenia.
     *
     * @param id    id pomieszczenia
     * @param area  powierzchnia w m^2
     * @param light łączna moc oświetlenia
     * @return nowe pomieszczenie
     */
    private static Room room(String id, float area, float light) {
        return new Room(id, null, area, 0f, 0f, light);
    }

    @Test
    void roomIsLightDividedByArea() {
        assertEquals(15f, room("r1", 20f, 300f).getLightPerArea(), DELTA);
    }

    @Test
    void roomWithZeroAreaGivesZero() {
        Room room = room("r1", 0f, 300f);
        assertEquals(0f, room.getLightPerArea(), DELTA);
        assertFalse(room.hasArea());
    }

    @Test
    void floorIsAverageOfRooms() {
        Floor floor = new Floor("f1", null);
        floor.addRoom(room("r1", 20f, 300f));   // 15
        floor.addRoom(room("r2", 40f, 120f));   // 3
        assertEquals(9f, floor.getLightPerArea(), DELTA);
        assertEquals(420f, floor.getLight(), DELTA);
    }

    @Test
    void floorSkipsRoomsWithZeroArea() {
        Floor floor = new Floor("f1", null);
        floor.addRoom(room("r1", 20f, 300f));   // 15
        floor.addRoom(room("r2", 0f, 100f));    // pominięte
        assertEquals(15f, floor.getLightPerArea(), DELTA);
    }

    @Test
    void emptyFloorGivesZero() {
        Floor floor = new Floor("f1", null);
        assertEquals(0f, floor.getLightPerArea(), DELTA);
        assertFalse(floor.hasLightPerArea());
    }

    @Test
    void buildingIsAverageOfFloors() {
        Floor f1 = new Floor("f1", null);
        f1.addRoom(room("r1", 20f, 300f));      // 15
        f1.addRoom(room("r2", 40f, 120f));      // 3  -> poziom: 9
        Floor f2 = new Floor("f2", null);
        f2.addRoom(room("r3", 10f, 130f));      // 13 -> poziom: 13

        Building building = new Building("b1", null);
        building.addFloor(f1);
        building.addFloor(f2);

        assertTrue(f1.hasLightPerArea());
        // średnia z poziomów (9 + 13) / 2, a nie średnia z pomieszczeń (15 + 3 + 13) / 3
        assertEquals(11f, building.getLightPerArea(), DELTA);
        assertEquals(550f, building.getLight(), DELTA);
    }

    @Test
    void buildingSkipsFloorsWithoutRooms() {
        Floor f1 = new Floor("f1", null);
        f1.addRoom(room("r1", 20f, 300f));      // 15
        Building building = new Building("b1", null);
        building.addFloor(f1);
        building.addFloor(new Floor("f2", null));
        assertEquals(15f, building.getLightPerArea(), DELTA);
    }

    @Test
    void emptyBuildingGivesZero() {
        assertEquals(0f, new Building("b1", null).getLightPerArea(), DELTA);
    }
}
