# Szachy

Standardowe szachy + specjalne rozwinięcie:
1. Gracz przed rozpoczęciem partii kupuje ulepszenia figur, czary, umiejętności gracza
    - ulepszenie figur - figura porusza się inaczej lub ma do wykorzystania umiejętność
    - czar - rzucamy go zamiast poruszyć się figurą
    - umiejętność gracza - rzucana przed po lub zamiast ruchu figurą
2. W fazie rozgrywki gracze przygotowują się kupując rzeczy na zmianę
3. W fazie gry gracz może wykorzystać wszystko co zostało zakupione
## Docker

```bash
docker compose up --build
```

Wejście: http://localhost:3000 — lobby, imiona, potem plansza.
localhost:8080 - backend api prezentowane w swaggeNr.

Debugger backendu: `localhost:5005` (JDWP). Aplikacja wstaje od razu, debugger można podłączyć w dowolnej chwili. W Cursorze: Run and Debug, konfiguracja „Docker: backend”.

Start wstrzymany do podłączenia debugera:

```bash
# PowerShell
$env:DEBUG_SUSPEND = "y"
docker compose up
```

## Lokalnie

Potrzebne Java 21, Maven i Node.js.

```bash
cd backend
mvn -pl lobby -am spring-boot:run
```

```bash
cd frontend
npm install
npm run dev
```

Wejście: http://localhost:5173 — lobby, imiona, potem plansza.

## Zadania: złoto, energia, ulepszenia, umiejętności

### Kontrakt dla wszystkich zadań

**Złoto.** Gracz wydaje złoto w preparation
**Energia.** Potrzebna do użycia tego co się kupiło - dostaje 1 na turę (5 energii na start).

**Umiejętności gracza**
Gracz może dokonać zakupu umiejętności i używać ich zamiast ruchu figur

**Ulepszenia figur**
Gdy gracz ulepszy figurę w fazie przygotowania nie oznacza, że będzie z taką zaczynał!
Gracz musi użyć umiejętności promocja, aby ulepszyć swoją figurę na srebrną lub złotą (koszt 3 energii)
Dostępne są dla niego jedynie ulepszone zakupione w fazie przygotowania

**Umiejętności figur**
Każda figura ma przypisane umiejętności. Awans na srebrną ub złotą może je ulepszyć


### Umiejętności gracza (koszt monet / koszt energii) - można wykonać zamiast ruchu
1. () Zamrożenie na N tur
   - rzędu
   - kolumny
   - kwadratu 3x3
   - pojedynczego pola
2. () Trucizna na N tur @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@Sysoyeu
   - rzędu
   - kolumny
   - kwadratu 3x3
   - pojedynczego pola
3. () Zbicie własnej figury
4. () Zbicie figury przeciwnika @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@ Isianov
5. () Zbicie dowolnej figury
6. () Teleportacja - @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@ Woźniak
7. () Protekcja - brak możliwości zbicia na N tur @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@ Suchoń
8. () Zamiana miejsc - @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@ Kavaliou
9. () Ulepszenie figury
10. () Wskrzeszenie figury - @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@Shchur
   - jeśli coś  - to jako swoją
   - dowolnej / wyczarowanie
   - w dowolnym miejscu
   - w linii własnych pionów

### Umiejętności figury - można wykonać przed lub po ruchu (koszt monet / koszt energii)
1. () Pchnięcie - odsuwa od siebie figurę przeciwnika o 1 pole - @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@Woźniak
2. () Wybuch - wybucha zabijając wszystko czego dotyka bezpośrednio - bez skosów - @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@Kavaliou
3. () Zmiana ruchu - w tej turze będzie ruszać się jak hetman, skoczek, goniec itd. - do wyboru @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@ Isianov
4. () poświęcenie - zabija się by wskrzesić zbitą wcześniej figurę
5. () Szarza - rzuca się do przodu o 2 pola i wybucha - 
6. () Zamrożenie - zamraża pola wokół się + siebie samą @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@Sysoyeu
7. () Protekcja - nie można zabić w przyszłej turze @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@ Suchoń
8. () Ruch ze zniszczeniem - figura rusza się jak normalnie, ale może zniaszyć przyjacielską figurę - @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@Shchur

### Ulepszenia figur - po ulepszeniu figura ma to na stałe (koszt monet / koszt energii)
1. () Srebrny pion - może bić również do przodu @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@Sysoyeu
2. () Złoty pion - po zbiciu czegokolwiek awansuje w hetmana @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@Suchoń
3. () srebrny skoczek - może skakać też o 3 pola do przodu nie po Lce
4. () złoty skoczek - może skakać do przodu o 1, 2, 3 lub 4 pola - @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@Kavaliou
5. () srebrny goniec - może dodatkowo poruszać się o 1 pole na boki
6. () złotu goniec - jak hetman
7. () srebrna wieża - może dodatkowo poruszać się o jedno pole jak goniec - @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@Woźniak
8. () żloty wieża - jak hetman @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@ Isianov
9. () srebrny hetman - dodatkowo jak skoczek 
10. () złoty hetman - teleportacja - @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@Shchur