package pl.put.poznan.buildinginfo.json;

/**
 * Wejściowy JSON jest składniowo poprawny, ale nie opisuje poprawnego budynku
 * (np. brak {@code id}, brak pola liczbowego pomieszczenia, ujemna wartość, powtórzone {@code id}).
 * REST API zamienia ten wyjątek na odpowiedź 400.
 */
public class InvalidBuildingException extends RuntimeException {

    /** @param message opis problemu, ze ścieżką do błędnego pola */
    public InvalidBuildingException(String message) {
        super(message);
    }
}
