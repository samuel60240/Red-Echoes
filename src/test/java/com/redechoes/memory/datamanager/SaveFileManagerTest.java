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