package com.example.usernavigationandworkingwithmenus.data;

import android.database.sqlite.SQLiteDatabase;

import static com.example.usernavigationandworkingwithmenus.data.Product.*;

/**
 * Začetni katalog izdelkov (3 kategorije x 6 izdelkov). Vstavi se samo ob prvi inicializaciji
 * podatkovne zbirke oziroma ob ročni ponastavitvi v nastavitvah.
 */
final class SeedData {

    private SeedData() {
    }

    private static final long DAY = 24L * 60 * 60 * 1000;

    static Product[] products() {
        return new Product[]{
                // ---------------- OBUTEV ----------------
                new Product("Tekaški copati Veter", "Korak", CAT_FOOTWEAR, TYPE_SNEAKER, 0, GENDER_UNISEX,
                        89.99, 4.7f, true,
                        "Lahki tekaški copati z blažilnim podplatom za vsakodnevni trening.",
                        "Tekaški copati Veter so zasnovani za tekače, ki iščejo udobje tudi na daljših razdaljah. "
                                + "Zgornji del iz zračne mrežaste tkanine skrbi za prezračevanje stopala, peta je dodatno "
                                + "ojačana za stabilnost. Podplat iz pene z visoko stopnjo povratne energije zmanjša "
                                + "obremenitev sklepov, gumijasti protizdrsni vzorec pa zagotavlja dober oprijem na asfaltu "
                                + "in makadamu.\n\nPrimerni so za rekreativni tek, hojo in fitnes. Teža para v velikosti 42 "
                                + "je le 520 g. Vložek je odstranljiv in pralen."),
                new Product("Pohodni čevlji Triglav", "Vrh", CAT_FOOTWEAR, TYPE_BOOT, 4, GENDER_UNISEX,
                        139.90, 4.8f, true,
                        "Nepremočljivi pohodni čevlji za zahtevnejše gorske poti.",
                        "Pohodni čevlji Triglav so izdelani iz kakovostnega nubuk usnja z vodoodbojno membrano, ki "
                                + "stopala ohranja suha tudi v dežju in snegu. Visok gleženjski del nudi oporo na "
                                + "kamnitem terenu, trd podplat z globokim profilom pa zanesljiv oprijem pri vzponu in "
                                + "spustu.\n\nVezalke z zaponkami omogočajo natančno prilagajanje. Primerni za planinarjenje, "
                                + "večdnevne ture in zimske sprehode."),
                new Product("Usnjeni mokasini Klasik", "Usnjarna Kranj", CAT_FOOTWEAR, TYPE_SNEAKER, 9, GENDER_MEN,
                        99.00, 4.3f, false,
                        "Elegantni ročno šivani mokasini iz mehkega telečjega usnja.",
                        "Mokasini Klasik so ročno šivani v manjši delavnici. Mehko telečje usnje se hitro prilagodi "
                                + "obliki stopala, usnjena podloga pa poskrbi za prijeten občutek tudi brez nogavic. "
                                + "Tanek gumijast podplat je nevpadljiv in protizdrsen.\n\nPrimerni za poslovne "
                                + "priložnosti, poroke in vsakdanjo elegantno kombinacijo."),
                new Product("Zimski škornji Snežinka", "Vrh", CAT_FOOTWEAR, TYPE_BOOT, 5, GENDER_WOMEN,
                        119.50, 4.5f, false,
                        "Topli škornji s podlogo iz umetnega krzna za mrzle dni.",
                        "Škornji Snežinka ohranjajo toploto do -20 °C. Notranjost je obložena z mehkim umetnim krznom, "
                                + "zunanji del pa je iz vodoodbojnega materiala. Podplat iz termoplastične gume ostane "
                                + "prožen tudi pri nizkih temperaturah.\n\nStranska zadrga olajša obuvanje, odsevni "
                                + "detajli pa poskrbijo za boljšo vidnost v temi."),
                new Product("Platneni copati Poletje", "Mestni slog", CAT_FOOTWEAR, TYPE_SNEAKER, 7, GENDER_UNISEX,
                        39.90, 4.1f, false,
                        "Lahki platneni copati za sproščene poletne dni.",
                        "Platneni copati Poletje so izdelani iz 100 % organskega bombaža. So izjemno lahki, zračni in "
                                + "jih lahko operete v pralnem stroju pri 30 °C. Gumijasta kapica in podplat "
                                + "zagotavljata vzdržljivost.\n\nNa voljo v več živahnih barvah – kombinirajte jih s "
                                + "kratkimi hlačami ali kavbojkami."),
                new Product("Športni sandali Soča", "Korak", CAT_FOOTWEAR, TYPE_SNEAKER, 2, GENDER_UNISEX,
                        49.90, 4.2f, false,
                        "Nastavljivi sandali za vodo, plažo in lažje pohode.",
                        "Sandali Soča imajo tri nastavljive pasove s sprijemalnim zapiranjem in hitro sušeč podplat. "
                                + "Anatomsko oblikovan vložek podpira stopalni lok, profil podplata pa se dobro oprijema "
                                + "mokrih kamnov.\n\nOdlična izbira za rafting, kanjoning ali sprehod ob reki."),

                // ---------------- OBLAČILA ----------------
                new Product("Bombažna majica Osnova", "Lan in bombaž", CAT_CLOTHES, TYPE_TSHIRT, 0, GENDER_UNISEX,
                        19.90, 4.4f, false,
                        "Klasična majica s kratkimi rokavi iz organskega bombaža.",
                        "Majica Osnova je osnovni kos vsake garderobe. Izdelana je iz debelejšega organskega bombaža "
                                + "(180 g/m²), ki po pranju ohrani obliko. Okrogel izrez je ojačan z rebrastim robom.\n\n"
                                + "Kroj je raven in udoben, primeren za samostojno nošenje ali pod srajco."),
                new Product("Puhovka Alpe", "Vrh", CAT_CLOTHES, TYPE_JACKET, 2, GENDER_WOMEN,
                        179.00, 4.9f, true,
                        "Lahka in topla puhovka z naravnim puhom za zimo.",
                        "Puhovka Alpe je polnjena z 90 % račjega puha, ki zagotavlja odlično toplotno izolacijo ob zelo "
                                + "majhni teži. Zunanji material je vetrovno in vodoodbojen, kapuca pa snemljiva.\n\n"
                                + "Puhovko lahko stisnete v priloženo vrečko, zato je primerna tudi za potovanja in "
                                + "gorske ture."),
                new Product("Kavbojke Ravne", "Mestni slog", CAT_CLOTHES, TYPE_PANTS, 0, GENDER_MEN,
                        69.90, 4.2f, false,
                        "Kavbojke ravnega kroja iz trpežnega denima.",
                        "Kavbojke Ravne so sešite iz denima z dodatkom elastana za večjo udobnost gibanja. "
                                + "Klasičen kroj s petimi žepi in kovinskimi zakovicami.\n\nPrimerne za vsakdan, "
                                + "v službi ali na izletu."),
                new Product("Pulover iz merino volne", "Lan in bombaž", CAT_CLOTHES, TYPE_JACKET, 6, GENDER_UNISEX,
                        84.50, 4.6f, true,
                        "Mehak pulover, ki greje in ne zbada.",
                        "Pulover je spleten iz fine merino volne, ki uravnava telesno temperaturo in ne zadržuje vonjav. "
                                + "Volna je mehka in ne zbada, zato pulover lahko nosite neposredno na koži.\n\n"
                                + "Priporočamo ročno pranje ali program za volno pri 30 °C."),
                new Product("Lanena srajca Bled", "Mestni slog", CAT_CLOTHES, TYPE_TSHIRT, 3, GENDER_MEN,
                        54.90, 4.0f, false,
                        "Zračna lanena srajca za vroče poletne dni.",
                        "Srajca Bled je izdelana iz 100 % lanu, ki odlično vpija vlago in se hitro suši. "
                                + "Rahlo ohlapen kroj in kokosovi gumbi ji dajejo sproščen videz.\n\nLepo se poda "
                                + "h kratkim hlačam ali lanenim hlačam za poletne večere."),
                new Product("Športna trenirka Start", "Korak", CAT_CLOTHES, TYPE_PANTS, 8, GENDER_UNISEX,
                        64.90, 4.3f, false,
                        "Udobna trenirka za trening in prosti čas.",
                        "Trenirka Start je izdelana iz mehke bombažne mešanice z notranjo flis podlogo. Hlače imajo "
                                + "elastičen pas z vrvico in stranske žepe na zadrgo.\n\nPrimerna za trening, "
                                + "potovanja in lenobne nedelje."),

                // ---------------- DODATKI ----------------
                new Product("Ročna ura Klasika", "Časovnik", CAT_ACCESSORIES, TYPE_WATCH, 5, GENDER_UNISEX,
                        149.00, 4.8f, true,
                        "Minimalistična ura z jeklenim ohišjem in usnjenim paščkom.",
                        "Ura Klasika ima ohišje iz nerjavečega jekla premera 40 mm, safirno steklo in japonski "
                                + "kvarčni mehanizem. Vodotesna je do 5 bar.\n\nUsnjeni pašček lahko brez orodja "
                                + "zamenjate z jeklenim ali tekstilnim. Priložena je darilna škatla."),
                new Product("Usnjena torba Ljubljana", "Usnjarna Kranj", CAT_ACCESSORIES, TYPE_BAG, 4, GENDER_WOMEN,
                        129.90, 4.7f, true,
                        "Prostorna ročna torba iz naravno strojenega usnja.",
                        "Torba Ljubljana je izdelana iz rastlinsko strojenega usnja, ki s časom dobi lepo patino. "
                                + "Notranjost ima predal za prenosnik do 13\", dva žepa in obesek za ključe.\n\n"
                                + "Ročaja sta dovolj dolga za nošenje na rami, priložen je tudi snemljiv naramni pas."),
                new Product("Sončna očala Jadran", "Mestni slog", CAT_ACCESSORIES, TYPE_GLASSES, 3, GENDER_UNISEX,
                        59.90, 4.1f, false,
                        "Polarizirana sončna očala z UV400 zaščito.",
                        "Očala Jadran imajo polarizirana stekla, ki zmanjšajo bleščanje od vode in ceste ter "
                                + "blokirajo 100 % UVA in UVB žarkov. Okvir je iz lahkega acetata.\n\nPriložena sta "
                                + "trda škatlica in krpica iz mikrovlaken."),
                new Product("Volnena kapa Pohorje", "Vrh", CAT_ACCESSORIES, TYPE_BEANIE, 7, GENDER_UNISEX,
                        24.90, 4.4f, false,
                        "Topla pletena kapa s cofom.",
                        "Kapa Pohorje je spletena iz mešanice volne in akrila ter podložena s flisom, zato ne zbada. "
                                + "Velik cof iz umetnega krzna je snemljiv.\n\nEna velikost ustreza večini."),
                new Product("Nahrbtnik Vandrovec", "Vrh", CAT_ACCESSORIES, TYPE_BAG, 6, GENDER_UNISEX,
                        74.90, 4.6f, true,
                        "Nahrbtnik s 25 l prostornine za izlete in mesto.",
                        "Nahrbtnik Vandrovec ima oblazinjen hrbtni del z zračnimi kanali, prsni pas in žep za "
                                + "vodni mehur. Material je vodoodbojen, zadrge so zaščitene pred dežjem.\n\n"
                                + "Ločen predal za prenosnik in organizator za drobne predmete."),
                new Product("Usnjena denarnica Fina", "Usnjarna Kranj", CAT_ACCESSORIES, TYPE_BAG, 9, GENDER_MEN,
                        34.90, 4.2f, false,
                        "Tanka denarnica z zaščito RFID.",
                        "Denarnica Fina ima prostor za 8 kartic, predal za bankovce in žep za kovance. Vgrajena "
                                + "zaščita RFID preprečuje nepooblaščeno branje brezstičnih kartic.\n\nIzdelana iz "
                                + "polnozrnatega usnja, ki s časom postane še lepše."),
        };
    }

    static void insertAll(SQLiteDatabase db) {
        Product[] items = products();
        long now = System.currentTimeMillis();
        for (int i = 0; i < items.length; i++) {
            Product p = items[i];
            p.createdAt = now - (long) (items.length - i) * DAY; // različni datumi za razvrščanje
            p.favorite = (i == 1 || i == 7 || i == 12); // nekaj začetnih priljubljenih
            db.insert(ProductDbHelper.TABLE, null, ProductDbHelper.toValues(p));
        }
    }
}
