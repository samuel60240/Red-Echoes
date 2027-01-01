# Red Echoes: mappa

Mappa del gioco in formato glTF binario (`.glb`): forme e colori sono dentro i file, non servono texture.

| File | Contenuto |
|---|---|
| `red_echoes_terreno.glb` | terreno, montagne, sentieri, lago, cascata |
| `red_echoes_elementi.glb` | base scientifica, navicelle, alberi, rocce, piante, staccionate, oggetti della spedizione |
| `red_echoes_prato.glb` | erba e fiori (versione leggera, facoltativa) |
| `red_echoes_cielo.glb` | sole rosso, luna, nuvole |

I quattro file hanno la stessa origine: caricati insieme nel punto (0, 0, 0) si incastrano da soli.
Unità: 1 = 1 metro. Asse verticale: Y.

## Oggetti utili per le interazioni

`base_scientifica`, `base_dettagli`, `base_cupola`, `base_corridoio`, `navicella`, `navicella_spedizione`,
`arco_di_pietra`, `cassa_spedizione_001` e seguenti (il coperchio è un oggetto figlio, con il perno sulla cerniera).

## Uso in jMonkeyEngine

`MappaRedEchoes.java` carica i quattro pezzi, li unisce in un solo nodo e aggiunge luci e colore del cielo.

1. Copiare la classe nel codice del gioco e aggiungere la riga `package` giusta.
2. Dipendenza: `jme3-plugins` (legge i `.glb`).
3. Quando parte la partita:

```java
stateManager.attach(new MappaRedEchoes("percorso/della/cartella/"));
```

Il percorso è relativo agli asset che il gioco carica davvero, quindi i `.glb` devono arrivare anche lì da `assets-src/models/map`.

Provato con jMonkeyEngine 3.7.0: i file si caricano, tutti i modelli hanno il loro colore e gli oggetti si trovano per nome. La resa a schermo e la fluidità sono ancora da provare.

- `EnvironmentProbeControl` esiste in jMonkeyEngine 3.7. Se la vostra versione non ce l'ha, usare una `LightProbe`.
- Le onde dell'acqua vanno fatte nel motore.
- La mappa ha circa 3.400 geometrie e 1,6 milioni di triangoli. Se rallenta: togliere `"prato"` da `PEZZI`, poi unire gli oggetti decorativi con `GeometryBatchFactory` (non quelli interattivi).
