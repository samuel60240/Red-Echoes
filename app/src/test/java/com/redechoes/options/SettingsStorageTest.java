package com.redechoes.options;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class SettingsStorageTest {
    static Setting<Integer> aIntegerSetting = new Setting<Integer>("aIntegerSetting", 50, v -> v >= 0 && v <= 100 );
    static Setting<Boolean> aBooleanSetting = new Setting<Boolean>("aBooleanSetting", true, v -> ! (v==null));
    static Setting<String> aStringSetting = new Setting<String>("aStringSetting", "default", v -> v.length() < 10);
    static SettingsRegistry registry;
    static Path path = Path.of("test/options/settings.json");
    static SettingsStorage storage;
    @TempDir Path dir;

    @BeforeEach
    void setUp() {
        registry = new SettingsRegistry(List.of(aIntegerSetting, aBooleanSetting, aStringSetting));
        storage = new SettingsStorage(path);
    }

    private void writeFile(String content) throws IOException {
        Files.writeString(path, content);
    }

    @Test
    void saveTest(){
        storage.save(registry);
        assertTrue(Files.exists(path));
    }

    @Test
    void save_writesCurrentValuesAsKeyValueEntries() throws IOException {
        aIntegerSetting.set(80);

        storage.save(registry);

        assertEquals(JsonParser.parseString("""
                [ {"key": "aIntegerSetting", "value": 80},
                  {"key": "aBooleanSetting", "value": true},
                  {"key": "aStringSetting",  "value": "default"} ]"""),
                JsonParser.parseString(Files.readString(path)));
    }

    @Test
    void save_returnsFalse_whenFileCannotBeWritten() {
        SettingsStorage broken = new SettingsStorage(dir);

        assertFalse(broken.save(registry));
    }

    @Test
    void load_readsValuesFromFile() throws IOException {
        writeFile("[{\"key\": \"aIntegerSetting\", \"value\": 80}]");

        assertTrue(storage.load(registry));
        assertEquals(80, aIntegerSetting.getValue());
    }

    @Test
    void saveThenLoad_restoresValues() {
        aIntegerSetting.set(80);
        storage.save(registry);
        aIntegerSetting.set(10);

        storage.load(registry);

        assertEquals(80, aIntegerSetting.getValue());
    }

    @Test
    void load_missingFile_throwsNoSuchFileException_valuesUnchanged() {
        assertFalse(storage.load(registry));
        assertEquals(50, aIntegerSetting.getValue());
    }

    @Test
    void load_corruptJson_returnsFalse_valuesUnchanged() throws IOException {
        writeFile("{ not json");

        assertFalse(storage.load(registry));
        assertEquals(50, aIntegerSetting.getValue());
    }

    @Test
    void load_unknownKey_isIgnored() throws IOException {
        writeFile("[{\"key\": \"ghost\", \"value\": 1}, {\"key\": \"aIntegerSetting\", \"value\": 80}]");

        assertTrue(storage.load(registry));
        assertEquals(80, aIntegerSetting.getValue());
    }

    @Test
    void load_wrongValueType_keepsDefault_loadsOthers() throws IOException {
        writeFile("[{\"key\": \"aIntegerSetting\", \"value\": \"abc\"}, {\"key\": \"aBooleanSetting\", \"value\": false}]");

        storage.load(registry);

        assertEquals(50, aIntegerSetting.getValue());
        assertEquals(false, aBooleanSetting.getValue());
    }

    @Test
    void load_valueRejectedByPredicate_keepsDefault() throws IOException {
        writeFile("[{\"key\": \"aIntegerSetting\", \"value\": 999}]");

        storage.load(registry);

        assertEquals(50, aIntegerSetting.getValue());
    }

    @AfterEach
    void reset() throws IOException {
        Files.deleteIfExists(path);
        Files.deleteIfExists(dir.resolve("settings.json.tmp"));
        registry.resetToDefaults();
    }
}
