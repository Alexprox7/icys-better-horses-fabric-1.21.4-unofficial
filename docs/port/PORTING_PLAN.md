# Icy's Better Horses → Minecraft 1.21.4 Fabric (port non ufficiale)

Stato: **approvato da Alexprox7 il 17/12/2026**.

Decisioni di Alexprox7 (17/12/2026):
1. Base `e751687`: sì.
2. `swim_mode` con default `modpack`: sì.
3. PowerKeys: i cavalli di Icy's vanno trattati "come una normale sella" (tag `native_mounts`), e **PowerKeys deve riconoscere calci e le altre peculiarità** dei cavalli (attacco e speciale → calcio, carica, abilità). Quindi va fatto il modulo compat in PowerKeys, come per Mowzie.
4. Il cavallo speciale di PowerKeys **può essere convertito** in razza.
5. Modonomicon: sì.
- Il backup del mondo non serve: la conversione dei cavalli va bene.

## 1. Fonti e scelta della base

| Fonte | MC | Note |
| --- | --- | --- |
| Release 2.1.8 (Modrinth, `reference/jars/`) | 1.21.1 Fabric | Richiede GeckoLib 4.7.5–<5 e Modonomicon |
| Ramo `1.21.1-fab` al commit `e751687` (9/11/2026) | 1.21.1 Fabric | 2.1.8 più 8 correzioni (wander, kick infinito, spettatore, flash dell'inventario, cooldown del legame…) |
| Ramo `1.21.1-fab` HEAD `026aa1b` (6/12/2026) | 1.21.1 Fabric | "2.5.0" **mai pubblicata**, rifatta in un giorno (1839 file). Toglie GeckoLib a favore di "native rig rendering" e dipende da `icys_lib`, una libreria privata che non esiste online |
| Ramo `1.21.11-fab` | 1.21.11 Fabric | 2.1.8 con GeckoLib 5. Utile come **oracolo** per le API 1.21.2+ (render state, equipaggiamento) |
| Nessuna build 1.21.2–1.21.10 | | Nessun fork che porti alla 1.21.4 |

**Base scelta: `e751687`** (2.1.8 + correzioni di novembre, 347 file Java, nomi Mojang).
- È la versione più vicina (stesso loader e stessa serie 1.21).
- È la stessa versione che si gioca oggi, più correzioni di bug.
- Le dipendenze esistono per la 1.21.4. **GeckoLib 4.8.5** è già nel modpack. **Modonomicon** `1.21.4-1.116.2` serve solo per il manuale in gioco ed è un'aggiunta nuova al modpack.
- La 2.5.0 non è utilizzabile: manca `icys_lib` e il codice non è stato rilasciato né provato. Se l'autore la pubblicherà, si potrà riportare in seguito.

Licenza: **BML 1.0**. Il port è un'opera derivata ed è ammesso nei modpack pubblici (§7). Regole da rispettare:
- tenere LICENSE e copyright nel jar;
- chiamarlo "Unofficial port" (§8);
- non pubblicarlo da solo su Modrinth/CurseForge (§4);
- non estrarre gli asset (§3).

## 2. Cosa fa la mod (in breve)

- **15 razze** come **entità nuove** (`icys-better-horses:arabian_horse`, `shire_horse`…, tutte sottoclassi di `Horse`) con modelli, mantelli, biomi, statistiche e abilità. Ci sono anche genetica, sessi e puledri.
- I **cavalli vanilla vengono convertiti** in una razza (`BhVanillaHorseSwap`). Si conservano UUID, tag, nome e proprietario: il codice copia l'NBT completo.
- Proprietà e **legame** 0–100 con bonus fino a +75%, **ruota dei comandi** (segui/resta/vaga/casa), fischio, registro dei cavalli, `/horse trust`, resurrezione.
- **Cavalcata**: 4 andature, auto-ride, free look, due cavalieri, impennata, mining da cavallo, trasparenza, step height.
- **Equipaggiamento**: sella potenziata, ferri, medkit, imbracatura da planata, tappeti/stendardi, **carro** (GeckoLib) con aratro.
- **Combattimento**: carica, calcio, difesa del padrone, spavento.
- **Manuale** Modonomicon e config JSON lato server con Mod Menu/Cloth Config.

## 3. Confronto con le mod cavalli già nel modpack

Mod attive che toccano i cavalli: **HorseBuff 2.2.1**, **Horseman 1.5.1**, **Leaf Me Alone 1.0.1**, **HorseExpert**, **RideHUD**, **PowerKeys**. Sono già disattivate: call-your-horse, copper-horseshoes. Craft Saddle e craftsaddles aggiungono solo ricette.

| Funzione | Oggi nel modpack | Icy's | Proposta |
| --- | --- | --- | --- |
| **Attraversare le foglie** | Leaf Me Alone: **tutte** le foglie, per **qualunque** mob cavalcato da un giocatore (anche quelli di PowerKeys). Horseman: solo il blocco più basso | Tutte le foglie, ma **solo i cavalli** | **Tenere Leaf Me Alone**. Copre già tutto quello che copre Icy's, e in più gli altri mob. Le due mod danno lo stesso risultato (collisione vuota) e possono convivere |
| **Galleggiare** | HorseBuff: spinta in su di 0,08 a ogni tick appena l'acqua supera la soglia di salto (≈0,4 blocchi), quindi il cavallo sta alto e "rimbalza" sul pelo dell'acqua. Horseman: nuoto tenendo il salto | `SwimBoost`: spinta solo oltre **1 blocco** d'acqua, quindi il cavallo sta più immerso | Vedi sotto |
| **Velocità in acqua** | Ipotesi da misurare: la spinta di HorseBuff porta il cavallo fuori dall'acqua per una parte dei tick. Lì vale la velocità "in aria" di Horseman (+50%, `increase_horse_airborne_speed`). Da qui l'effetto "veloce" | ×1,125 ma con **tetto 0,3 blocchi/tick** (≈6 m/s) per il cavallo cavalcato. Toglie proprio l'effetto veloce | **Opzione di config nel port** `swim_mode`: `modpack` (default: si spengono la spinta e il tetto di Icy's e lavorano HorseBuff e Horseman come oggi) oppure `icy` (comportamento originale). Si misura in un test la velocità in acqua con e senza |
| Step height da cavallo | HorseBuff +0,1, Horseman +0,1, PowerKeys | Modificatore proprio, più lo step height per razza | Si sommano. Da provare sulle scale. Proposta: dopo la prova, spegnere `stepHeight` in HorseBuff |
| Mining da cavallo | HorseBuff (+5), Horseman (+5) | Sì | Già ridondante oggi (il tetto è la velocità normale). Innocuo |
| Niente impennata/sgroppata | HorseBuff `noBuck`, Horseman `ridden_horse_prevent_rearing` | Impennata **comandata** (feature) | Conflitto possibile: HorseBuff/Horseman potrebbero bloccare l'impennata voluta di Icy's. Da provare; eventualmente si spegne `noBuck` |
| Cavallo trasparente guardando giù | HorseBuff `pitchFade`, Horseman `transparent_horse` | `transparent_horses` | Tre implementazioni dello stesso effetto: se ne tiene una sola (proposta: Icy's) |
| Testa abbassata | HorseBuff, Horseman | Modello proprio | Da vedere in gioco. Rischio di testa abbassata due volte |
| Free look | Horseman `free_camera` | Free look | Doppione: spegnerne uno (proposta: Icy's) |
| Wander del cavallo sellato | HorseBuff `noWander`, Horseman raggio 16 | Comandi segui/resta/vaga/casa | Icy's è più completo. HorseBuff `noWander` potrebbe annullare il comando "vaga". Da provare |
| Chiamare il cavallo | Horseman (corno di rame), PowerKeys (Ins/Canc) | Fischio + registro | Tutti e tre funzionano su UUID. Da provare insieme |
| Legare alla staccionata, cavallo in barca, cassa con le cesoie, neve polverosa, inventario giocatore/cavallo, HUD della cavalcata | Horseman, HorseBuff, RideHUD | In parte (HUD, inventario, ferri sulla neve) | I mixin sulle stesse schermate (GuiMixin, HorseInventoryScreen) sono il rischio maggiore di crash o di doppio disegno. Si verifica con l'audit dei mixin nella copia del modpack |
| Statistiche | HorseExpert, Horseman, Jade | Jade e statistiche di razza | Convivono |

**Mod che potrebbero diventare superflue** (da decidere **dopo** la prova in gioco, non ora):
- **HorseBuff**: restano utili solo il nuoto (se vuoi il galleggiamento "alto"), le barche, il cavallo jeb_ e il tetto ai lama. Quasi tutto il resto lo fa già Icy's o Horseman.
- **Horseman**: lo terrei. Ha funzioni che Icy's non ha (legare, corno, barche, fix MC-100830, velocità in aria).
- **Leaf Me Alone**: da tenere, perché vale anche per i mob di PowerKeys.

## 4. PowerKeys

Il problema principale: PowerKeys considera "cavalcatura universale" ogni mob cavalcato **che non è** nel tag `powerkeys:native_mounts`, e su questi prende il controllo del movimento. Le 15 razze di Icy's sono entità nuove e non sono nel tag. **Senza intervento, PowerKeys guiderebbe i cavalli di Icy's** e sostituirebbe andature, auto-ride e salto.

Proposta (A):
- Il port include `data/powerkeys/tags/entity_type/native_mounts.json` con `"replace": false` e `#icys-better-horses:horses`. In questo modo **PowerKeys non va modificato**.
- I cavalli di Icy's si cavalcano con le meccaniche di Icy's.
- Da PowerKeys hanno tutto quello che hanno i cavalli vanilla: compagni segui/resta/attacca, Ins/Canc (chiama e manda a casa), casa, cavalcature speciali, protezione dai danni.
- Il cavallo speciale di PowerKeys (vanilla) viene convertito in razza da Icy's. Il codice conserva UUID e tag (`pk_special_mount`, casa) e gli attributi (velocità 0,8, scala 1,25…), ma va **verificato in un test**. In alternativa si esclude dalla conversione ogni cavallo con tag `pk_special_mount`.
- Facoltativo, con una piccola modifica a PowerKeys simile a quella fatta per Mowzie (modulo compat): i tasti PowerKeys "attacco da cavallo" e "mount_special" attivano il **calcio** e la **carica** di Icy's.

Alternativa (B): lasciare che PowerKeys guidi le razze come gli altri mob. Si perdono andature e auto-ride di Icy's. La sconsiglio.

## 5. Differenze tecniche previste (1.21.1 → 1.21.4)

- **Rendering entità (1.21.2)**: `EntityRenderState`, i modelli ricevono lo stato e non più l'entità. Riguarda i renderer delle razze, `HorseModelMixin`, `LivingEntityRendererMixin`, `AbstractHorseRendererMixin`, `EntityRenderDispatcherRiderMixin` e gli strati (tappeti, stendardi, armature). È la parte più pesante. **Oracolo: il ramo 1.21.11** che le ha già.
- **GeckoLib 4.7 (1.21.1) → 4.8.5 (1.21.4)**: il carro e gli eventuali oggetti GeckoLib passano al render state di GeckoLib 4.8 (`GeoRenderState`, `addRenderData`).
- **Entità**: `EntityType.Builder.build(ResourceKey)`, `EntitySpawnReason`, `hurtServer`, `finalizeSpawn`, `isClientSide`. Le tabelle di `references/api-changes.md` e `mcport apply` coprono gran parte dei casi.
- **Ricette e oggetti (1.21.2–1.21.4)**: proprietà degli Item con `setId`, equipaggiamento con `Equippable`/`EquipmentAsset`, modelli degli oggetti in `assets/*/items/` (1.21.4). Gli script `fix_recipes.py` e la conversione dei modelli sono nel testkit.
- **Input (1.21.2)**: `Input` diventa `ClientInput` + `Input` record. Riguarda `KeyboardInputMixin` e auto-ride.
- **Modonomicon** 1.120 → 1.116 (versione più vecchia per la 1.21.4): le API del manuale vanno adattate. Le pagine custom (`book/`) sono a rischio.
- Mixin di compatibilità (MCA, Point Blank, Trotting Wagons, Galosphere, Farm & Charm, Touhou Maid) **solo se la mod esiste per la 1.21.4**, altrimenti `@Pseudo`/plugin come nell'originale. Nessuna di queste è nel modpack.

## 6. Rischi con il modpack

- **Mixin sovrapposti** con Horseman e HorseBuff sugli stessi metodi (`AbstractHorse.travel/getRiddenInput`, `Gui`, schermata inventario, renderer cavallo): rischio di crash all'avvio (`defaultRequire 1`) o di effetti doppi.
- **Conversione dei cavalli esistenti nei mondi di Alexprox7**: è irreversibile per scelta di design. Prima del primo avvio vero serve un **backup del mondo**, ed esiste anche `BhHorseBackup`. In ogni caso la prova va fatta prima in una copia.
- Sodium, Iris e Complementary sui modelli GeckoLib: già funzionanti con Mowzie.
- Jade, Accessories, Stack to Nearby Chests, Dynamic Crosshair e Friends&Foes hanno mixin su `AbstractHorse` o sulla schermata del cavallo.

## 7. Fasi

1. **Progetto**: copia di `e751687` in `port/`, Loom per 1.21.4, Fabric API 0.119.3, GeckoLib 4.8.5, Modonomicon 1.21.4-1.116.2, Cloth/ModMenu/Jade per la 1.21.4. Git locale.
2. **Compilazione**: `mcport apply`, poi ciclo degli errori (rendering, item ed equipaggiamento, GeckoLib, Modonomicon).
3. **Mixin**: controllo statico, audit a runtime, confronto con i mixin di Horseman e HorseBuff.
4. **Dev test**: `runClient` e Fabric client gametest. Test previsti: spawn delle 15 razze, conversione del vanilla, breeding, legame, ruota dei comandi, carro, acqua (velocità misurata), foglie, salvataggio e caricamento.
5. **Copia del modpack** (`prepare-prod.sh`): audit, test con HorseBuff, Horseman, Leaf Me Alone e PowerKeys, misura della velocità in acqua nelle due modalità `swim_mode`.
6. **PowerKeys**: tag `native_mounts` (sempre), più il modulo calcio/carica se lo approvi. Test: cavalcatura, compagni, Ins/Canc, cavallo speciale convertito.
7. **Prova in gioco di Alexprox7**, poi la decisione su quali mod cavalli togliere.

## 8. Decisioni per Alexprox7

1. Base **2.1.8 + correzioni di novembre** (`e751687`) invece della 2.5.0 non pubblicata. OK?
2. **Acqua**: aggiungere `swim_mode` con default `modpack` (resta il comportamento di oggi). OK?
3. **PowerKeys**: proposta A (meccaniche di Icy's più le funzioni PowerKeys dei cavalli vanilla). Vuoi anche calcio e carica di Icy's sui tasti PowerKeys di attacco e speciale, con una piccola modifica a PowerKeys?
4. **Cavallo speciale PowerKeys**: va convertito in una razza di Icy's (aspetto nuovo, stesso cavallo), oppure resta vanilla?
5. **Modonomicon** è una mod nuova nel modpack, richiesta da Icy's per il manuale. Va bene?
