package com.redechoes.options;

import com.google.gson.*;
import com.redechoes.memory.datamanager.SaveFileManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SettingsStorage {
    private static final System.Logger LOG = System.getLogger(SettingsStorage.class.getName());

    private record Entry(String key, Object value) {}
    private Gson gson = new GsonBuilder().setPrettyPrinting().create();;
    private Path saveFile;

    public SettingsStorage(Path saveFile) {
        this.saveFile = saveFile;
    }

    boolean save(SettingsRegistry registry){
        List<Entry> entries = new ArrayList<>();
        for (Setting<?> setting : registry.all()) {
            entries.add(new Entry(setting.getKey(), setting.getValue()));
        }
        String json = gson.toJson(entries);
        return new SaveFileManager(saveFile).write(json);
    }


    public boolean load(SettingsRegistry registry) {
        if (!Files.exists(saveFile)) return false;
        String json = new SaveFileManager(saveFile).read();
        if (json == null || json.isBlank()) {
            return false;
        }

        JsonArray array;
        try {
            array = JsonParser.parseString(json).getAsJsonArray();
        } catch (JsonParseException | IllegalStateException e) {
            LOG.log(System.Logger.Level.WARNING, "Settings file is not valid JSON, using current values", e);
            return false;
        }

        for (JsonElement element : array) {
            try {
                JsonObject object = element.getAsJsonObject();
                String key = object.get("key").getAsString();
                if (key == null) {
                    continue;
                }
                if (registry.getSetting(key) == null) {
                    LOG.log(System.Logger.Level.WARNING, "Saved value rejected for setting: " + key);
                } else {
                    Object value = gson.fromJson(object.get("value"), registry.getSetting(key).getValueType());
                    registry.getSetting(key).set(value);
                }
            } catch (RuntimeException e) {
                LOG.log(System.Logger.Level.WARNING, "Skipping invalid settings entry: " + element, e);
            }
        }
        return true;
    }
}
