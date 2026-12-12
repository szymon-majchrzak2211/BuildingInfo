# BuildingInfo

Dla administratorów budynków, którzy pragną optymalizować koszty zarządzania budynkami  nasza aplikacja Building Info umożliwi pozyskanie informacji o parametrach budynku na poziomie pomieszczeń, kondygnacji oraz całych budynków. Aplikacja będzie dostępna poprzez GUI a także jako zdalne API dzięki czemu można ją zintegrować z istniejącymi narzędziami.

Struktura danych:
-	Lokacja to budynek, poziom, lub pomieszczenie
-	Budynek może składać się z poziomów a te z pomieszczeń
-	Każda lokalizacja jest charakteryzowana przez:
	-	id – unikalny identyfikator
	-	name – opcjonalna nazwa lokalizacji
- Pomieszczenie dodatkowo jest charakteryzowane przez:
	-	area = powierzchnia w m^2
	-	cube = kubatura pomieszczenia w m^3
	-	heating = poziom zużycia energii ogrzewania (float)
	-	light – łączna moc oświetlenia


## REST API

Aplikacja udostępnia funkcje przez REST (`POST /api/area`, `/api/cube`, `/api/light-per-area`, ciało = budynek w JSON).
Szczegóły (format JSON, błędy, architektura, jak dodać funkcję): [docs/REST_API.md](docs/REST_API.md).

```bash
mvn package && java -jar target/building-info-0.1.jar
curl -X POST -H "Content-Type: application/json" --data @examples/building.json "http://localhost:8080/api/area?locationId=r1"
```
