# User Stories

*Prioriteter = Høj, Mellem, Lav, Meget lav*

---

## US1 – Upload af faktura (Høj)

**Som butikschef vil jeg kunne uploade en pdf-faktura, så jeg slipper for manuelt at registrere mine indkøb.**

**Acceptkriterier:**
1. Systemet skal kunne modtage en pdf fil.
2. Brugeren skal kunne uploade en pdf fil fra deres computer.
3. Systemet skal åbne stifinder, når upload knap bliver trykket.
4. Systemet skal afvise filtyper der ikke møder formatet.
5. Brugeren skal modtage bekræftelse hvis upload er succesfuld.
6. Brugeren skal modtage fejlbesked hvis upload fejler.

**Tasks:**
1. Opret HTML side til faktura upload.
2. Implementer filvælger og upload funktionalitet.
3. Implementer frontend validering af filformat.
4. Opret Faktura-Controller.
5. Opret POST endpoint til upload.
6. Implementer backend validering af filtype.
7. Implementer håndtering af fejl upload.

---

## US2 – Automatisk identificering af leverandør (Høj)

**Som butikschef vil jeg have, at systemet automatisk identificerer leverandøren på en faktura, så mine indkøb registreres hos den korrekte leverandør.**

**Acceptkriterier:**
1. Systemet skal automatisk identificere leverandørens navn på en uploadet faktura.
2. Systemet skal kunne genkende tidligere registrerede leverandører.
3. Systemet skal kunne registrere nye leverandører.
4. Systemet må ikke oprette dubletter af eksisterende leverandører.
5. Fakturaen skal tilknyttes den identificerede leverandør.
6. Brugeren skal informeres, hvis leverandøren ikke kan identificeres.

**Tasks:**
1. Undersøg AI-modeller til aflæsning af PDF-fakturaer.
2. Opsæt forbindelse til AI API.
3. Opret AiService.
4. Implementer afsendelse af PDF til AI API.
5. Lav AI-prompt til aflæsning af PDF.
6. Opret AiResponse til modtagelse af AI-output.
7. Implementer konvertering af AI-output til Java-objekter.
8. Opret Supplier entitet.
9. Opret Invoice entitet.
10. Opret relation mellem Supplier og Invoice.
11. Opret SupplierRepository.
12. Opret SupplierService.
13. Implementer registrering af nye leverandører.
14. Implementer fejlhåndtering ved manglende leverandøroplysninger.

---

## US3 – Automatisk aflæsning af varer (Høj)

**Som butikschef vil jeg have, at systemet automatisk aflæser varer og deres indkøbspriser fra en faktura, så jeg undgår manuelt at gå igennem hver varelinje.**

**Acceptkriterier:**
1. Systemet skal automatisk kunne identificere varelinjer på en faktura.
2. Systemet skal kunne aflæse varernes navne.
3. Systemet skal kunne aflæse antallet af indkøbte varer og deres mængdeenhed.
4. Systemet skal kunne aflæse varernes indkøbspriser pr. enhed.
5. Systemet skal kunne skelne mellem enhedspris og samlet pris.
6. Systemet skal kunne aflæse fakturaer fra forskellige leverandører inden for det aftalte scope.

**Tasks:**
1. Undersøg fakturaformater fra forskellige leverandører.
2. Opret Product entitet.
3. Opret InvoiceLine entitet.
4. Opret relation mellem Product og Supplier.
5. Opret relation mellem Invoice og InvoiceLine.
6. Opret relation mellem Product og InvoiceLine.
7. Udvid AI-prompt til aflæsning af fakturaoplysninger og varelinjer.
8. Udvid AICallResponse med fakturaoplysninger og varelinjer.
9. Implementer mapping fra AI-output til modelklasser.
10. Implementer validering af aflæste oplysninger.
11. Implementer fejlhåndtering ved manglende eller ugyldige oplysninger.
12. Test AI-aflæsning med forskellige fakturaformater.
13. Sammenlign AI-output med de originale fakturaer.

---

## US4 – Registrering af indkøbspriser (Høj)

**Som butikschef vil jeg have, at mine varers indkøbspriser gemmes, så de kan bruges til fremtidige prissammenligninger.**

**Acceptkriterier:**
1. Systemet skal kunne gemme fakturaens oplysninger.
2. Systemet skal kunne gemme varerne fra fakturaen.
3. Systemet skal kunne gemme varernes indkøbspriser.
4. Systemet skal kunne genkende tidligere registrerede varer fra samme leverandør.
5. Systemet skal registrere nye varer, hvis de ikke tidligere er registreret hos leverandøren.
6. Systemet må ikke oprette dubletter af eksisterende varer hos samme leverandør.
7. Indkøbspriser skal være tilknyttet deres respektive fakturaer.
8. Tidligere indkøbspriser må ikke overskrives ved registrering af nye priser.
9. Systemet skal undgå dobbeltregistrering af samme faktura.

**Tasks:**
1. Opsæt database og databaseforbindelse.
2. Opret InvoiceRepository.
3. Opret ProductRepository.
4. Opret InvoiceLineRepository.
5. Opret InvoiceService.
6. Opret ProductService.
7. Implementer genkendelse af eksisterende varer hos en leverandør.
8. Implementer registrering af nye varer.
9. Implementer lagring af fakturaoplysninger.
10. Implementer lagring af varelinjer og indkøbspriser.
11. Implementer kontrol af fakturadubletter.
12. Integrer registrering af faktura med upload-endpointet.
13. Test registrering af nye og eksisterende varer.

---

## US5 – Sammenligning af indkøbspriser (Høj)

**Som butikschef vil jeg kunne sammenligne en vares aktuelle indkøbspris med dens seneste tidligere indkøbspris hos samme leverandør, så jeg kan afgøre, om jeg burde justere min salgspris.**

**Acceptkriterier:**
- Systemet skal kunne finde den seneste tidligere registrerede pris på den samme vare hos den samme leverandør.
- Systemet skal sammenligne den aktuelle indkøbspris med den seneste tidligere indkøbspris.
- Systemet skal vise den tidligere indkøbspris og den aktuelle indkøbspris.
- Systemet skal beregne forskellen mellem de to priser i kroner.
- Systemet skal kunne vise prisændringen i procent.
- Systemet skal informere brugeren, hvis der ikke findes en tidligere pris at sammenligne med.

**Tasks:**
- **T5.1:** Opret metode til at hente den aktuelle indkøbspris.
- **T5.2:** Opret metode til at finde den seneste tidligere pris på samme vare hos samme leverandør.
- **T5.3:** Implementer logik til at sammenligne de to priser.
- **T5.4:** Implementer beregning af prisforskel i kroner.
- **T5.5:** Implementer beregning af prisændring i procent.
- **T5.6:** Opret API-endpoint, der returnerer prissammenligningen.
- **T5.7:** Design en visning til prissammenligningen.
- **T5.8:** Vis tidligere pris, aktuel pris og prisforskel.
- **T5.9:** Vis besked, hvis der ikke findes en tidligere pris.

---

## US6 – Visuelt overblik over prisændringer (Høj)

**Som butikschef vil jeg have et visuelt overblik over ændringer i mine indkøbspriser, så jeg hurtigt kan identificere en vare der kræver min opmærksomhed.**

**Acceptkriterier:**
- Systemet skal vise en oversigt over de varer, hvor der er registreret en prisændring.
- Systemet skal markere varer med prisstigning med rødt.
- Systemet skal markere varer med uændret pris med grønt.
- Systemet skal markere varer med prisfald med blåt.
- Systemet skal vise varens navn og aktuelle indkøbspris.
- Systemet skal vise forskellen mellem den tidligere og aktuelle indkøbspris.

**Tasks:**
- **T6.1:** Opret en oversigtsside til prisændringer.
- **T6.2:** Opret API-endpoint, der henter prisændringer.
- **T6.3:** Implementer logik til at identificere prisstigninger.
- **T6.4:** Implementer logik til at identificere prisfald.
- **T6.5:** Implementer logik til at identificere uændrede priser.
- **T6.6:** Vis prisstigninger med rød farve.
- **T6.7:** Vis uændrede priser med grøn farve.
- **T6.8:** Vis prisfald med blå farve.
- **T6.9:** Vis varenavn, aktuel pris og prisforskel.

---

## US7 – Manuel ændring i fakturaen (Mellem)

**Som butikschef vil jeg have muligheden for at ændre fejlagtige fakturaoplysninger, så mine prissammenligninger er baseret på korrekt data.**

**Acceptkriterier:**
- Brugeren skal kunne vælge en tidligere uploadet faktura.
- Systemet skal vise fakturaens registrerede oplysninger.
- Brugeren skal kunne rette fejlagtige vareoplysninger.
- Brugeren skal kunne rette en vares indkøbspris.
- Systemet skal gemme de ændrede oplysninger.
- Systemet skal anvende de rettede oplysninger i fremtidige prissammenligninger.

**Tasks:**
- **T7.1:** Opret funktion til at vælge en tidligere uploadet faktura.
- **T7.2:** Opret API-endpoint til at hente fakturaoplysninger.
- **T7.3:** Vis fakturaens registrerede oplysninger.
- **T7.4:** Opret redigeringsfunktion til vareoplysninger.
- **T7.5:** Opret redigeringsfunktion til indkøbspriser.
- **T7.6:** Opret API-endpoint til at opdatere fakturaoplysninger.
- **T7.7:** Implementer validering af de ændrede oplysninger.
- **T7.8:** Gem de rettede oplysninger i databasen.

---

## US8 – Leverandøroversigt (Mellem)

**Som butikschef vil jeg kunne se en oversigt over mine leverandører, så jeg nemt kan finde deres varer og tidligere fakturaer.**

**Acceptkriterier:**
- Systemet skal vise en oversigt over alle registrerede leverandører.
- Systemet skal vise leverandørens navn.
- Brugeren skal kunne vælge en leverandør fra oversigten.
- Systemet skal vise de varer, der er registreret hos den valgte leverandør.
- Systemet skal vise tidligere fakturaer fra den valgte leverandør.
- Systemet skal informere brugeren, hvis der ikke findes nogen fakturaer eller varer hos leverandøren.

**Tasks:**
- **T8.1:** Opret en side til leverandøroversigten.
- **T8.2:** Opret API-endpoint til at hente alle leverandører.
- **T8.3:** Hent leverandørerne fra databasen.
- **T8.4:** Vis leverandørens navn i oversigten.
- **T8.5:** Opret funktion til at vælge en leverandør.
- **T8.6:** Opret API-endpoint til at hente varer fra en bestemt leverandør.
- **T8.7:** Opret API-endpoint til at hente fakturaer fra en bestemt leverandør.
- **T8.8:** Vis leverandørens varer.
- **T8.9:** Vis leverandørens tidligere fakturaer.
- **T8.10:** Vis besked, hvis leverandøren ikke har registrerede varer eller fakturaer.

---

## US9 – Prishistorik (Mellem)

**Som butikschef vil jeg kunne se en vares indkøbspris over en længere periode, så jeg kan identificere en langsigtet prisudvikling.**

**Acceptkriterier:**
- Når en vare er indkøbt på mindst to forskellige fakturaer over tid, vises en kronologisk oversigt over varens indkøbspriser og fakturadatoer på varens detaljeside.
- Brugeren kan filtrere visningen på tidsperioder (f.eks. 3 mdr., 6 mdr., 1 år eller alle).
- Hvis en vare kun har én registreret pris, vises denne uden fejlmeddelelser.

**Tasks:**
- **Database:** Sikre at prishistorik gemmes pr. varelinje knyttet til fakturadato og leverandør, så historiske priser ikke overskrives.
- **Backend:** Udvikle endpoint til at hente alle historiske priser for et specifikt vare-ID sorteret efter dato samt understøtte datofiltrering.
- **Frontend:** Bygge en prishistorik-visning (tabel eller graf) på varens detaljeside.
- **Test:** Skrive unit-test for udtræk og sortering af prishistorik.

---

## US10 – Håndtering af nyt sortiment (Mellem)

**Som butikschef vil jeg tydeligt kunne se hvilke varer der er nye, og derfor ikke har nogen prisændring.**

**Acceptkriterier:**
- Når en uploadet faktura indeholder en vare, der ikke tidligere er registreret hos den pågældende leverandør, markeres varen tydeligt med teksten eller mærkatet "Ny vare".
- I kolonnen for prisændring vises "N/A" eller "Ingen historik" i stedet for 0 kr. eller 0 %.
- Varen oprettes automatisk i systemet, så fremtidige indkøb sammenlignes med denne pris.

**Tasks:**
- **Backend:** Implementere opslag i varetabellen på varenummer/EAN og leverandør ved indlæsning af fakturalinjer.
- **Backend:** Tilføje en markering (f.eks. `isNewProduct = true`) på fakturalinjen, hvis der ikke findes tidligere historik.
- **Frontend:** Tilføje "Ny vare"-markering i fakturaoversigten og tilpasse prisændringskolonnen, så den viser "N/A" ved nye varer.
- **Test:** Teste upload af faktura med både kendte og nye varer.

---

## US11 – Baseline sammenligningspris (Meget lav)

**Som butikschef vil jeg kunne uploade en faktura som baseline, som fremtidige fakturaer sammenlignes med, så jeg kan få et overblik over en vares priser under normale omstændigheder.**

**Acceptkriterier:**
- Ved upload af en faktura kan butikschefen markere valgmuligheden "Sæt som baseline", hvorefter priserne på fakturaen gemmes som referencepunkt for varerne.
- Ved fremtidige fakturaer beregnes og vises prisafvigelsen i forhold til den valgte baseline-pris.
- Hvis en ny faktura markeres som baseline for samme varer/leverandør, opdateres referenceprisen, så der kun er én aktiv baseline pr. vare.

**Tasks:**
- **Database:** Tilføje et felt til at markere baseline-status på fakturaen eller gemme en baseline-pris på varen.
- **Backend:** Opdatere upload-flowet til at gemme baseline-markeringen og tilpasse prissammenligningen til at regne ud fra baseline-prisen.
- **Frontend:** Tilføje en afkrydsningsboks ("Brug som baseline") ved upload samt en kolonne til visning af afvigelse fra baseline i fakturaoversigten.
- **Test:** Verificere at upload af baseline-faktura sætter referenceprisen, og at efterfølgende fakturaer beregner afvigelsen korrekt.
