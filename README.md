# SweeterBytes

SweeterBytes è un progetto (nato in ambito scolastico) che mette la tecnologia mobile al servizio del **benessere digitale**: l'obiettivo è **prevenire e ridurre dinamiche di cyberbullismo e comunicazione tossica**, aiutando gli utenti a riflettere prima di inviare messaggi o durante le interazioni.  
Il progetto è stato presentato e premiato nell'ambito del *Premio Nazionale sull'Innovazione Digitale* (Anitec-Assinform) nella categoria "Sicurezza web e contrasto al bullismo".  


---

## Struttura del repository

Questo repository è organizzato come progetto **multi-modulo** (Gradle) con **due app** e **una libreria condivisa**:

- **`sweeterbytes-core/`**  
  Libreria condivisa (core) con logiche riutilizzabili tra le app: modelli, utility, servizi comuni, e (se previsto) componenti per analisi/valutazione dei contenuti.

- **`sweeterbytes-social/`**  
  App dedicata alle **interazioni testuali** (messaggi/chat). L'obiettivo è supportare l'utente nella comunicazione, riducendo il rischio di inviare contenuti offensivi o problematici.

- **`sweeterbytes-voice/`**  
  App dedicata alle **interazioni vocali** (conversazioni). L'obiettivo è promuovere una comunicazione più rispettosa anche in contesti "live".

> Nota: i dettagli delle feature dipendono dallo stato del progetto e dalle implementazioni correnti nei moduli.

---

## Requisiti

- **Android Studio** (versione recente consigliata)
- **Android SDK** installato tramite Android Studio
- **Gradle** (gestito dal progetto tramite wrapper)
- (Consigliato) **JDK** compatibile con la versione di Android Studio/AGP in uso

