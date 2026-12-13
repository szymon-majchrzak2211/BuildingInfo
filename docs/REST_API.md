# BuildingInfo – REST API i model danych

Dokumentacja elementu #1 rejestru produktu („REST API”) oraz szkieletu modelu (wzorzec Kompozyt),
na którym liczą funkcje #2–#4.

## Spis treści
1. [Uruchomienie](#1-uruchomienie)
2. [Endpointy](#2-endpointy)
3. [Format wejścia (JSON)](#3-format-wejścia-json)
4. [Format wyjścia i błędy](#4-format-wyjścia-i-błędy)
5. [Pliki .json (bez REST)](#5-pliki-json-bez-rest)
6. [Architektura](#6-architektura)
7. [Jak podpiąć swoją funkcję (dla zespołu)](#7-jak-podpiąć-swoją-funkcję-dla-zespołu)
8. [Testy](#8-testy)

---

## 1. Uruchomienie

```bash
mvn package                               # kompilacja + testy
java -jar target/building-info-0.1.jar    # serwer na http://localhost:8080
```

Przykładowe wywołanie (przykładowy budynek jest w `examples/building.json`):

```bash
curl -X POST -H "Content-Type: application/json" \
     --data @examples/building.json \
     "http://localhost:8080/api/area?locationId=r1"
# {"locationId":"r1","area":20.0}
```

W PowerShellu użyj `curl.exe` zamiast `curl`, bo `curl` to tam alias na `Invoke-WebRequest`.

## 2. Endpointy

API jest **bezstanowe**: każde żądanie niesie w ciele cały budynek (JSON), dlatego wszystkie funkcje
wywołuje się metodą `POST`. Parametr `locationId` jest opcjonalny: gdy go nie ma, wynik dotyczy całego budynku.
Może wskazywać budynek, poziom albo pomieszczenie.

| Funkcja | Element | Żądanie | Odpowiedź (200) | Stan |
|---|---|---|---|---|
| Powierzchnia [m²] | #2 | `POST /api/area?locationId=…` | `{"locationId":"f1","area":120.0}` | pomieszczenie ✔, poziom/budynek – TODO w modelu |
| Kubatura [m³] | #3 | `POST /api/cube?locationId=…` | `{"locationId":"f1","cube":300.0}` | pomieszczenie ✔, poziom/budynek – TODO w modelu |
| Moc oświetlenia / m² | #4 | `POST /api/light-per-area?locationId=…` | `{"locationId":"f1","lightPerArea":12.5}` | ✔ pomieszczenie: light/area; poziom: średnia z pomieszczeń; budynek: średnia z poziomów (lokacje o powierzchni 0 pomijane) |
| Ogrzewanie / m³ | #5 | (poza Sprintem #1) | – | – |
| Próg ogrzewania | #6 | (poza Sprintem #1) | – | – |

„TODO w modelu” oznacza, że endpoint już istnieje, ale model liczy jeszcze zaślepką. Taki endpoint zwraca
**501 Not Implemented**. Gdy ktoś zaimplementuje metodę w modelu, endpoint zacznie zwracać wynik i w REST
nic nie trzeba zmieniać.

## 3. Format wejścia (JSON)

Struktura zagnieżdżona: budynek → `floors` → `rooms`.

```json
{
  "id": "b1", "name": "Budynek A",
  "floors": [
    { "id": "f1", "name": "Parter",
      "rooms": [
        { "id": "r1", "name": "Pokój 101", "area": 20.0, "cube": 55.0, "heating": 40.0, "light": 300.0 }
      ] }
  ]
}
```

| Pole | Gdzie | Wymagane | Uwagi |
|---|---|---|---|
| `id` | wszędzie | tak | unikalne w całym budynku |
| `name` | wszędzie | nie | |
| `floors`, `rooms` | budynek / poziom | nie | brak = pusta lista |
| `area`, `cube`, `heating`, `light` | pomieszczenie | tak | liczby ≥ 0 |

Nieznane pola są ignorowane.

## 4. Format wyjścia i błędy

Wynik: `{"locationId": "<id>", "<nazwaFunkcji>": <liczba>}`.

Błąd, zawsze w JSON-ie:

```json
{ "status": 400, "error": "Bad Request", "message": "floors[0].rooms[1].area: pole wymagane" }
```

| Kod | Kiedy |
|---|---|
| 400 | niepoprawny składniowo JSON, zły typ pola, brak wymaganego pola, wartość ujemna, powtórzone `id` |
| 404 | w budynku nie ma lokacji o podanym `locationId` |
| 501 | funkcja jest jeszcze zaślepką w modelu (`UnsupportedOperationException`) |

## 5. Pliki .json (bez REST)

Klasa `BuildingJsonMapper` obsługuje też pliki na dysku:

```java
BuildingJsonMapper mapper = new BuildingJsonMapper();
Building building = mapper.read(new File("examples/building.json"));   // plik -> model
mapper.write(new File("wynik.json"), Map.of("locationId", "b1", "area", building.getArea()));  // wynik -> plik
```

## 6. Architektura

```
pl.put.poznan.buildinginfo
├── app/    BuildingInfoApplication      – start Spring Boot
├── rest/   BuildingInfoController       – endpointy /api/** (bez logiki obliczeń)
│           RestExceptionHandler         – wyjątki -> 400/404/501 z ciałem JSON
│           LocationFinder               – wyszukanie lokacji po id
│           LocationNotFoundException
├── json/   BuildingJsonMapper           – JSON (body/plik) <-> model, walidacja danych
│           BuildingDto, FloorDto, RoomDto – postać JSON
│           InvalidBuildingException
└── model/  Location (interfejs)         – wzorzec Kompozyt, zgodny z UML (gałąź uml)
            Room (liść), Floor, Building (kompozyty)
```

Przebieg żądania:

```
POST /api/area?locationId=f1  (JSON)
  -> Spring/Jackson: JSON -> BuildingDto
  -> BuildingJsonMapper.toModel(): walidacja + BuildingDto -> Building/Floor/Room
  -> LocationFinder.find(building, "f1") -> Floor
  -> floor.getArea()                       (logika w modelu)
  -> {"locationId":"f1","area":...}        (Jackson -> JSON)
```

Logowanie (SLF4J): INFO to wywołanie endpointu i odpowiedzi błędów, DEBUG to zbudowany model i wynik.
Poziom ustawia `src/main/resources/application.properties`.

Odstępstwa od UML (`DIAGRAM_UML.md` na gałęzi `uml`):
- `Location.getLightPerArea()`: nowa metoda, bo #4 potrzebuje „light / area” na każdym poziomie lokacji;
- `Floor.getRooms()`, `Building.getFloors()`: gettery (niemodyfikowalne listy) potrzebne do wyszukiwania po id;
- dekoratory (`LocationDecorator`, `HeatingCostDecorator`, `LightingCostDecorator`) **nie** zostały dodane,
  bo żadna funkcja Sprintu #1 ich nie potrzebuje.

## 7. Jak podpiąć swoją funkcję (dla zespołu)

**Funkcje #2, #3, #4**: endpointy już są. Wystarczy zaimplementować metody oznaczone `TODO` w modelu:

| Element | Plik | Metody |
|---|---|---|
| #2 Powierzchnia | `model/Floor.java`, `model/Building.java` | `getArea()` – suma elementów |
| #3 Kubatura | `model/Floor.java`, `model/Building.java` | `getCube()` – suma elementów |
| #4 Oświetlenie / m² | `model/Room.java`, `model/Floor.java`, `model/Building.java` | `getLight()` (suma), `getLightPerArea()` (pomieszczenie: light/area; poziom: średnia z pomieszczeń; budynek: średnia z poziomów) |

Po zaimplementowaniu:
1. zamień w `BuildingInfoControllerTest` odpowiedni test oczekujący `isNotImplemented()` (501) na test
   sprawdzający wynik (`isOk()` + `jsonPath(...)`);
2. dopisz testy jednostkowe modelu (np. `src/test/java/.../model/FloorTest.java`).

**Nowa funkcja (np. #5 ogrzewanie / m³)**: dodaj metodę w `Location` i implementacje w `Room`/`Floor`/`Building`,
a w kontrolerze jeden endpoint:

```java
@PostMapping("/heating-per-cube")
public Map<String, Object> heatingPerCube(@RequestBody BuildingDto building,
                                          @RequestParam(required = false) String locationId) {
    return calculate("heatingPerCube", building, locationId, Location::getHeatingPerCube);
}
```

## 8. Testy

```bash
mvn test
```

- `BuildingJsonMapperTest`: odczyt pliku do Kompozytu, pola opcjonalne, walidacja (brak pola, wartość ujemna,
  powtórzone id), zapis wyniku do pliku.
- `BuildingInfoControllerTest`: endpointy przez MockMvc: 200, 400, 404 i 501 dla zaślepek.
