# ADR-002: Váltás Spring Boot + H2 stackre

**Státusz:** Elfogadva
**Dátum:** 2026-12-10
**Felülírja:** ADR-001

## Kontextus

Az ADR-001-ben React + Node.js + PostgreSQL stacket választottunk. A fejlesztés indulásakor kiderült, hogy a csapat Java-ban gyakorlottabb, a határidő pedig szoros, ezért nem fér bele egy új nyelv és két külön elindítandó alkalmazás.

## Döntés

- **Backend:** Java 21, Spring Boot 3 (REST API)
- **Adatbázis:** H2, beágyazva, Spring Data JPA-val
- **Frontend:** egyetlen statikus HTML-oldal JavaScripttel, amit a Spring Boot szolgál ki
- **Build és CI:** Maven, GitHub Actions

## Következmények

- (+) Egy nyelv és egy elindítható alkalmazás.
- (+) Nem kell külön adatbázis-szervert telepíteni.
- (+) A unit és API tesztek a Spring Boot beépített eszközeivel megírhatók.
- (−) A H2 memóriában fut, újraindításkor az adatok elvesznek. Éles használathoz PostgreSQL-re kellene váltani, ami a JPA miatt csak beállításcsere.
- (−) A bejelentkezés és a jelszókezelés (NFR-2) ebben a verzióban nem készül el.
