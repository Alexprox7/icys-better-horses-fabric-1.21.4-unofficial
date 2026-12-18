# Problemi noti e limiti (1.21.4 unofficial)

- Touhou Little Maid non esiste per 1.21.4: l'integrazione con le cameriere è spenta (`BhYsmMaids` restituisce false).
- Modonomicon 1.21.4 (1.116.2): il suo jar dichiara versione "unspecified", quindi la dipendenza è `*`. `theme.json` del
  manuale (formato più recente) rimosso; i margini restano in `book.json`.
- Spawn egg: senza colori di tinta (le uova hanno texture proprie), come richiede il formato oggetti 1.21.4.
- Conversione dei cavalli vanilla in razze: irreversibile senza i backup di Icy's; il cavallo speciale PowerKeys
  (`pk_special_mount`) conserva salute/velocità/salto, ma il manto viene estratto dalla razza.
- Non verificati con test automatici: attraversamento foglie (Leaf Me Alone), impennata con HorseBuff `noBuck`,
  carri, GUI (inventario, roster, manuale aperto), HUD, compat Trotting Wagons/MCA/Point Blank/StoneyCore (non nel modpack).
