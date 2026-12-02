# PiedeMove – Privacy policy / Informativa sulla privacy

Last updated / Ultimo aggiornamento: 2026-12-02
Contact / Contatto: `<CONTACT_EMAIL>`

> **Owner notes (delete before publishing).**
> - Fill `<CONTACT_EMAIL>` and, if you want, a developer name.
> - Host it at a stable public URL and paste that URL in Play Console (App content → Privacy policy).
>   Easiest: GitHub Pages for this repo (Settings → Pages → `main` / `/docs`, then the URL is
>   `https://lucacraft89.github.io/piedemove/store/privacy-policy`), or the raw file
>   `https://github.com/LucaCraft89/piedemove/blob/main/docs/store/privacy-policy.md`.
>   Play wants a URL that is a normal web page, not a PDF download; the GitHub "blob" page works,
>   Pages is cleaner. Keep the URL stable: Play checks it again at each review.
> - Every statement below was written from the source code on 2026-12-02. If a release changes what
>   leaves the phone, update this file in the same commit.
> - Retention of the third-party services is **their** policy, not verified here; the text says so.

---

## English

PiedeMove is a free, open-source public-transport planner for Turin. The developer runs no server:
the app talks directly to the public services listed below. There are **no accounts, no
advertising, no analytics, no crash-reporting service and no Google services** in the app.

### What stays on your phone

Never sent to the developer or to anyone else by the app:

- **Your location.** The app uses it to draw your position on the map, to offer "from my location",
  to find nearby stops and to follow a live trip. Location is used only while the app is open, or
  while a live trip you started is running (see "Live trip" below).
- Saved places, favourites, Casa / Lavoro shortcuts, settings, trip history and statistics. They are
  stored in the app's private storage on your phone and removed when you uninstall the app or clear
  its data.
- The last live-trip log (used for "Segnala un problema"). It stays on the phone. It leaves only if
  **you** copy it, or tap the button that opens a pre-filled GitHub issue (the issue text omits
  positions; the full log, with positions rounded to about 11 m, is only copied to the clipboard if
  you ask).
- Downloaded map-line and walking-path data, cached in the app's private storage.

### What goes over the network, and who sees it

The app makes ordinary HTTPS requests. Each of these servers can see your **IP address**, the time
of the request, and the request itself. The developer receives none of it.

| Service | What is sent | Why |
|---|---|---|
| GTT S.p.A. (`gtt.to.it`, `percorsieorari.gtt.to.it`) | Requests for the public timetable file and the real-time feeds (delays, vehicle positions, alerts). No search text, no location. | Timetables and live data |
| Regione Piemonte open-data portal (`api.smartdatanet.it`) | Request for the regional bus timetable file. | Regional bus timetables |
| OpenFreeMap (`tiles.openfreemap.org`) | Map tile, style and font requests for the part of the map you look at. | Base map |
| Photon by Komoot (`photon.komoot.io`) | The **text you type** in search, a Piemonte bounding box, and, when the app knows one, a **reference point** (your position or the map position) used to rank nearby results. | Place search |
| Overpass API mirrors (`overpass-api.de`, `overpass.kumi.systems`, `overpass.private.coffee`) | Map-data queries for a rectangle of the GTT service area. | Street and track geometry for line drawing and walking paths |
| GitHub (`github.com`) | Requests for two small data manifests and files published on the project's releases. | Updated line and walking-path data |

If you install the GitHub (sideload) build of the app, it also asks `api.github.com` once a day
whether a newer version exists. The Google Play and F-Droid-style builds do not make this request.

These services have their own privacy policies and retention periods, which the developer does not
control. Place search is optional: if you never use it, nothing you type is sent.

### Live trip

When you start a live trip the app asks for notification permission and runs a notification-backed
foreground service that keeps receiving your location while the screen is off, so that it can tell
you when to get off. It also keeps the screen's wake lock as needed and vibrates for cues. The
service stops when the trip ends or you tap "Termina". Location is processed on the phone only.

### Permissions

Internet / network state (feeds, tiles, search); precise and approximate location (position dot,
nearby stops, live trip); foreground service (location) and notifications (live-trip notification);
vibration (get-off cues); wake lock (live trip).

### Children

The app is not directed at children and collects no personal data.

### Your rights

The developer holds no personal data about you. For GDPR requests about the third-party services
above, contact those services. Questions about this policy: `<CONTACT_EMAIL>`.

### Changes

Changes are published in this file in the project repository,
https://github.com/LucaCraft89/piedemove, with the date above.

---

## Italiano

PiedeMove è un pianificatore di trasporto pubblico per Torino, gratuito e open source. Lo
sviluppatore non gestisce alcun server: l'app contatta direttamente i servizi pubblici elencati
sotto. Nell'app **non ci sono account, pubblicità, statistiche d'uso, servizi di segnalazione
crash né servizi Google**.

### Cosa resta sul telefono

L'app non lo invia allo sviluppatore né ad altri:

- **La tua posizione.** Serve a disegnare il punto sulla mappa, a proporre "dalla mia posizione", a
  trovare le fermate vicine e a seguire un viaggio live. La posizione si usa solo con l'app aperta o
  durante un viaggio live avviato da te (vedi "Viaggio live").
- Luoghi salvati, preferiti, scorciatoie Casa / Lavoro, impostazioni, storico dei viaggi e
  statistiche: stanno nella memoria privata dell'app e spariscono quando disinstalli l'app o ne
  cancelli i dati.
- Il registro dell'ultimo viaggio live (per "Segnala un problema"). Resta sul telefono; esce solo se
  **lo copi tu** o tocchi il pulsante che apre una segnalazione GitHub precompilata (il testo della
  segnalazione non contiene posizioni; il registro completo, con posizioni arrotondate a circa
  11 m, viene solo copiato negli appunti se lo chiedi).
- I dati scaricati delle linee e dei percorsi pedonali, nella memoria privata dell'app.

### Cosa passa in rete e chi lo vede

L'app fa normali richieste HTTPS. Ognuno di questi server può vedere il tuo **indirizzo IP**,
l'orario e la richiesta. Lo sviluppatore non riceve nulla.

| Servizio | Cosa viene inviato | Perché |
|---|---|---|
| GTT S.p.A. (`gtt.to.it`, `percorsieorari.gtt.to.it`) | Richieste del file orari pubblico e dei flussi in tempo reale (ritardi, posizione dei mezzi, avvisi). Nessun testo di ricerca, nessuna posizione. | Orari e tempo reale |
| Portale open data Regione Piemonte (`api.smartdatanet.it`) | Richiesta del file orari dei bus extraurbani. | Bus extraurbani |
| OpenFreeMap (`tiles.openfreemap.org`) | Richieste di tessere, stile e font per la zona di mappa che guardi. | Mappa di base |
| Photon di Komoot (`photon.komoot.io`) | Il **testo che scrivi** nella ricerca, un riquadro che copre il Piemonte e, quando l'app ne conosce uno, un **punto di riferimento** (la tua posizione o quella della mappa) per ordinare i risultati vicini. | Ricerca di luoghi |
| Mirror Overpass (`overpass-api.de`, `overpass.kumi.systems`, `overpass.private.coffee`) | Richieste di dati cartografici per un rettangolo dell'area di servizio GTT. | Geometria di strade e binari per disegnare le linee e i percorsi a piedi |
| GitHub (`github.com`) | Richieste di due piccoli manifest e dei relativi file pubblicati nelle release del progetto. | Dati aggiornati di linee e percorsi pedonali |

Se installi la versione GitHub (APK fuori da uno store), l'app chiede anche una volta al giorno a
`api.github.com` se esiste una versione più recente. Le versioni distribuite da Google Play e
IzzyOnDroid non fanno questa richiesta.

Questi servizi hanno informative e tempi di conservazione propri, che lo sviluppatore non controlla.
La ricerca di luoghi è facoltativa: se non la usi, nulla di ciò che scrivi viene inviato.

### Viaggio live

Quando avvii un viaggio live l'app chiede il permesso per le notifiche e avvia un servizio in primo
piano, con notifica, che continua a ricevere la posizione a schermo spento per avvisarti quando
scendere. Usa anche il blocco dello stato di sospensione quando serve e vibra per gli avvisi. Il
servizio si ferma a fine viaggio o toccando "Termina". La posizione è elaborata solo sul telefono.

### Permessi

Internet / stato rete (flussi, mappa, ricerca); posizione precisa e approssimata (punto sulla
mappa, fermate vicine, viaggio live); servizio in primo piano (posizione) e notifiche (notifica del
viaggio live); vibrazione (avvisi di discesa); wake lock (viaggio live).

### Minori

L'app non è rivolta ai minori e non raccoglie dati personali.

### I tuoi diritti

Lo sviluppatore non detiene dati personali che ti riguardano. Per richieste GDPR relative ai servizi
di terzi sopra elencati, rivolgiti a quei servizi. Domande su questa informativa: `<CONTACT_EMAIL>`.

### Modifiche

Le modifiche sono pubblicate in questo file nel repository del progetto,
https://github.com/LucaCraft89/piedemove, con la data indicata sopra.
