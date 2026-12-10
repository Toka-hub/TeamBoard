# TeamBoard

A TeamBoard egy egyszeru projekt- es feladatkoveto alkalmazas Spring Boot alapon. Lehetoseget ad projektek es felhasznalok letrehozasara, projekt-tagok hozzaadasara, valamint a feladatok allapotanak es felelosnek kezelesehez. REST API-t es bongeszos feluletet is tartalmaz.

## Alkalmazas inditasa

mvn spring-boot:run

Inditas utan a felulet a http://localhost:8080 cimen erheto el.

## Tesztek futtatasa

mvn verify

## REST API vegpontok

- GET /api/projektek -> projektek listaja
- POST /api/projektek -> {"nev": "TeamBoard"} -> 201 + az uj projekt
- GET /api/felhasznalok -> felhasznalok listaja
- POST /api/felhasznalok -> {"nev": "Anna", "email": "anna@example.com"} -> 201 + az uj felhasznalo
- POST /api/projektek/{id}/tagok -> {"felhasznaloId": 1} -> a projekt a tagokkal
- GET /api/projektek/{id}/feladatok -> a projekt feladatai
- POST /api/projektek/{id}/feladatok -> {"cim": "Login oldal", "leiras": "..."} -> 201 + az uj feladat
- PUT /api/feladatok/{id}/allapot -> {"allapot": "FOLYAMATBAN"} -> a modositott feladat
- PUT /api/feladatok/{id}/felelos -> {"felhasznaloId": 1} -> a modositott feladat

## Dokumentacio

A projekt dokumentacioja a docs mappaban talalhato: UML-diagramok, ADR-001 es ADR-002.
