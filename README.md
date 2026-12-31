This is a Kotlin Multiplatform project targeting Android, iOS.

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/shared](./shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
    - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
    - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
      For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
      the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
      Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
      folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :shared:testAndroidHostTest`
- iOS tests: `./gradlew :shared:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…

# SafeDocs

Aplikacja do bezpiecznego przechowywania dokumentów. Jest ona skierowana zarówno do osób, które mają całe archiwa ważnych dokumentów, jak i tych, którzy chcą po prostu zeskanować sobie paragon ze sklepu.

SafeDocs składa się z pięciu intuicyjnych dla użytkownika ekranów:

1. Lista wszystkich dokumentów - przedstawia zbiór wszystkich dokumentów, które użytkownik dodał do swojego sejfu
2. Szczegóły dokumentu - pojawia się po kliknięciu danego dokumentu z listy, zawiera szczegóły dotyczące danego dokumentu
3. Dodawanie nowego dokumentu - zawiera formularz dodawania nowego dokumnetu
4. Statystyki - prezentuje wszystkie statystyki dotyczące dokumentów przechowwywanych  w aplikacji
5. Ustawienia - zawiera kilka opcji, które użytkownik może dostosować do swoich preferencji.

Podstawowe rodzaje danych to:

1. **Document** z polami:
    - `id`
    - `title`
    - `fileName`
    - `mimeType`
    - `sizeInBytes`
    - `createdAt`
    - `category`
    - `status`
    - `isPinned`
2. **DocumentCategory** z polami:
    - `id`
    - `name`
3. **AppSettings** z polami:
    - `compactView`
    - `darkMode`

Aplikacja w przyszłości będzie korzystała z API systemowego aparatu oraz API Wykazu podatników VAT.
Aplikacji w przyszłości może korzystać z powiadomień informujących o kończącej się dacie ważności dokumentów.

### DOSTĘPNOŚĆ

- dodano brakujące opisy contentDescription, które zostały uzupełnione z użyciem stringResource
- sprawdzono wielkość elementów klikalnych; ich wielkość wynosi co najmniej 48.dp x 48.dp
- sprawdzono zachowanie aplikacji po ustawieniu największej czcionki w systemie (rozmiar tekstu w aplikacji dostosował się do ustawień telefonu)
- zastąpiono Text("+") ikoną Icons.Default.Add z opisem contentDescription
- zmienione zostały "sztywne" rozmiary elementów aplikacji na elastyczne, dostosowujące się do ustawień systemowych

---

## ETAP 2 - CYKL ŻYCIA APLIKACJI

### OBSERWACJA CYKLU ŻYCIA ANDROIDA

| TEST | KOLEJNOŚĆ WPISÓW | WNIOSKI |
| :--- | :--- | :--- |
| Uruchomienie | MainActivity: onCreate, stan zapisany: false; MainActivity: onStart; MainActivity: onResume | Aktywność jest tworozna po raz pierwszy, potem staje się widoczna i przechodzi na pierwszy plan |
| Przejście do tła | MainActivity: onPause; MainActivity: onStop | Aktywność przestaje być na pierwszym planie i znika z ekranu. Mimo tego pozostaje w pamięci telefonu (nie jest niszczona) |
| Powrót do aplikacji | MainActivity: onRestart; MainActivity: onStart; MainActivity: onResume | Zatrzymana aktywność jest wznawiana z pamięci przez 'onRestart'. 'onCreate' nie jest ponownie wywoływane |
| Obrót ekranu | MainActivity: onPause; MainActivity: onStop; MainActivity: onDestroy, zmiana konfiguracji: true; MainActivity: onCreate, stan zapisany: true; MainActivity: onStart; MainActivity: onResume | Obrót ekranu powoduje zniszczenie dotychczasowej aktywności i utworzenie nowej z obróconym ekranem |
| Przycisk Wstecz | MainActivity: onPause; MainActivity: onStop | Aplikacja jest przenoszona do tła |
| Otwarcie listy ostatnich aplikacji i powrót | Brak wpisów | Otwarcie listy aplikacji nie wywołało żadnych wpisów, aplikacja pozostała cały czas aktywna |
| Odebranie połączenia lub powiadomienia | MainActivity: onPause; MainActivity: onStop; MainActivity: onRestart; MainActivity: onStart; MainActivity: onResume | Przy odebraniu połączenia aplikacja przechodzi w 'onStop'. Po zakończeniu rozmowy wraca na pierwszy plan przy użyciu 'onRestart' |
| Włączenie i wyłączenie trybu ciemnego w systemie przy otwartej aplikacji | Włączenie (MainActivity: onPause; MainActivity: onStop; MainActivity: onDestroy, zmiana konfiguracji: true; MainActivity: onCreate, stan zapisany: true; MainActivity: onStart; MainActivity: onResume) Wyłącenie (tak samo jak przy włączeniu) | Włączenie i wyłączenie trybu ciemnego wymaga pełnego odtworzenia aktywności z zachowanym stanem, ponieważ jest traktowane przez aplikację jako zmiana konfiguracji |

### OBSERWATOR CYKLU ŻYCIA W COMPOSE

Funkcja ObserwatorCyklu została użyta w Ekranie Listy, Ekranie Szczegółów i Ekranie Statystyk.
Podczas przełączania między powyższymi zakładkami, kompozycja aktualnej zakładki jest niszczona, a tworzona jest kompozycja wybranego ekranu.
Podczas obrotu ekranu cała aktywność zostaje zniszczona - wszystkie aktywne kompozycje zostają zniszczone. Następnie tworzone są nowe kompozycje dla nowego widoku.

Zdarzenia 'ON_START' i 'ON_STOP' są wspólne dla wszystkich ekranów, ponieważ są one częścią 'LifecycleOwner', który jest dostarczany przez 'MainActivity' - aktywność, wewnątrz której działa cała aplikacja.
'Kompozycja dodana' nie jest wspólna dla wszystkich ekranów, ponieważ w danym momencie w kompozycji znajdują się jedynie te ekrany, które są aktualnie potrzebne / renderowane

### ANALIZA ZMIENNYCH STANU APLIKACJI

Poniższa tabela przedstawia wszystkie zmienne stanu (`remember`, `rememberSaveable`) zdefiniowane w ekranach aplikacji, wraz z ich klasyfikacją oraz docelowym miejscem przechowywania. Zmienne oznaczone symbolem **BŁĄD** są obecnie niewłaściwie klasyfikowane (utrata stanu przy obrocie ekranu lub zamknięciu aplikacji).

| Ekran | Zmienna | Typ | Obecny mechanizm | Rodzaj stanu | Docelowe miejsce przechowywania | Status klasyfikacji                                                                          |
| :--- | :--- | :--- | :--- | :--- | :--- |:---------------------------------------------------------------------------------------------|
| **App** | `dokumenty` | `List<Dokument>` | `remember` | Dane trwałe (dane użytkownika) | Baza danych (Room / SQLDelight) + `ViewModel` | **BŁĄD** – dane użytkownika w `remember` (znikają po obrocie ekranu i zamknięciu aplikacji)  |
| **App** | `wybranaZakladka` | `Zakladka` | `remember` | Stan interfejsu (nawigacja) | `rememberSaveable` lub `ViewModel` | **BŁĄD** – resetuje zakładkę do domyślnej po obrocie ekranu                                  |
| **App** | `wybranyDokumentId` | `Int?` | `remember` | Stan interfejsu (nawigacja) | `rememberSaveable` lub `ViewModel` | **BŁĄD** – zamyka podgląd szczegółów po obrocie ekranu                                       |
| **App** | `czyFormularzOtwarty` | `Boolean` | `remember` | Stan interfejsu (nawigacja) | `rememberSaveable` lub `ViewModel` | **BŁĄD** – zamyka otwarty formularz przy obrocie ekranu                                      |
| **App** | `ustawienia` | `AppSettings` | `remember(czySystemowyCiemny)` | Dane trwałe (preferencje użytkownika) | `DataStore` / `SharedPreferences` + `ViewModel` | **BŁĄD** – ustawienia użytkownika nie są zapisywane na stałe i resetują się przy obrocie     |
| **EkranListy** | `tekstWyszukiwania` | `String` | `rememberSaveable` | Stan interfejsu | `rememberSaveable` (lub `ViewModel`) | Poprawnie                                                                                    |
| **EkranListy** | `wybranaKategoriaId` | `Int?` | `rememberSaveable` | Stan interfejsu | `rememberSaveable` (lub `ViewModel`) | Poprawnie                                                                                    |
| **EkranListy** | `tylkoPrzypiete` | `Boolean` | `rememberSaveable` | Stan interfejsu | `rememberSaveable` (lub `ViewModel`) | Poprawnie                                                                                    |
| **EkranFormularza** | `title` | `String` | `remember` | Dane użytkownika (robocze) | `ViewModel` lub `rememberSaveable` | **BŁĄD** – wpisany tytuł znika po obrocie ekranu                                             |
| **EkranFormularza** | `fileName` | `String` | `remember` | Dane użytkownika (robocze) | `ViewModel` lub `rememberSaveable` | **BŁĄD** – wpisana nazwa pliku znika po obrocie ekranu                                       |
| **EkranFormularza** | `mimeType` | `String` | `remember` | Dane użytkownika (robocze) | `ViewModel` lub `rememberSaveable` | **BŁĄD** – typ MIME resetuje się po obrocie ekranu                                           |
| **EkranFormularza** | `sizeInKb` | `String` | `remember` | Dane użytkownika (robocze) | `ViewModel` lub `rememberSaveable` | **BŁĄD** – wpisany rozmiar znika po obrocie ekranu                                           |
| **EkranFormularza** | `createdAt` | `String` | `remember` | Dane użytkownika (robocze) | `ViewModel` lub `rememberSaveable` | **BŁĄD** – wpisana data resetuje się po obrocie ekranu                                       |
| **EkranFormularza** | `wybranaKategoria` | `Category` | `remember` | Dane użytkownika (robocze) | `ViewModel` lub `rememberSaveable` | **BŁĄD** – wybrana kategoria resetuje się po obrocie ekranu                                  |
| **EkranFormularza** | `listaRozwinieta` | `Boolean` | `remember` | Stan przejściowy UI | `remember` | Poprawnie                                                                                    |
| **EkranFormularza** | `wybranyStatus` | `DocumentStatus` | `remember` | Dane użytkownika (robocze) | `ViewModel` lub `rememberSaveable` | **BŁĄD** – wybrany status resetuje się po obrocie ekranu                                     |
| **EkranFormularza** | `isPinned` | `Boolean` | `remember` | Dane użytkownika (robocze) | `ViewModel` lub `rememberSaveable` | **BŁĄD** – przełącznik przypięcia resetuje się po obrocie ekranu                             |
| **EkranFormularza** | `bladTitle` | `Boolean` | `remember` | Stan przejściowy UI (walidacja) | `remember` (lub `ViewModel`) | Poprawnie                                                                                    |
| **EkranFormularza** | `bladFileName` | `Boolean` | `remember` | Stan przejściowy UI (walidacja) | `remember` (lub `ViewModel`) | Poprawnie                                                                                    |
| **EkranFormularza** | `wybranyPlik` | `String?` | `remember` | Dane użytkownika (robocze) | `ViewModel` lub `rememberSaveable` | **BŁĄD** – informacja o załączonym pliku znika po obrocie ekranu                             |
| **EkranFormularza** | `sciezkaZdjecia` | `String?` | `remember` | Dane użytkownika / trwałe | `ViewModel` lub `rememberSaveable` | **BŁĄD** – ścieżka zrobionego zdjęcia znika po obrocie ekranu                                |
| **EkranFormularza** | `podgladBitmapy` | `ImageBitmap?` | `remember(sciezkaZdjecia)` | Stan przejściowy UI (cache obrazu) | `remember` (pochodna `sciezkaZdjecia`) | Poprawnie                                                                                    |
| **EkranSzczegolow** | `podgladBitmapy` | `ImageBitmap?` | `remember(dokument.imagePath)` | Stan przejściowy UI (cache obrazu) | `remember` (pochodna `dokument.imagePath`) | Poprawnie                                                                                    |

### ZACHOWANIE STANU FORMULARZA - DANE WPISANE PRZEZ UŻYTKOWNIKA PRZETRWAJĄ OBRÓT EKRANU

| Pole / element formularza | Przed poprawką (`remember`) | Po poprawce (`rememberSaveable`) |
| :--- | :--- | :--- |
| **Tytuł dokumentu** (pole tekstowe) | Wpisany tekst znikał, pole wracało do pustego `""`. | Wpisany tekst jest zachowywany po obrocie ekranu. |
| **Nazwa pliku** (pole tekstowe) | Wpisana nazwa pliku znikała, pole wracało do `""`. | Wpisana nazwa pliku jest zachowywana po obrocie ekranu. |
| **Typ MIME** (pole tekstowe) | Zmieniona wartość resetowała się do domyślnego `"application/pdf"`. | Wpisany typ MIME jest zachowywany po obrocie ekranu. |
| **Rozmiar w KB** (pole liczbowe) | Wpisana liczba znikała, pole wracało do `""`. | Wpisana wartość liczbowa jest zachowywana po obrocie ekranu. |
| **Data utworzenia** (pole tekstowe / data) | Zmieniona data resetowała się do domyślnego `"2026-11-13"`. | Wpisana data jest zachowywana po obrocie ekranu. |
| **Status dokumentu** (wybór `FilterChip`) | Wybór resetował się do domyślnego statusu *Odblokowany*. | Wybrany status (`DocumentStatus`) jest zachowywany po obrocie ekranu. |
| **Przypnij dokument** (przełącznik `Switch`) | Przełącznik wracał do pozycji wyłączonej (`false`). | Stan przełącznika (`true`/`false`) jest zachowywany po obrocie ekranu. |
| **Załączony plik / zdjęcie z aparatu** | Informacja o wybranym pliku oraz podgląd zdjęcia znikały. | Nazwa pliku, ścieżka zdjęcia i jego podgląd są zachowywane po obrocie ekranu. |
| **Komunikaty o błędach walidacji** (`bladTitle`, `bladFileName`) | Czerwone podświetlenie i komunikat o błędzie znikały po obrocie. | Stan błędu walidacji oraz komunikat pod polem pozostają widoczne po obrocie. |

### ZACHOWANIE STANU LISTY I NAWIGACJI

W pliku App.kt 'remember' zostało zastąpione przez 'rememberSaveable' dla `wybranaZakladka`, `wybranyDokumentId` oraz `czyFormularzOtwarty` (zapisywane są jedynie identyfikatory i typy proste, a nie całe obiekty dokumentów).
W przypadku, gdy 'wybranyDokumentId' wskazuje na nieistniejący dokument, blok `LaunchedEffect(wybranyDokumentId)` resetuje `wybranyDokumentId = null` i w bezpieczny sposób przywraca widok listy dokumentów.

### WŁASNY SAVER

Plik 'Saver.kt' zawiera klasę 'StanFiltrow', która składa się z pól: `tekstWyszukiwania: String`, `wybranaKategoriaId: Int?`, `tylkoPrzypiete: Boolean`. Klasa ta jest obsługiwana przez dedykowany saver 'StanFiltrowSaver', który przekazuje wybrane filtry do 'EkranListy'.
Dodatkowo utworzony został saver dla wyboru kategorii w formularzu - 'CategorySaver'.

Klasa 'StanFiltrow' nie mogłaby być zapisana bez własnego saver'a, ponieważ 'rememberSaveable' obługuje jedynie proste typy danych np. Int, String itp. Jako że 'StanFiltrow' jest klasą próba zapisu przez 'rememberSaveable' zakończyłaby się błędem.
Do jej zapisu wykorzystujemy dedykowany saver, który rozbija klasę na proste typy danych, a następnie składa ją na nowo.

### TESTY ZABICIA PROCESU

| Ekran | Stan wprowadzony przed testem | Stan po powrocie | Uwagi |
| :--- | :--- | :--- | :--- |
| EkranListy | Wpisanie danych w polu formularza wyszukiwania dokumentów | Wpisane dane pozostały nienaruszone | OK |
| Ekran Szczegółów | Otworzenie szczegółów wybranego dokumentu i zmiana opcji przypięcia dokumentu | Ekran szczegółów wybranego dokumentu pozostaje nadal otwarty, ale wybrana opcja przypięcia dokumentu nie została zapisana | BŁĄD |
| Ekran Formularza | Wpisanie danych w poszczególnych polach formularza | Formularz pozostaje otwarty, a dane zachowane | OK |
| Ekran Statystyk | Przejście na dolnym pasku nawigacji do ekranu statystyk | Ekran statystyk pozsotaje włączony | OK |
| Ekran Ustawień | Przełączenia na zakładkę ustawień i zmiana kilku opcji | Zakładka ustawień pozostaje włączona, ale wybrane ustawienia nie zapisały się | BŁĄD |

W celu naprawienia tych dwóch błędów, w pliku Saver.kt dodano dwa nowe saver'y - dla ustawień oraz listy dokumentów. Dzięki nim zarówno opcja przypięcia w ekranie szczegółów oraz wybrane ustawienia zostają zachowane.

### REAKCJA NA PRZEJŚCIE DO TŁA

W pliku 'CyklZycia.kt' utworzono dwie funkcje:

1. **Licznik czasu spędzonego w aplikacji - 'rememberCzasWAplikacji'**
   Jej zadaniem jest zliczanie czasu spędzonego w aplikacji, tylko wtedy, gdy aplikacja jest widoczna dla użytkownika. Jest to możliwe dzięki wykorzystaniu zdarzeń 'ON_START' i 'ON_STOP'. Zostały one wykorzystane, ponieważ dokładnie wyznaczają kiedy aplikacja jest widoczna, a kiedy nie.

2. **Automatyczna blokada sejfu dokumentów - 'AutomatycznaBlokadaSejfu'**
   Zadaniem tej funkcji jest włączenie blokady sejfu w momencie, gdy aplikacja przestaje być widoczna dla użytkownika (ON_STOP - wyznacza kiedy aplikacja przestała być na pierwszym planie). Warunkiem koniecznym do zadziałania tej funkcji jest włączenie opcji blokady biometrycznej w ustawieniach aplikacji.

### PORÓWNANIE CYKLU ŻYCIA EKRANU NA ANDROIDZIE I IOS

| SYSTEM | ZDARZENIA | ZACHOWANIE PRZY OBROCIE | ZACHOWANIE PRZY ZAMKNIĘCIU PROCESU |
| :--- | :--- | :--- | :--- |
| ANDROID | onCreate, onStart, onResume, onPause, onStop, onRestart, onDestroy | Stara aktywność przechodzi przez onPause, onStop, onDestroy. Natomiast nowa jest tworzona i przechodzi przez onCreate, onStart, onResume | Proces jest kończony bez wywołania onDestroy. Dane z RAMu i ViewModel zostają utracone. Stan zapisany w rememberSaveable oraz stos ekranów zostają odtworzone po powrocie do aplikacji |
| IOS | willResignActive, didBecomeActive, didEnterBackground, willEnterForeground | Zwykle nie jest usuwany interfejs | Podobnie jak w Androidzie wszystkie dane z pamięci RAM oraz ViewModel przepadają. Po powrocie aplikacja jest uruchamiana od początku. |

---

## ETAP 3 - ARCHITEKTURA

### ANALIZA STANU WYJŚCIOWEGO

#### ARCHITEKTURA DANYCH I ZDARZEŃ INTERFEJSU UŻYTKOWNIKA

Poniższa tabela przedstawia zestawienie wszystkich pięciu ekranów aplikacji **SafeDocs** wraz z wyświetlanymi przez nie danymi (stanem) oraz zdarzeniami generowanymi przez użytkownika.

| Ekran | Wyświetlane dane | Zdarzenia wywoływane przez użytkownika |
| :--- | :--- | :--- |
| **1. EkranListy** | Lista przefiltrowanych dokumentów (tytuł, nazwa pliku, kategoria, data, rozmiar, status blokady, ikona przypięcia, miniatura zdjęcia), aktualna fraza wyszukiwania, wybrany filtr kategorii, filtr przypiętych, tryb wyświetlania listy (standardowy lub kompaktowy), komunikat o braku wyników | Wpisanie lub wyczyszczenie frazy w wyszukiwarce, wybór lub odznaczenie filtra kategorii, przełączenie filtra przypiętych, kliknięcie dokumentu (przejście do szczegółów), kliknięcie przycisku dodawania (otwarcie formularza) |
| **2. EkranSzczegolow** | Szczegóły wybranego dokumentu (tytuł, nazwa pliku, typ MIME, rozmiar, data dodania, kategoria, status zablokowany/odblokowany, stan przypięcia), podgląd zdjęcia dokumentu | Kliknięcie przycisku powrotu (na wąskim ekranie), przełączenie opcji przypięcia dokumentu, kliknięcie przycisku usunięcia dokumentu |
| **3. EkranFormularza** | Wartości pól formularza (tytuł dokumentu, nazwa pliku, wybrana kategoria, przełącznik przypięcia), podgląd wykonanego zdjęcia aparatem, komunikaty błędów walidacji | Wpisanie tekstu w pola tytułu i nazwy pliku, wybór kategorii z listy, przełączenie opcji przypięcia, kliknięcie przycisku zrobienia zdjęcia, kliknięcie przycisku zapisu, kliknięcie przycisku powrotu / anulowania |
| **4. EkranStatystyk** | Liczba wszystkich dokumentów, liczba dokumentów przypiętych, liczba dokumentów zablokowanych, łączny rozmiar plików w KB, procentowy wskaźnik zabezpieczenia sejfu z paskiem postępu, rozkład dokumentów według kategorii, łączny czas spędzony w aplikacji w sekundach | Przewijanie widoku statystyk w pionie (ekran tylko do odczytu; nawigacja przez dolny pasek zakładek) |
| **5. EkranUstawien** | Aktualna konfiguracja aplikacji: stan opcji widok kompaktowy, stan opcji ciemny motyw, stan opcji blokada biometryczna, wybrana jednostka rozmiaru plików (KB lub MB) | Przełączenie opcji widok kompaktowy, przełączenie opcji ciemny motyw, przełączenie opcji blokada biometryczna, zmiana jednostki rozmiaru plików (B / KB / MB / GB) |

*Tabela 1. Zestawienie danych wyświetlanych na poszczególnych ekranach aplikacji SafeDocs oraz interakcji użytkownika.*

### PROJEKT WARSTW

Diagram zamieszczony w folderze docs przedstawia warstwy aplikacji SafeDocs.
Składa się on z:

1. Warstwy UI (Prezentacji), która stanowi warstwę najbardziej zewnętrzną - wyświetlane są na niej dane widoczne bezpośrednio dla użytkownika
2. Warstwy Zarządzania Stanem i logiką, która stanowi serce całej aplikacji - to tutaj dokonują się wszystkie najważniejsze operacje. Jest to możliwe dzięki funkcji App(). Jest ona wspierana przez Saver'y oraz CyklZycia.kt.
3. Warstwy Modelu Danych, która definiuje szablony, które definiują zawartość pojedynczego dokumentu, kategorii, ustawień itd.

### ZACHOWANIE DANYCH

Przeprowadzony został test, który polegał na sprawdzeniu jak zachowają się dane aplikacji po obrocie ekranu i po zakończeniu procesu przez system.
W tym celu utworzono nowy dokument, a następnie obrócono ekran. Po wykonaniu tej czynności nowo dodany dokument został zapisany.
Następnie aplikacja została zminimalizowana, a jej proces został zabity poleceniem adb shell am kill. Po ponownym otworzeniu aplikacji z listy aplikacji emulatora nowego dokumentu nie było na liście.
Taka sytuacja wynika z tego, że ViewModel przeżył zmianę orientacji ekranu. Zabicia procesu nie jest w stanie przeżyć, ponieważ dane były przechowywane tylko w pamięci procesu.

Poniższa tabela przedstawia opis drogi dodania nowego dokumentu

| KROK | ELEMENT | CO SIĘ DZIEJE | KIERUNEK |
| :--- | :--- | :--- | :--- |
| 1 | EkranFormularza | Użytkownik wpisuje dane, zaznacza wybrane opcje i klika przycisk "Zapisz" | Zdarzenie w dół |
| 2 | App | Zdarzenie zostaje przekazane do viewModel.dodajDokument | zdarzenie w dół |
| 3 | DokumentyViewModel | uruchamia korutynę i wywołuje repozytorium.dodaj | zdarzenie w dół |
| 4 | DokumentyRepozytorium | tworzy nowy obiekt Dokument i zmienia wartość strumienia | zmiana danych |
| 5 | DokumentyViewModel, EkranListy | Lista zostaje zaktualizowana o nowo dodany dokument, a ekran zawierający listę dokumentów jest rysowany od nowa | stan w górę |

### KONTROLA ZALEŻNOŚCI

Przeprowadzono test separacji warstw aplikacji. W tym celu korzystając ze skrótu Ctrl + Shift + F wyszukano "import.androidx.compose" w katalogu commonMain. Na liście wyników nie było plików ViewModel ani repozytorium.
Dodatkowo wyszukano frazę Repozytorium w plikach ekranów. Tutaj również nie uzyskano żadnych wyników.
Test przebiegł zatem pomyślnie. Wszystkie warstwy są od siebie odseparowane.

---

## ETAP 4 - INTEGRACJA Z API

### WYBÓR I ANALIZA API

* **Nazwa API:** API Wykazu podatników VAT
* **Adres bazowy:** https://wykazpodatnikowvat.mf.gov.pl/api/
* **Sposób uwierzytelnienia:** Brak uwierzytelniania - API jest publiczne, darmowe i nie wymaga rejestracji ani klucza API.
* **Limity zapytań:**
    * metoda `search`: 100 zapytań dziennie z jednego adresu IP (maksymalnie 30 podmiotów w jednym zapytaniu),
    * metoda `check`: 5 000 podmiotów (po przekroczeniu limitów dostęp może zostać zablokowany do północy; między 22:00 a 00:00 mogą występować przerwy związane z aktualizacją danych),
    * dodatkowo dostępna jest usługa `API WL2` (`/api2/status/nip/{nip}`) z limitem 50 000 zapytań dziennie, zwracająca wyłącznie status VAT.
* **Warunki licencji:** Publiczna usługa administracji rządowej (Ministerstwo Finansów / KAS). Jest udostępniana bezpłatnie do celów weryfikacji kontrahentów i statusu podatnika VAT.
* **Operacje zapisu (POST/PUT/DELETE):** API pozwala jedynie na odczytywanie danych - `GET` (brak metod POST, PUT oraz DELETE, wynika z tego, że dane dotyczące podmiotów mogą być modyfikowane jedynie przez uprawnione organy skarbowe i rejestrowe)
* **Wykorzystywane punkty końcowe:**
    * `GET /search/nip/{nip}?date={RRRR-MM-DD}` — pobranie pełnych danych podmiotu (nazwa, status VAT, REGON, KRS, rachunki bankowe) na wskazany dzień (wymagany parametr `date` w formacie `RRRR-MM-DD`),
    * `GET /check/nip/{nip}/bank-account/{nrb}?date={RRRR-MM-DD}` — sprawdzenie, czy dany 26-cyfrowy numer rachunku bankowego jest przypisany do podmiotu.

Skrócony przykład odpowiedzi w formacie JSON (na przykładzie: `GET /search/nip/7740001454?date=2026-12-28`)

```json
{
  "result": {
    "subject": {
      "name": "ORLEN SPÓŁKA AKCYJNA",
      "nip": "7740001454",
      "statusVat": "Czynny",
      "regon": "610188201",
      "krs": "0000028860"
    },
    "requestId": "fPOfG-99kgk3h"
  }
}
```

**Uzasadnienie wyboru:**

API Wykazu podatników VAT idealnie uzupełnia moduł OCR, którego implementacja jest planowana w aplikacji. Po odczytaniu numeru NIP z faktury lub paragonu
użytkownik może zweryfikować sprzedawcę i jego status VAT. Dzięki temu, że API jest publiczne, darmowe i niewymagające rejestracji, można
w prosty i bezpieczny sposób testować projekt bez ryzyka wycieku danych. Dodatkowo na zewnętrzny serwer przesyłany jest wyłącznie 10-cyfrowy numer NIP i data, same
dokumenty pozostają lokalnie zaszyfrowane na telefonie, przez co zachowane zostaje główne założenie o prywatności aplikacji.

### KONFIGURACJA PROJEKTU

* **Uprawnienia i biblioteki:** Dodano `android.permission.INTERNET` w `AndroidManifest.xml` oraz biblioteki sieciowe - zgodnie z przykładem 5.1 z instrukcji laboratoryjnej
* **Konfiguracja klienta HTTP:** Znajduje się w pliku `Siec.kt`. Odpowiada za nią funkcja `konfiguracjaKlienta()`.

Limity czasu oczekiwania zostały ustawione na 10 sekund na nawiązanie połączenia oraz 15 sekund na całe żądanie. 10 sekund czasu na nawiązanie połączenia jest w zupełności
wystarczające w przypadku działania aplikacji przy słabszym połączeniu. Ustawienie 15 sekund jako maksymalny czas na całe żądanie zabezpiecza aplikację przed zawieszeniem się -
aplikacja nie próbuje się komunikować z API w nieskończoność.

### INTERFEJS DOSTĘPU DO API

* Funkcja `pobierzPodmiotPoNip` wywołuje punkt końcowy `GET /search/nip/{nip}?date={RRRR-MM-DD}`, który pozwala na pobranie pełnych danych podmiotu na wskazany dzień (parametr `date`).
* Funkcja `sprawdzRachunek` wywołuje punkt końcowy `GET /check/nip/{nip}/bank-account/{nrb}?date={RRRR-MM-DD}`, który pozwala na sprawdzenie, czy dany numer rachunku bankowego jest faktycznie przypisany do podmiotu.

### OBSŁUGA I TESTOWANIE BŁĘDÓW SIECIOWYCH

Funkcja `opisBledu(e)` w pliku `DokumentyViewModel.kt` rozróżnia 5 przypadków (`HttpRequestTimeoutException`, `ClientRequestException`, `ServerResponseException`, `ContentConvertException` oraz pozostałe błędy sieciowe) i zwraca odpowiednie komunikaty w języku polskim.

| Scenariusz | Oczekiwane zachowanie                                                                                           | Zaobserwowane zachowanie                                  |
| :--- |:----------------------------------------------------------------------------------------------------------------|:----------------------------------------------------------|
| Brak sieci (tryb samolotowy) | Pojawia się komponent `Blad` z komunikatem „Brak połączenia z Internetem.” oraz przyciskiem „Spróbuj ponownie”. | Zaobserwowane zachowanie zgodne z zachowaniem oczekiwanym |
| Błędny adres punktu końcowego (`search/nip-blad/...`) | Pojawia się komponent `Blad` z komunikatem „Żądanie odrzucone (kod 404).” i przycisk „Spróbuj ponownie”.        | Zaobserwowane zachowanie zgodne z zachowaniem oczekiwanym                                       |
| Przekroczenie limitu czasu (`requestTimeoutMillis = 1L`) | Pojawia się komponent `Blad` z komunikatem „Serwer nie odpowiada. Spróbuj ponownie.” i przycisk „Spróbuj ponownie”.                 | Zaobserwowane zachowanie zgodne z zachowaniem oczekiwanym                                       |

### Zadanie 5.9. OPERACJA ZAPISU

API, które zostało wykorzystane w tym projekcie, udostępnia jedynie możliwość odczytu danych (`GET`). Dlatego nie ma możliwości zaimplementowania operacji zapisu danych (`POST`, `PUT`, `DELETE`).
Zablokowanie przycisku wywołującego zapytanie na czas trwania operacji oraz poinformowanie użytkownika o powodzeniu lub niepowodzeniu operacji zostało zaimplementowane przy weryfikacji NIP podatnika.

### STAN A CYKL ŻYCIA APLIKACJI

| Zdarzenie | Wpisany NIP i data | Pobrany podmiot VAT i stan błędu | Ponowne pobieranie z API |
| :--- |:-------------------|:---------------------------------| :--- |
| Obrót ekranu | Zachowane          | Zachowane                        | Nie (dane są już w pamięci `ViewModel`) |
| Zabicie procesu przez system | Utracone           | Utracone (reset do `StanVat()`)  | Nie (wymaga ponownego kliknięcia „Sprawdź w Białej Liście”) |

**Wyjaśnienie:**
* **Obrót ekranu** niszczy i odtwarza jedynie warstwę UI (aktywność/widoki Compose). Ponieważ `StanVat`, który przechowuje wpisany `nip`, `data`, pobrany `podmiot` oraz `blad`, jest przechowywany w ViewModelu (`DokumentyViewModel`), a `SharingStarted.WhileSubscribed(5_000)` pozwala na utrzymanie strumienia `StateFlow` przez 5 sekund podczas odtwarzania ekranu, wszystkie dane pozostają zachowane nawet w sytuacji przełączenia układu na szeroki ekran. Zapytanie nie jest ponownie wysyłane do API, ponieważ dane są już przechowywane w pamięci RAM.
* **Zabicie procesu przez system** powoduje usunięcie zarówno danych wpisanych, jak i pobranych z API, ponieważ usuwana jest cała pamięć RAM (aplikacja musi wystartować na nowo). Aby na nowo pobrać dane z API, konieczne jest ponowne uzupełnienie pól formularza (`NIP (10 cyfr)`, `Data (RRRR-MM-DD)` - jeśli chcemy zmienić domyślną datę) i kliknięcie przycisku `Sprawdź w Białej Liście`.

### BEZPIECZEŃSTWO DANYCH DOSTĘPOWYCH

Wykorzystane w projekcie API (Wykaz Podatników VAT) nie korzysta z kluczy, haseł ani tokenów. Dlatego zarówno w kodzie, jak i w historii repozytorium te dane się nie znajdują.

**Ryzyko umieszczenia klucza API w kodzie aplikacji mobilnej:**
* **Dekompilacja / inżynieria wsteczna** - jeśli plik instalacyjny aplikacji trafia na urządzenie użytkownika, może zostać łatwo rozpakowany, przez co zaszyte w kodzie lub zasobach klucze, hasła lub tokeny zostaną odczytane.
* **Wyciek przez repozytorium Git** - w przypadku przesłania klucza do publicznego repozytorium może on zostać automatycznie przechwycony przez boty. Usunięcie klucza w kolejnym commicie nie naprawi sytuacji, ponieważ jest on przechowywany w historii zmian.
* **Nadużycia i koszty** - przejęcie klucza przez osoby trzecie pozwala im na wysyłanie do API żądań w imieniu aplikacji, co może doprowadzić do wyczerpania limitów, zablokowania dostępu lub wystąpienia dodatkowych opłat.
* **Trudna rotacja** - przeprowadzenie wymiany klucza zaszytego na stałe w aplikacji, który został skompromitowany, wymaga wydania nowej wersji programu i zaktualizowania jej przez wszystkich użytkowników.
---

## ETAP 5 - DANE TWAŁE

### PROJEKT SCHEMATU DANYCH

#### DIAGRAM ERD

```mermaid
erDiagram
    KATEGORIE ||--o{ DOKUMENTY : "przypisuje (1:N)"
    KATEGORIE {
        int id PK
        string nazwa
    }
    DOKUMENTY {
        int id PK
        string title
        string fileName
        string mimeType
        long sizeInBytes
        string createdAt
        int categoryId FK
        string status
        int isPinned
        string imagePath
    }
    PODMIOTY_VAT {
        string nip PK
        string nazwa
        string statusVat
        string regon
        string krs
        string adres
        string requestId
        string dataSprawdzenia
    }
```

#### OPIS

Tabela `KATEGORIE` zawiera atrybuty `id` (klucz główny) oraz `nazwa`, która zawiera nazwy poszczególnych kategorii dokumentów, np. finanse, tożsamość lub zdrowie.

Tabela `DOKUMENTY` zawiera informacje definiujące dany dokument (`title`, `fileName`, `mimeType`, `sizeInBytes`, `createdAt`, `categoryId` (klucz obcy z tabeli `KATEGORIE`), `status`, `isPinned`, `imagePath`). Kluczem głównym tej tabeli jest atrybut `id`.

W tabeli `PODMIOTY_VAT` zestawione zostały dane dotyczące danego podmiotu, które zostały zwrócone przez API Wykazu Podatników VAT (`nip`, `nazwa`, `statusVat`, `regon`, `krs`, `adres`, `requestId`, `dataSprawdzenia`). Kluczem głównym jest atrybut `nip`, ponieważ dla każdego podmiotu jest przypisany tylko i wyłącznie jeden numer NIP - jest to klucz naturalny.

Tabela `KATEGORIE` jest połączona z tabelą `DOKUMENTY` relacją jeden do wielu przy użyciu klucza obcego `categoryId` (wskazującego na `KATEGORIE.id`) znajdującego się w tabeli `DOKUMENTY` (jedna kategoria może być przypisana do wielu dokumentów, ale jeden dokument może mieć tylko jedną kategorię).

Typy danych zostały nadane poszczególnym atrybutom w sposób naturalny - dla tekstu `string` dla liczb `int`. Jednak warto omówić kilka przypadków/wyjątków. Dla `nip` przypisany został typ `string`, ponieważ umożliwi to uniknięcie problemów z zerami wiodącymi w numerach NIP. Atrybut `isPinned` ma typ `int`, ze względu na to, że SQLite nie ma natywnego typu BOOLEAN - Room mapuje go na zera i jedynki. Z kolei `sizeInBytes` ma typ `long`, po to aby możliwe było obsłużenie dużych plików, a dla `createdAt` przypisano typ `string` w celu umożliwienia łatwego sortowania chronologicznego dat utworzenia dokumentów.

### ENCJE I DAO

W pliku `Baza.kt` utworzone zostały encje `KategoriaEntity`, `DokumentEntity` oraz `PodmiotVatEntity` (odpowiadające tabelom `kategorie`, `dokumenty` oraz `podmioty_vat`). Dla każdej tabeli utworzono interfejsy DAO (`KategoriaDao`, `DokumentDao`, `PodmiotVatDao`).

Zgodnie z wcześniejszym założeniem tabela `kategorie` jest połączona z tabelą `dokumenty` relacją jeden do wielu przy użyciu klucza obcego `categoryId` wskazującego na `kategorie.id`. W przypadku próby usunięcia elementu nadrzędnego (kategorii z tabeli `kategorie`) zastosowano `ForeignKey.RESTRICT`. Jeśli do danej kategorii jest przypisany choćby jeden dokument, to nie ma możliwości jej usunięcia. Takie ustawienie chroni użytkownika — przypadkowe usunięcie kategorii nie doprowadzi do usunięcia wszystkich dokumentów, które są do niej przypisane. W sytuacji, gdy użytkownik chce usunąć daną kategorię, musi najpierw przenieść lub usunąć wszystkie dokumenty do niej należące.

### APLIKACJA DZIAŁAJĄCA LOKALNIE

#### REGUŁA ROZWIĄZYWANIA KONFLIKTÓW MIĘDZY DANYMI LOKALNYMI I ZDALNYMI
W `PodmiotVatDao.zapisz` zastosowano strategię `OnConflictStrategy.REPLACE`, która polega na tym, że najnowszy wynik nadpisuje aktualny. Czyli jeżeli użytkownik wyszuka NIP danego podmiotu, który już wcześniej był w bazie danych i uzyska odpowiedź z API to nadpisuje ona wpis już istniejący w bazie.

#### OGRANICZENIA
* **Brak porównywania dat przy nadpisywaniu**
* **Brak historii zmian danych dotyczących danego podmiotu**
* **Utrata części danych przekazywanych przez API (brak kolumny na rachunki bankowe w `PodmiotVatEntity`)**
* **Do bazy danych zapisywana jest data wprowadzona przez użytkownika w formularzu**

#### TESTY DZIAŁANIA BEZ SIECI

| Scenariusz | Oczekiwane zachowanie | Zachowanie zaobserwowane         |
| :--- | :--- |:---------------------------------|
| **1. Zapis dokumentu i weryfikacja VAT online** (dodanie „Test zapisu”, usunięcie innego dokumentu, sprawdzenie poprawnego NIP-u) | Dokument „Test zapisu” trafia na listę, usunięty znika, a dane podmiotu VAT zostają zapisane w bazie lokalnej (`podmioty_vat`). | Zgodne z zachowaniem oczekiwanym |
| **2. Uruchomienie aplikacji po restarcie w trybie samolotowym** | Aplikacja uruchamia się bez zawieszenia i od razu wyświetla zapisane dokumenty (w tym „Test zapisu”); usunięty dokument nadal nie występuje na liście. | Zgodne z zachowaniem oczekiwanym          |
| **3. Wpisanie wcześniej zapisanego NIP-u bez sieci** | Dane podmiotu pojawiają się automatycznie z lokalnej bazy Room bez konieczności połączenia z API. | Zgodne z zachowaniem oczekiwanym      |
| **4. Odświeżenie zapisanego NIP-u bez sieci** („Sprawdź w Białej Liście”) | Pojawia się komunikat *„Brak połączenia z Internetem.”*, ale wcześniej zapisane dane firmy pozostają widoczne na ekranie. | Zgodne z zachowaniem oczekiwanym     |
| **5. Sprawdzenie nowego (niezapisanego) NIP-u bez sieci** | Wyświetla się komunikat *„Brak połączenia z Internetem.”*, brak danych podmiotu, pozostałe funkcje aplikacji działają poprawnie. | Zgodne z zachowaniem oczekiwanym      |
| **6. Edycja dokumentu i zmiana przypięcia bez sieci** | Zmiany zapisują się w lokalnej bazie Room i są widoczne po ponownym uruchomieniu aplikacji. | Zgodne z zachowaniem oczekiwanym     |
| **7. Powrót do sieci i ponowne sprawdzenie NIP-u** | Po wyłączeniu trybu samolotowego komunikat błędu znika, a rekord w bazie `podmioty_vat` i widok na ekranie aktualizują się danymi z API. | Zgodne z zachowaniem oczekiwanym    |

### MIGRACJA SCHEMATU

W encji `PodmiotVatEntity` dodana została kolumna `rachunkiBankowe`, dzięki czemu możliwe jest zapisanie w lokalnej bazie wszystkich danych przekazanych przez API.
Migracja schematu została przeprowadzona w sposób automatyczny - Room samodzielnie wygenerował nowy schemat bazy danych (plik `2.json` w katalogu `shared/schemas`). Metoda ta została wybrana ze względu na to, że nie dokonano dużych zmian w schemacie bazy danych.
Po aktualizacji wersji bazy do `2`, zbudowaniu projektu (wygenerowany został plik `2.json`) i uruchomieniu aplikacji, wcześniej zapisane dokumenty i dane z API były nadal dostępne.

### PRYWATNOŚĆ I USUWANIE DANYCH

#### KLASYFIKACJA DANYCH PRZECHOWYWANYCH PRZEZ APLIKACJĘ

| Kategoria | Przykłady danych w aplikacji                                                                                                                                                                                                                                                                                                                                                                   | Uzasadnienie zbierania                                                                                                                                    |
| :--- |:-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:----------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Dane zwykłe** | Ustawienia aplikacji w `DataStore` (`darkMode`, `compactView`, `biometricLock`, `sizeUnit`, `sortowanie`), słownik kategorii (`kategorie`), metadane techniczne dokumentów (`mimeType`, `sizeInBytes`, `createdAt`, `isPinned`, `status`), metadane zapytań VAT (`statusVat`, `requestId`, `dataSprawdzenia`)                                                                                  | Dane te są niezbędne do prawidłowego działania aplikacji, konfiguracji ustawień przez użytkownika oraz do organizacji dokumentów.                         |
| **Dane osobowe** | Nazwy i tytuły dokumentów (`title`, `fileName`), lokalna ścieżka do zdjęcia (`imagePath`) oraz dane podmiotów gospodarczych z rejestru VAT (NIP, REGON, KRS, nazwa, adres, rachunki bankowe — w przypadku JDG są to dane osobowe przedsiębiorcy)                                                                                                                                               | Przechowywane lokalnie w celu realizacji głównej funkcji aplikacji (katalogowanie dokumentów oraz weryfikacja kontrahentów z dostępem offline).           |
| **Dane wrażliwe** | Na obecnym etapie aplikacja nie przechowuje danych zdrowotnych, biometrycznych ani innych danych wrażliwych (planowane jest dodanie zabezpieczenia biometrycznego, dlatego w aplikacji znajduje się flaga logiczna `biometricLock`). Treść dokumentów i zdjęć dodawanych przez użytkownika może zawierać dane wrażliwe, dlatego są one przechowywane tylko i wyłącznie lokalnie na urządzeniu. | Dzięki minimalizacji zbierania danych oraz brakowi korzystania z zewnętrznego serwera aplikacji zmniejszone zostaje ryzyko naruszenia prywatności danych. |

#### FUNKCJA USUNIĘCIA WSZYSTKICH DANYCH UŻYTKOWNIKA

W aplikacji (w `Ustawieniach`) została zaimplementowana funkcja usunięcia wszystkich danych użytkownika (baza i ustawienia) z potwierdzeniem wykonania operacji. Po wykorzystaniu tej funkcji wszystkie dokumenty zostają usuwane łącznie z ustawieniami (jeśli zostały zmienione przez użytkownika). Dodatkowo usunięte zostają dane podmiotu VAT, które zostały wcześniej zapisane w bazie danych. Użytkownik zostaje przeniesiony na pustą zakładkę `Dokumenty`.
---

W projekcie wykorzystano model językowy AI - Gemini.
Narzędzie wykorzystano do:
1. Przygotowania kodu
2. Wsparcia podczas przygotowywania dokumentacji projektu
