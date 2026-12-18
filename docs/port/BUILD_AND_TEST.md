# Icy's Better Horses Unofficial 1.21.4: build e test

JDK: `export JAVA_HOME="%USERPROFILE%/Android/jdk-21"`. Cartella del progetto: `port/` (repo git, base e751687).

```bash
cd port
./gradlew.bat build remapGametestJar -x test --console=plain     # jar mod + jar dei test (TEST-ONLY)
T="../../mc-porting-toolkit/testkit"
python $T/mixincheck.py src/main/java src/main/resources/icys-better-horses.mixins.json --mc 1.21.4
python $T/check_shadows.py src/main/java --mc 1.21.4; python $T/check_locals.py src/main/java --mc 1.21.4
./gradlew.bat runClientGameTest                                   # test in sviluppo
# copia del modpack (Modonomicon dalla cache Gradle, non è ancora nel modpack)
M=<cache>/maven.modrinth/modonomicon/7K1Nk3ZT/.../modonomicon-7K1Nk3ZT.jar
bash $T/prepare-prod.sh -r run-prod -j build/libs/icys-better-horses-unofficial-2.1.8+unofficial.1-fab-1.21.4.jar -j $M -s full -t $T/mixin-audit/mcport-mixin-audit-TEST-ONLY.jar
JAVA_TOOL_OPTIONS="-Dmcport.audit.configs=icys-better-horses -Dmcport.audit.halt=true" ./gradlew.bat runProductionModpackClient --offline
bash $T/prepare-prod.sh ... -t build/libs/*-gametest.jar
JAVA_TOOL_OPTIONS="-Dfabric.client.gametest -Dfabric.client.gametest.disableNetworkSynchronizer=true" ./gradlew.bat runProductionModpackClient --offline
```
Nel log: `[MCPORT-AUDIT] RESULT`, `BH-TEST PASS/FAIL/SUMMARY`, `BH-TEST acqua ...`. `-Dbh.test.only=<sezione>` per una sola sezione.
Dev: le librerie annidate in Modonomicon (fiber, commonmark) vanno estratte in `port/dev-libs/` (Loom non le carica).

## Stato (17/12/2026)

| Prova | Risultato |
| --- | --- |
| Compilazione | ok |
| Mixin statici (mixincheck, shadow, local) | ok dopo 2 correzioni; restano falsi allarmi del parser |
| Audit mixin a runtime, modpack completo (263 mod + Modonomicon) | 45 classi, 0 fallite; nessun conflitto con mixin di Icy's |
| Test automatici in sviluppo | tutti superati |
| Test automatici nel modpack | tutti superati: 15 razze, ricette, conversione cavallo vanilla e speciale PowerKeys (statistiche conservate), guida, calcio con cavaliere, PowerKeys nativo |
| Acqua nel modpack (stesso cavallo, velocità 0.25) | 5 s di avanti: icy_swimming spento 9.1 blocchi (15.6 con salto), acceso 16.8 (23.6); a galla in entrambi; per scelta di Alexprox7 icy_swimming è acceso di default |
| Prova in gioco di Alexprox7 | da fare |
