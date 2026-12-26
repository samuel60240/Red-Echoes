# Test di Nuova partita

## 1. Introduzione

Questi test verificano la creazione di una nuova partita, dal click su "New Game" fino al file `save_<id>.json` scritto su disco.

Si è lavorato in TDD (Red, Green, Refactor) con JUnit 5: prima il test che fallisce, poi il codice che lo fa passare, infine il riordino (per esempio lo spostamento delle classi nel package `com.redechoes.game`). Fanno eccezione i test TC23–TC27 di `DataManager`, aggiunti quando `createSave(data)` era già scritto.

I test di `DataManager` e `GameFacade` usano `@TempDir`: ogni test ha una cartella temporanea propria e non tocca quella vera dei salvataggi.

## 2. Strategia

- **Valori di default**: una partita creata senza parametri ha i valori di una partita nuova.
- **Valori limite**: `capitolo` viene provato con 0, -1 e 1.
- **Input non validi**: i valori `null` vengono rifiutati.
- **Copia difensiva**: modificare gli oggetti passati o restituiti non cambia lo stato né il salvataggio.
- **Andata e ritorno con il JSON**: un `GameState` convertito in JSON e riletto ha gli stessi valori.
- **Riavvio simulato**: `DataManager.reset()` azzera l'istanza, che poi rilegge i file dalla cartella.
- **Finti collaboratori**: `FakeWorldInitializer` e `FakeGameFacade` sostituiscono il mondo vero e la Facade vera.

## 3. Casi di test

### GameStateTest

File: `app/src/test/java/com/redechoes/game/GameStateTest.java`

| ID | Metodo | Cosa verifica | Dati di input | Risultato atteso |
|---|---|---|---|---|
| TC01 | `tc01_build_withoutSettings_returnsDefaultValues` | build() without settings returns the values of a new game | Nessuno | Posizione (0,0,0), inventario vuoto, capitolo 1, indizi vuoti |
| TC02 | `tc02_build_withOneField_keepsOtherDefaults` | setting one field leaves the others at their default values | `capitolo(3)` | Capitolo 3, gli altri campi ai valori di default |
| TC03 | `tc03_build_withAllFields_setsEveryField` | all fields set by chaining end up in the GameState | Posizione (1,2,3), inventario `["torcia","chiave"]`, capitolo 2, indizi `["diario"]` | Ogni getter restituisce il valore impostato |
| TC04 | `tc04_build_changingInputListsAfterBuild_doesNotChangeState` | changing the lists passed to the Builder after build() does not change the GameState | Dopo `build()`: `add("chiave")` su `["torcia"]` e `clear()` su `["diario"]` | Inventario `["torcia"]`, indizi `["diario"]` |
| TC05 | `tc05_getters_returnUnmodifiableLists` | the lists returned by the getters cannot be modified | `add(...)` su `getInventario()` e `getIndizi()` | `UnsupportedOperationException` |
| TC06 | `tc06_posizione_isCopied` | changing the position passed in or returned does not change the GameState | Posizione (1,2,3); poi `set(9,9,9)` sul vettore passato e `set(7,7,7)` su quello restituito | La posizione resta (1,2,3) |
| TC07 | `tc07_capitolo_belowOne_isRejected` | chapter below 1 is rejected, chapter 1 is accepted (boundary value) | `capitolo` 0, -1 e 1 | `IllegalArgumentException` per 0 e -1, nessuna eccezione per 1 |
| TC08 | `tc08_nullValues_areRejected` | null values are rejected | `posizione(null)`, `inventario(null)`, `indizi(null)` | `IllegalArgumentException` |
| TC09 | `tc09_toJson_hasExpectedShape` | the JSON has the fields posizione, inventario, capitolo, indizi | `GameState` di default | `posizione` con x, y, z a 0; `inventario` e `indizi` array vuoti; `capitolo` 1 |
| TC10 | `tc10_jsonRoundTrip_returnsSameValues` | GameState converted to JSON and back is unchanged | Posizione (1.5,0,-2), inventario `["torcia"]`, capitolo 4, indizi `["diario","foto"]` | La copia ha gli stessi valori dell'originale |

### GameFacadeTest

File: `app/src/test/java/com/redechoes/game/GameFacadeTest.java`

| ID | Metodo | Cosa verifica | Dati di input | Risultato atteso |
|---|---|---|---|---|
| TC01 | `tc01_newGame_returnsTrueAndCreatesOneSave` | newGame() returns true and creates one new save | Cartella vuota | `true`, `getSaveCount()` uguale a 1 |
| TC02 | `tc02_newGame_newSaveIsCurrent` | the new save becomes the current save | Cartella vuota | `getCurrentSave()` diverso da -1 ed esistente |
| TC03 | `tc03_newGame_fileHasDefaultValues` | the save file contains the default values of a new game | Cartella vuota | Nel file: posizione (0,0,0), inventario vuoto, capitolo 1, indizi vuoti |
| TC04 | `tc04_newGame_startsWorldOnceWithDefaultState` | the world is started once, with the default GameState | `FakeWorldInitializer` | Una sola chiamata a `init`, con posizione (0,0,0) e capitolo 1 |
| TC05 | `tc05_newGame_isPickedByLoadLastSave` | after newGame(), Continue picks the new game | Un salvataggio già esistente, poi `newGame()` | `loadLastSave()` seleziona la nuova partita, con id diverso dal vecchio |
| TC06 | `tc06_twoNewGames_createTwoSaves` | two new games create two different saves | Due `newGame()` di fila | Id diversi, `getSaveCount()` uguale a 2, entrambi i file esistono |
| TC07 | `tc07_saveFails_returnsFalseAndWorldNotStarted` | if the save fails, newGame() returns false and the world is not started | Un file normale al posto della cartella | `false` senza eccezioni, mondo non avviato, nessun salvataggio |
| TC08 | `tc08_saveDirectoryNotSet_returnsFalseAndWorldNotStarted` | if the save directory is not set, newGame() returns false and the world is not started | `setSaveDirectory(null)` | `false` senza eccezioni, mondo non avviato, nessun salvataggio |

### DataManagerTest (solo salvataggio con i dati della partita)

File: `app/src/test/java/com/redechoes/memory/datamanager/DataManagerTest.java`

I "dati di esempio" sono posizione (0,0,0), inventario vuoto, capitolo 1 e indizi vuoti.

| ID | Metodo | Cosa verifica | Dati di input | Risultato atteso |
|---|---|---|---|---|
| TC23 | `tc23_createSaveWithData_writesGameDataToFile` | createSave(data) writes the game data to the file | Dati di esempio | Il file contiene `id`, `lastUsed` e i dati della partita |
| TC24 | `tc24_selectSave_afterRestartKeepsGameData` | selectSave after a restart keeps the game data | Dati di esempio, riavvio simulato, `selectSave(id)` | Il file ha ancora `capitolo` 1, `posizione`, `inventario` e `indizi` |
| TC25 | `tc25_createSaveWithNull_isRejected` | createSave(null) is rejected and creates no save | `null` | `IllegalArgumentException`, `getSaveCount()` uguale a 0 |
| TC26 | `tc26_createSaveWithData_copiesTheData` | changing the data after createSave does not change the save | Dopo `createSave`: `capitolo` a 99 nei dati, poi `selectSave(id)` | Nel file `capitolo` resta 1 |
| TC27 | `tc27_createSaveWithData_assignsIdAndLastUsed` | id and lastUsed in the data are replaced by the DataManager | Dati di esempio con `id` 42 e `lastUsed` 1000 | `createSave` restituisce 0; nel file `id` 0 e `lastUsed` 0 |

### MenuTest (solo New Game)

File: `app/src/test/java/com/redechoes/menu/view/MenuTest.java`

Questi test non hanno un numero né una `@DisplayName`: gli ID MN1–MN3 valgono solo in questo documento.

| ID | Metodo | Cosa verifica | Dati di input | Risultato atteso |
|---|---|---|---|---|
| MN1 | `testNewGameWithoutGameFacadeShowsWorkInProgress` | Senza `GameFacade` resta il comportamento di prima | Nessun `setGameFacade` | Nessuna eccezione, `getLastWorkInProgressFeature()` uguale a `"New Game"` |
| MN2 | `testNewGameCallsGameFacadeOnce` | Il menu chiama la Facade e mostra la conferma | `FakeGameFacade` che restituisce `true` | Una sola chiamata a `newGame()`, messaggio `"Nuova partita creata"` |
| MN3 | `testNewGameShowsErrorWhenSaveFails` | Il menu mostra l'errore se il salvataggio fallisce | `FakeGameFacade` che restituisce `false` | Messaggio `"Impossibile creare il salvataggio"` |

## 4. Scelte di progetto verificate dai test

- **`IllegalArgumentException` per i valori non validi**: `GameStateTest` TC07 e TC08, `DataManagerTest` TC25.
- **Liste in sola lettura**: `GameStateTest` TC05.
- **`newGame()` restituisce `false` e non lancia eccezioni se il salvataggio fallisce**: `GameFacadeTest` TC07 e TC08.
- **Il menu resta visibile dopo la creazione della partita**: `onNewGame()` non chiude il menu, finché `WorldInitializer` non avvia il mondo. Questa scelta non ha ancora un test automatico.

## 5. Risultati

Esecuzione di `gradle test` del 23 dicembre 2026:

| Classe di test | Test passati |
|---|---|
| `GameStateTest` | 10 su 10 |
| `GameFacadeTest` | 8 su 8 |
| `DataManagerTest` | 27 su 27 (di cui 5 di Nuova partita: TC23–TC27) |
| `MenuTest` | 7 su 7 (di cui 3 di Nuova partita) |

Fuori da Nuova partita, fallisce `ContinueGameManagerTest.testLoadMostRecentSave` ("expected 2 but was 0"): si aspetta la regola vecchia di `selectSave` e verrà aggiornato dal collega che se ne occupa.
