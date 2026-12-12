package pl.put.poznan.buildinginfo.rest;

import pl.put.poznan.buildinginfo.model.Building;
import pl.put.poznan.buildinginfo.model.Floor;
import pl.put.poznan.buildinginfo.model.Location;
import pl.put.poznan.buildinginfo.model.Room;

/**
 * Wyszukiwanie lokacji (budynku, poziomu lub pomieszczenia) po {@code id} w obrębie budynku.
 * Wyszukiwania nie ma w diagramie UML, więc należy do warstwy REST.
 */
public final class LocationFinder {

    private LocationFinder() {
    }

    /**
     * @param building budynek, w którym szukamy
     * @param id       id lokacji; {@code null} lub puste oznacza cały budynek
     * @return znaleziona lokacja
     * @throws LocationNotFoundException gdy w budynku nie ma lokacji o podanym id
     */
    public static Location find(Building building, String id) {
        if (id == null || id.isEmpty() || id.equals(building.getID())) {
            return building;
        }
        for (Floor floor : building.getFloors()) {
            if (id.equals(floor.getID())) {
                return floor;
            }
            for (Room room : floor.getRooms()) {
                if (id.equals(room.getID())) {
                    return room;
                }
            }
        }
        throw new LocationNotFoundException(id);
    }
}
