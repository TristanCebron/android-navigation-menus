# Modni katalog – uporabniška navigacija in delo z meniji

Android aplikacija (Java, Material 3) pri predmetu **Razvoj mobilnih aplikacij – Naloga 8**.
Aplikacija je katalog modnih izdelkov, razdeljen na kategorije **Obutev**, **Oblačila** in **Dodatki**.
Na enem mestu prikazuje vse načine uporabniške navigacije v Androidu (Back, Up/Ancestral, Descendant, Lateral)
ter navigacijski predal, zavihke, sezname, kontekstni meni in meni z možnostmi.

Avtor: **Tristan Cebron** · Šolski center Nova Gorica

## Zaslonske slike

| Glavni zaslon | Navigacijski predal | Kategorije (zavihki) |
|:---:|:---:|:---:|
| ![Glavni zaslon](docs/screenshots/01_glavni_zaslon.png) | ![Predal](docs/screenshots/02_navigacijski_predal.png) | ![Zavihki](docs/screenshots/03_kategorije_zavihki.png) |

| Mrežni prikaz | Kontekstni meni | Podrobnosti izdelka |
|:---:|:---:|:---:|
| ![Mreža](docs/screenshots/04_mrezni_prikaz.png) | ![Kontekstni meni](docs/screenshots/05_kontekstni_meni.png) | ![Podrobnosti](docs/screenshots/06_podrobnosti.png) |

| Obrazec (dodaj/uredi) | Meni z možnostmi | Nastavitve |
|:---:|:---:|:---:|
| ![Obrazec](docs/screenshots/07_obrazec.png) | ![Meni](docs/screenshots/08_meni_z_moznostmi.png) | ![Nastavitve](docs/screenshots/09_nastavitve.png) |

| Temna tema | Ikona aplikacije |
|:---:|:---:|
| ![Temna tema](docs/screenshots/10_temna_tema.png) | ![Ikona](docs/screenshots/11_ikona.png) |

## Funkcionalnosti

- **Glavni zaslon (Parent Screen)** – naziv in opis aplikacije, vrtiljak (Carousel) 6 priporočenih izdelkov,
  gumbi kategorij in seznam vseh izdelkov.
- **Navigacijski predal** (`DrawerLayout` + `NavigationView`) – odpre se z ikono ☰ ali s potegom od levega roba;
  glava z logotipom (`nav_header_main.xml`) in možnosti Domov, Obutev, Oblačila, Dodatki, Priljubljeno,
  Nastavitve, Deli aplikacijo, O aplikaciji (`drawer_menu.xml`). Po izbiri se predal samodejno zapre.
- **Kategorije izdelkov** – `TabLayout` + `ViewPager2` + `FragmentStateAdapter` + `TabLayoutMediator`;
  vsak zavihek je svoj fragment. Prehod s klikom ali potegom (Lateral Navigation) ne ustvarja vnosov v skladu aktivnosti.
- **Seznam in mreža** – `RecyclerView` z `LinearLayoutManager` / `GridLayoutManager`, preklop prek menija.
- **Podrobnosti izdelka** – `DetailActivity` (ID prek `Intent`), daljši opis v `ScrollView`, dodatni podatki.
- **Up navigacija** – `android:parentActivityName` v `AndroidManifest.xml`
  (Podrobnosti → Kategorije (pravi zavihek) → Glavni zaslon).
- **Kontekstni meni** (`context_menu.xml`) ob dolgem dotiku na element seznama, mreže, vrtiljaka in na podrobnostih:
  Uredi, Deli, Izbriši, Priljubljeno, Kopiraj. Lasten `ContextMenuRecyclerView` poskrbi, da se operacija izvede nad pravim elementom.
- **Meni z možnostmi** (`menu_main.xml`) – iskanje (`SearchView`), dodajanje, preklop seznam/mreža (ikone v naslovni vrstici),
  razvrščanje (naziv A–Ž / Ž–A, cena, ocena, najnovejši), filter po kategoriji in priljubljenih, nastavitve, o aplikaciji (Overflow Menu).
- **CRUD** – dodajanje (FAB), urejanje (obrazec z že izpolnjenimi podatki, preverjanje obveznih polj),
  brisanje s potrditvenim `AlertDialog`, deljenje (`Intent.ACTION_SEND`), kopiranje (`ClipboardManager`).
- **Priljubljeni** – dodajanje/odstranjevanje (z možnostjo Razveljavi) in ločen seznam.
- **Nastavitve** (`SharedPreferences`) – tema (sistemska/svetla/temna), velikost pisave, privzeti prikaz,
  privzeto razvrščanje, prikaz vrtiljaka, ponastavitev podatkov.
- **Trajno shranjevanje** – SQLite (`SQLiteOpenHelper`); začetni podatki (18 izdelkov) se vstavijo samo ob prvi inicializaciji.
- **Tablica (sw600dp)** – Master/Detail: seznam in podrobnosti drug ob drugem.
- Lastna ikona aplikacije (prilagodljiva vektorska ikona: nakupovalna vrečka s srcem).

## Hierarhija zaslonov

```mermaid
flowchart LR
    M[MainActivity<br/>Glavni zaslon] -->|Descendant| C[CategoriesActivity<br/>Obutev / Oblačila / Dodatki]
    C <-->|Lateral – zavihki| C
    C -->|Descendant| D[DetailActivity<br/>Podrobnosti]
    M -->|vrtiljak| D
    D -.->|Up| C
    C -.->|Up| M
    M --> F[FavoritesActivity]
    M --> E[EditProductActivity]
    M --> S[SettingsActivity]
    M --> A[AboutActivity]
```

## Struktura projekta

```
app/src/main/java/.../
├── MainActivity.java          # predal, vrtiljak, kategorije, vsi izdelki, Options Menu
├── CategoriesActivity.java    # TabLayout + ViewPager2 (+ Master/Detail na tablici)
├── DetailActivity.java        # podrobnosti, Up navigacija, kontekstni meni
├── EditProductActivity.java   # obrazec za dodajanje/urejanje
├── FavoritesActivity.java     # seznam priljubljenih
├── SettingsActivity.java      # nastavitve
├── AboutActivity.java         # o aplikaciji
├── data/                      # Product, ProductDbHelper (SQLite), ProductRepository, SeedData
├── ui/                        # ProductListFragment, adapterji, ContextMenuRecyclerView, DetailBinder
└── util/                      # Prefs, CatalogState, ProductActions, MenuHelper, ...
app/src/main/res/
├── layout/   activity_main.xml, app_bar_main.xml, content_main.xml, nav_header_main.xml, ...
├── menu/     drawer_menu.xml, menu_main.xml, menu_list.xml, menu_detail.xml, context_menu.xml
└── values/   strings.xml (vsa besedila), colors.xml, themes.xml
```

## Zagon in namestitev APK

1. Projekt odprite v Android Studiu in počakajte na Gradle sync.
2. **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
3. Datoteka se ustvari v `app/build/outputs/apk/debug/app-debug.apk`.
4. APK prenesite na telefon (USB ali oblak) in ga namestite (dovolite nameščanje iz neznanih virov)
   ali pa telefon povežite z USB-razhroščevanjem in kliknite **Run**.

Zahteve: Android 9.0 (API 28) ali novejši.

## Odgovori na vprašanja iz učnega lista

| # | Odgovor | # | Odgovor | # | Odgovor |
|---|---|---|---|---|---|
| 1 | a – Back in Up Navigation | 11 | b – povezava z XML menijem | 21 | a – `registerForContextMenu()` v `onCreate()` |
| 2 | c – sklad zgodovine aktivnosti | 12 | d – prikaz in izbira zavihkov | 22 | c – `onCreateContextMenu()` |
| 3 | b – nadrejeni → podrejeni | 13 | a – ViewPager2 | 23 | b – `onContextItemSelected()` |
| 4 | d – podrejeni → nadrejeni | 14 | c – FragmentStateAdapter | 24 | d – izbran element vs. splošne funkcije |
| 5 | a – Lateral Navigation | 15 | b – sinhronizacija TabLayout in ViewPager2 | 25 | a – `Intent.ACTION_SEND` |
| 6 | c – AndroidManifest.xml | 16 | d – Ne, ista hierarhična raven | 26 | c – ClipboardManager |
| 7 | b – `android:parentActivityName` | 17 | a – seznam + podrobnosti | 27 | b – AlertDialog.Builder |
| 8 | d – DrawerLayout | 18 | c – GridLayoutManager | 28 | d – Create, Read, Update, Delete |
| 9 | a – glava in menijske možnosti predala | 19 | b – res/menu | 29 | a – SharedPreferences |
| 10 | c – postavitev glave predala | 20 | d – `onCreateContextMenu()`, ki jo lahko prepišemo | 30 | c – shranjevanje in osvežitev prikazov |
