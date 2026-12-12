package pl.put.poznan.buildinginfo.rest;

/**
 * W budynku nie ma lokacji o podanym {@code locationId}. REST API zamienia ten wyjątek na odpowiedź 404.
 */
public class LocationNotFoundException extends RuntimeException {

    /** @param id szukane id lokacji */
    public LocationNotFoundException(String id) {
        super("Nie znaleziono lokacji o id '" + id + "'");
    }
}
