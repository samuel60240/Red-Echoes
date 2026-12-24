package com.redechoes.memory.datamanager;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class SaveFileManagerTest {

    @TempDir
    Path dir;

    Path file;
    SaveFileManager manager;

    @BeforeEach
    void setUp() {
        file = dir.resolve("save_0.json");
        manager = new SaveFileManager(file);
    }

    // ---------- write ----------

    @Test
    @DisplayName("SF01 - write creates the file with the given content")
    void sf01_write_createsFileWithContent() throws IOException {
        // act
        boolean result = manager.write("{\"id\":0}");

        // assert
        assertTrue(result);
        assertTrue(Files.exists(file));
        assertEquals("{\"id\":0}", Files.readString(file));
    }

    @Test
    @DisplayName("SF02 - write replaces the previous content")
    void sf02_write_overwritesExistingContent() throws IOException {
        // arrange
        manager.write("old");

        // act
        manager.write("new");

        // assert
        assertEquals("new", Files.readString(file));
    }

    @Test
    @DisplayName("SF03 - write leaves no temporary file behind")
    void sf03_write_leavesNoTempFile() throws IOException {
        // act
        manager.write("{\"id\":0}");

        // assert
        try (var files = Files.list(dir)) {
            assertEquals(1, files.count());
        }
    }

    @Test
    @DisplayName("SF04 - write creates missing parent directories")
    void sf04_write_createsMissingDirectories() {
        // arrange
        Path nested = dir.resolve("saves").resolve("save_0.json");
        SaveFileManager nestedManager = new SaveFileManager(nested);

        // act
        boolean result = nestedManager.write("{}");

        // assert
        assertTrue(result);
        assertTrue(Files.exists(nested));
    }

    @Test
    @DisplayName("SF05 - write returns false when the file cannot be written")
    void sf05_write_returnsFalseOnFailure() throws IOException {
        // arrange: the target path is an existing directory, so it cannot become a file
        Files.createDirectory(file);
        Files.writeString(file.resolve("blocker.txt"), "x");

        // act
        boolean result = manager.write("{}");

        // assert
        assertFalse(result);
        assertTrue(Files.isDirectory(file));
    }

    // ---------- atomic write ----------

    @Test
    @DisplayName("SF11 - write replaces a temporary file left by a crash")
    void sf11_write_replacesLeftoverTempFile() throws IOException {
        // arrange
        Path temp = dir.resolve("save_0.json.tmp");
        Files.writeString(temp, "{\"id\":");

        // act
        boolean result = manager.write("{\"id\":0}");

        // assert
        assertTrue(result);
        assertEquals("{\"id\":0}", Files.readString(file));
        assertFalse(Files.exists(temp));
    }

    @Test
    @DisplayName("SF12 - a failed write keeps the previous content")
    void sf12_write_keepsPreviousContentOnFailure() throws IOException {
        // arrange: the temporary path is a non-empty directory, so it can be neither written nor deleted
        Files.writeString(file, "old");
        Path temp = Files.createDirectory(dir.resolve("save_0.json.tmp"));
        Files.writeString(temp.resolve("blocker.txt"), "x");

        // act
        boolean result = assertDoesNotThrow(() -> manager.write("new"));

        // assert
        assertFalse(result);
        assertEquals("old", Files.readString(file));
    }

    @Test
    @DisplayName("SF13 - a failed replacement leaves no temporary file behind")
    void sf13_write_deletesTempFileWhenReplacementFails() throws IOException {
        // arrange: the target path is a non-empty directory, so it cannot be replaced
        Files.createDirectory(file);
        Files.writeString(file.resolve("blocker.txt"), "x");

        // act
        boolean result = manager.write("{}");

        // assert
        assertFalse(result);
        assertFalse(Files.exists(dir.resolve("save_0.json.tmp")));
    }

    @Test
    @DisplayName("SF14 - write returns false when the parent path is a regular file")
    void sf14_write_returnsFalseWhenParentIsAFile() throws IOException {
        // arrange
        Path parent = dir.resolve("saves");
        Files.writeString(parent, "x");
        SaveFileManager blockedManager = new SaveFileManager(parent.resolve("save_0.json"));

        // act
        boolean result = blockedManager.write("{}");

        // assert
        assertFalse(result);
        assertEquals("x", Files.readString(parent));
    }

    // ---------- read ----------

    @Test
    @DisplayName("SF06 - read returns what write wrote")
    void sf06_read_returnsWrittenContent() {
        // arrange
        manager.write("{\"name\":\"Città\"}");

        // act
        String content = manager.read();

        // assert
        assertEquals("{\"name\":\"Città\"}", content);
    }

    @Test
    @DisplayName("SF07 - a new instance reads the content written by another one")
    void sf07_read_fromNewInstance() {
        // arrange
        manager.write("{\"id\":0}");
        SaveFileManager other = new SaveFileManager(file);

        // act
        String content = other.read();

        // assert
        assertEquals("{\"id\":0}", content);
    }

    @Test
    @DisplayName("SF08 - read on a missing file is rejected")
    void sf08_read_throwsWhenFileIsMissing() {
        // act + assert
        assertThrows(UncheckedIOException.class, manager::read);
    }

    // ---------- delete ----------

    @Test
    @DisplayName("SF09 - delete removes an existing file")
    void sf09_delete_removesExistingFile() {
        // arrange
        manager.write("{}");

        // act
        boolean result = manager.delete();

        // assert
        assertTrue(result);
        assertFalse(Files.exists(file));
    }

    @Test
    @DisplayName("SF10 - delete on a missing file returns false")
    void sf10_delete_returnsFalseWhenFileIsMissing() {
        // act
        boolean result = assertDoesNotThrow(manager::delete);

        // assert
        assertFalse(result);
    }
}