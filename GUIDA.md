# Guida a Icy's Better Horses

## Per iniziare

1. **Doma** un cavallo come sempre: diventa tuo.
2. Il **legame** cresce mentre gli resti vicino (entro 10 blocchi) e migliora le sue capacità.
3. Crea la **Upgraded Saddle**: apre gli spazi per l'equipaggiamento.
4. Lo **Stable Handbook** (un libro più un ingrediente a tema) è il manuale in gioco.

## Tasti

| Azione | Tasto |
|---|---|
| Fischia al cavallo / scheda informativa in sella | P |
| Ruota dei comandi (segui, resta, vaga, torna a casa…) | R, guardando il cavallo |
| Elenco di tutti i tuoi cavalli | G |
| Andatura su / giù (fermo, passo, trotto, galoppo leggero, galoppo) | V / Z |
| Impennata | H |
| Visuale libera (tieni premuto) | Ctrl sinistro |
| Apri il carro | Alt sinistro |
| Carica accesa / spenta | B |

Si cambiano in *Opzioni → Comandi → Icy's Better Horses*.

## Le quindici razze

| Classe | Razze | Vantaggio comune |
|---|---|---|
| **Corsa** | Purosangue, Arabo, Quarter Horse | velocità: scatto al galoppo, resistenza, partenza da fermo |
| **Guerra** | Frisone, Andaluso, Mustang | non si spaventano; il medkit dura il doppio |
| **Tiro** | Percheron, Clydesdale, Shire, Belga | trainano carri senza rallentare; carica più forte |
| **Pony** | Islandese, Haflinger | salgono 2 blocchi, non temono cadute sotto i 15 blocchi, camminano sulla neve polverosa |
| **Western** | Morgan, American Paint, Appaloosa | più veloci su sentieri, ghiaia, pietrisco e mattoni |

Alcune abilità di razza:

- **Andaluso**: protegge il cavaliere e incassa al suo posto un colpo mortale.
- **Clydesdale**: devia le frecce. **Frisone**: i mob perdono interesse per te.
- **Percheron e Islandese**: ragnatele, sabbia delle anime e miele non li rallentano.
- **Mustang**: segnala i nemici vicini e cura sé stesso e il cavaliere.
- **American Paint**: segna le strutture sulla mappa e dà Saccheggio. **Appaloosa**: visione notturna, e il bestiame lo segue.
- **Shire e Belga**: in carica sfondano i muri deboli (spento di base).

## Equipaggiamento

| Oggetto | Effetto | Ricetta |
|---|---|---|
| **Upgraded Saddle** | apre gli spazi, mostra le statistiche | 5 diamanti, sella, 3 rame |
| **Ferro di cavallo** | meno danni da caduta, cammina sulla neve polverosa | 7 rame, 1 cuoio |
| **Medkit** | cura il cavallo sotto metà vita | 3 lana · carota d'oro / pozione di rigenerazione / carota d'oro · 3 mele d'oro |
| **Imbracatura Glidewing** | rallenta le grandi cadute | 6 rame, 2 bombole, 1 cuoio |
| **Carro** | porta passeggeri, cassa o aratro | 2 lastre, 3 assi, 2 ruote |

## Altro

- **Allevamento**: servono una femmina e un maschio; i puledri ereditano razza e statistiche.
- **Cavallo morto**: resta nell'elenco e si richiama spendendo livelli di esperienza.
- **Foglie**: cavallo e cavaliere ci passano attraverso.
- **In due**: un secondo giocatore può salire dietro.

Tutto si può spegnere o regolare con Mod Menu oppure in `config/icys-better-horses.json`.

## Aggiunte di questo porting

- **`icy_swimming`**: con l'opzione accesa, nel test lo stesso cavallo ha percorso in acqua 16,8 blocchi in 5 secondi
  contro 9,1.
- **PowerKeys**: la Sella universale funziona con tutte le razze, comprese andature, impennata e carica.

## Cosa è stato provato

Test automatici superati in sviluppo e in una copia del modpack (263 mod): 15 razze, ricette, conversione dei cavalli,
guida, calcio, acqua. **Non** coperti: carri, interfacce, passaggio tra le foglie, impennata con HorseBuff.

## Limiti da conoscere

- L'integrazione con Touhou Little Maid è spenta: quella mod non esiste per 1.21.4.
- I cavalli vanilla convertiti in razze **non tornano indietro**: fai un backup del mondo prima di installare la mod.
