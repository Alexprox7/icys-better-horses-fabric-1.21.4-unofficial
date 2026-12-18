# Changelog — Icy's Better Horses (Unofficial) 1.21.4 Fabric

## 2.1.8+unofficial.1-fab-1.21.4 (17/12/2026)

Porting non ufficiale da 1.21.1 Fabric (sorgente e751687) a Minecraft 1.21.4, Fabric Loader 0.17.0, Fabric API 0.119.3.

- Porting delle API 1.21.2–1.21.4: render state, GUI (`guiTextured`, `drawSpecial`), id di blocchi e oggetti,
  ricette nel formato 1.21.2, `ServerLevel` nei metodi di danno, input da tastiera, componente `ENCHANTABLE`.
- Dipendenze: GeckoLib 4.8.5, Modonomicon 1.21.4 (1.116.x). Tolto `theme.json` del manuale (formato più recente).
- PowerKeys: le razze sono nel tag `powerkeys:native_mounts`, quindi la sella di PowerKeys le tratta come cavalli
  normali (calci e carica restano quelli di Icy's).
- Conversione: il cavallo speciale di PowerKeys mantiene UUID e statistiche (il mantello viene ritirato a sorte).
- Nuova opzione `icy_swimming` (accesa di default): galleggiamento e spinta in acqua di Icy's; spenta lascia il
  nuoto delle altre mod del modpack.
- Test automatici: Fabric Client GameTest (`src/gametest`).

Limiti e parti non verificate: vedi `KNOWN_ISSUES.md`.
