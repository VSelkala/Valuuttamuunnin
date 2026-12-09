# Valuuttakurssisovellus

## Projektin kuvaus

Valuuttakurssisovellus on Android-sovellus, jonka avulla käyttäjä voi muuntaa valuuttoja sekä tarkastella valuuttakurssien historiallista kehitystä. Sovellus hakee valuuttojen viitekurssit Suomen Pankin tarjoamasta avoimesta API-rajapinnasta ja hyödyntää niitä valuuttamuunnoksissa ja kurssikehityksen esittämisessä.

Sovellus on toteutettu Kotlin-ohjelmointikielellä Android Studiossa käyttäen Jetpack Compose -käyttöliittymäkirjastoa.

## Toiminnallisuudet

### Valuuttamuunnin

- **Valuuttakurssien hakeminen:** Sovellus hakee saatavilla olevat valuuttakurssit Suomen Pankin API-rajapinnasta automaattisesti käynnistyksen yhteydessä.
- **Lähtö- ja kohdevaluutan valinta:** Käyttäjä voi valita haluamansa valuutat pudotusvalikoista. Oletusvaluuttoina ovat euro (EUR) ja Yhdysvaltain dollari (USD).
- **Valuuttalista:** Valittavissa olevat valuutat muodostetaan automaattisesti API-rajapinnasta saatujen tietojen perusteella. Valikossa näytetään valuuttakoodi ja valuutan nimi.
- **Vaihtokurssin laskeminen:** Käyttäjä käynnistää laskennan painikkeella. Sovellus laskee valittujen valuuttojen välisen vaihtokurssin jo ladattujen tietojen perusteella ilman uutta API-kutsua.
- **Kurssipäivän näyttäminen:** Laskennan yhteydessä näytetään myös käytettyjen kurssien päivämäärä.
- **Virhetilanteiden käsittely:** Sovellus huomioi esimerkiksi epäonnistuneet API-haut ja tilanteet, joissa valituille valuutoille ei löydy yhteistä kurssipäivää.
- **Käyttöliittymä:** Valuuttamuuntimessa on selkeät valuuttavalinnat, toimintopainike, latausilmaisin ja erillinen tuloskortti.

### Historiallinen kurssikehitys

- **Valuutan valinta:** Käyttäjä voi valita tarkasteltavan valuutan samasta valuuttalistasta kuin valuuttamuuntimessa.
- **Tarkastelujakson valinta:** Kurssikehitystä voi tarkastella yhden, kolmen tai kymmenen vuoden ajalta.
- **Historiatietojen hakeminen:** Tiedot haetaan API-rajapinnasta käyttäjän painaessa hakupainiketta. Näin tarpeettomia verkkopyyntöjä ei tehdä valintojen muuttamisen yhteydessä.
- **Kurssikehityksen kuvaaja:** Haetut tiedot esitetään graafisena viivakaaviona, joka näyttää valuutan arvon kehityksen suhteessa euroon.
- **Havaintopisteiden tarkastelu:** Kuvaajaa napauttamalla käyttäjä voi valita yksittäisen havaintopisteen ja nähdä sen päivämäärän sekä kurssiarvon.
- **Lataus- ja virhetilanteet:** Historiatietojen haun aikana näytetään latausilmaisin. Mahdolliset hakemiseen liittyvät virheet käsitellään sovelluksessa.

## Käytetyt teknologiat

- Kotlin
- Android Studio
- Jetpack Compose
- Material 3
- Retrofit
- OkHttp
- Gson
- Kotlin Coroutines
- Suomen Pankin avoin API-rajapinta

## API-rajapinta

Sovellus käyttää Suomen Pankin Reference Rates -rajapintaa:

[https://api.boffsaopendata.fi/referencerates/v2/](https://api.boffsaopendata.fi/referencerates/v2/)

Rajapinta tarjoaa euroon perustuvia valuuttojen viitekursseja eri päivämääriltä. Sovellus hakee rajapinnasta sekä tuoreita että historiallisia kurssitietoja.

API-kutsut toteutetaan Retrofit-kirjastolla, ja vastauksen JSON-muotoinen sisältö käsitellään Gson-kirjastolla. Verkkopyyntöjen suorittamiseen käytetään Kotlin Coroutines -korutiineja, jotta ne eivät estä käyttöliittymän toimintaa.

## Vaihtokurssin laskentaperiaate

Rajapinnan tarjoamat viitekurssit perustuvat euroon (EUR). Sovellus laskee kahden muun valuutan välisen vaihtokurssin vertaamalla niiden eurokursseja.

Laskennassa käytetään seuraavaa kaavaa:

**Vaihtokurssi = Kohdevaluutan EUR-kurssi / Lähtövaluutan EUR-kurssi**

Euron oma kurssikerroin on 1,0.

Esimerkiksi jos yhden euron arvo on 1,10 USD ja 0,85 GBP, dollarin ja punnan välinen vaihtokurssi saadaan jakamalla kohdevaluutan kurssi lähtövaluutan kurssilla.

Laskennassa huomioidaan myös valuuttojen yhteinen kurssipäivä, jotta vertailussa käytetään keskenään vertailukelpoisia tietoja.

## Sovelluksen käyttö

Sovelluksessa on kaksi näkymää, joiden välillä käyttäjä voi siirtyä alareunan navigoinnin avulla.

### Valuuttamuunnin

1. Käynnistä sovellus ja odota, että valuuttakurssit haetaan.
2. Valitse lähtövaluutta.
3. Valitse kohdevaluutta.
4. Paina **Hae vaihtokurssi** -painiketta.
5. Sovellus näyttää lasketun vaihtokurssin ja käytetyn kurssipäivän.

### Kurssikehitys

1. Siirry kurssikehityksen näkymään.
2. Valitse tarkasteltava valuutta.
3. Valitse tarkastelujaksoksi 1, 3 tai 10 vuotta.
4. Paina **Hae kurssikehitys** -painiketta.
5. Sovellus näyttää haetun ajanjakson kurssikehityksen kuvaajana.
6. Napauta kuvaajaa tarkastellaksesi yksittäisen havaintopisteen päivämäärää ja kurssia.

## Projektin tavoite

Projektin tavoitteena on harjoitella Android-sovelluskehitystä Kotlinilla, Jetpack Compose -käyttöliittymien rakentamista sekä ulkoisen REST API -rajapinnan hyödyntämistä.

Projektin aikana on harjoiteltu muun muassa verkkopyyntöjen käsittelyä, JSON-datan lukemista, tietomallien muodostamista, korutiinien käyttöä, käyttöliittymän tilanhallintaa sekä datan käsittelyä ja graafista esittämistä. Lisäksi projektissa on pyritty erottamaan sovelluksen käyttöliittymä ja taustalla tapahtuva sovelluslogiikka toisistaan.