# Icy's Better Horses — porting NON UFFICIALE 1.21.4 (Fabric)

> **English:** this is an **unofficial** Minecraft **1.21.4 Fabric** port of
> [Icy's Better Horses](https://github.com/Icywhenhot/Icy-s-Better-Horses) by **Icywhenhot**, based on commit `e751687`
> (1.21.1). It is not the official version and is not endorsed by the author: please do not report its problems to them.
> Bare Minimum License. The guide is in Italian.

Cavalli come compagni di lunga durata: proprietà e legame, quindici razze con abilità diverse, equipaggiamento, carri e
molti miglioramenti alla guida.

📖 **[Guida rapida](GUIDA.md)** · [Jar da scaricare](../../releases) · [README originale](README_ORIGINAL.md) · [wiki dell'autore](https://icywhenhot.github.io/Icy-s-Better-Horses/)

## Cosa cambia rispetto all'originale

- Porting completo a Minecraft 1.21.4: rendering, interfacce, ricette, danni, tasti.
- Nuova opzione **`icy_swimming`** (accesa di base): spegnila se vuoi lasciare il nuoto a cavallo a un'altra mod.
- Integrazione con **PowerKeys**: le razze sono trattate come cavalli normali, e il cavallo speciale di PowerKeys
  mantiene identità e statistiche quando diventa una razza.
- Test automatici in gioco (`src/gametest`).

## Requisiti

| | |
|---|---|
| Minecraft | 1.21.4 |
| Loader | Fabric Loader 0.17.0 |
| Obbligatorie | Fabric API 0.119.3, GeckoLib 4.8.5, Modonomicon per 1.21.4 (1.116.x) |
| Facoltative | Mod Menu e Cloth Config, per le opzioni in gioco |

## Compilare

Serve un JDK 21:

```bash
./gradlew build -x test     # jar in build/libs/
```

Per avviare il gioco in sviluppo, le librerie contenute nel jar di Modonomicon (fiber, commonmark) vanno estratte in
`dev-libs/`: Loom non le carica da sole. Dettagli in [docs/port/BUILD_AND_TEST.md](docs/port/BUILD_AND_TEST.md).

## Crediti e licenza

Mod originale, grafica e modelli: **© 2026 Icywhenhot**, *Bare Minimum License v1.0* (`LICENSE`). La licenza permette i
port derivati; le **risorse** (texture, modelli, suoni) si possono usare solo come parte della mod e non vanno estratte
o ridistribuite a parte.
