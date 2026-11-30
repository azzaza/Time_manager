package com.recru1_t.logik;

import static org.junit.Assert.*;
import java.nio.file.*;
import java.time.LocalDate;
import org.junit.Test;
import com.recru1_t.logik.json.JsonSave;

public class DataSaverTest {
    @Test public void failedSerializationPreservesExistingMonthFile() throws Exception {
        int year = 9835;
        Path directory = Paths.get("files", Integer.toString(year));
        Path file = directory.resolve("10.json");
        assertFalse("Test directory must not already exist", Files.exists(directory));
        try {
            JsonSave storage = new JsonSave();
            new DataSaver().addWorkDay(new WorkDay(9, 0, 17, 0, LocalDate.of(year, 10, 1)));
            byte[] original = Files.readAllBytes(file);
            WorkMonth broken = new WorkMonth(10, year, new java.util.ArrayList<>()) {
                @Override public java.util.List<WorkDay> getWorkDays() {
                    throw new IllegalStateException("Simulated serialization failure");
                }
            };
            try {
                storage.saveWorkMonth(broken);
                fail("Expected a serialization failure");
            } catch (IllegalStateException expected) {
                assertArrayEquals(original, Files.readAllBytes(file));
                assertEquals(1, storage.loadWorkMonth(10, year).getWorkDays().size());
            }
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }
    @Test public void retryAfterWriteFailureDoesNotDuplicateDay() throws Exception {
        int year = 9834;
        Path directory = Paths.get("files", Integer.toString(year));
        Path file = directory.resolve("10.json");
        assertFalse("Test directory must not already exist", Files.exists(directory));
        try {
            DataSaver saver = new DataSaver();
            saver.addWorkDay(new WorkDay(9, 0, 17, 0, LocalDate.of(year, 10, 1)));
            Files.delete(file);
            Files.createDirectory(file);
            WorkDay entry = new WorkDay(9, 0, 16, 0, LocalDate.of(year, 10, 2));
            try {
                saver.addWorkDay(entry);
                fail("Expected a write failure");
            } catch (IllegalStateException expected) {
                assertEquals(1, saver.getWorkMonth(10, year).getWorkDays().size());
            }
            Files.delete(file);
            saver.addWorkDay(entry);
            assertEquals(2, new JsonSave().loadWorkMonth(10, year).getWorkDays().size());
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }
    @Test public void addingAfterRestartPreservesExistingDays() throws Exception {
        int year = 9831;
        Path directory = Paths.get("files", Integer.toString(year));
        assertFalse("Test directory must not already exist", Files.exists(directory));
        try {
            new DataSaver().addWorkDay(new WorkDay(9, 0, 17, 0, LocalDate.of(year, 10, 1)));
            new DataSaver().addWorkDay(new WorkDay(9, 0, 16, 0, LocalDate.of(year, 10, 2)));
            WorkMonth saved = new JsonSave().loadWorkMonth(10, year);
            assertNotNull(saved);
            assertEquals(2, saved.getWorkDays().size());
            assertEquals(15, saved.getTotalWorkHours());
        } finally {
            Files.deleteIfExists(directory.resolve("10.json"));
            Files.deleteIfExists(directory);
        }
    }

    @Test public void unreadableMonthIsNotOverwritten() throws Exception {
        int year = 9832;
        Path directory = Paths.get("files", Integer.toString(year));
        assertFalse("Test directory must not already exist", Files.exists(directory));
        Path file = directory.resolve("10.json");
        try {
            Files.createDirectories(directory);
            Files.writeString(file, "invalid json");
            try {
                new DataSaver().addWorkDay(new WorkDay(9, 0, 17, 0, LocalDate.of(year, 10, 1)));
                fail("Expected a load failure");
            } catch (IllegalStateException expected) {
                assertEquals("invalid json", Files.readString(file));
            }
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }

    @Test public void malformedMonthStructureIsNotOverwritten() throws Exception {
        int year = 9833;
        Path directory = Paths.get("files", Integer.toString(year));
        assertFalse("Test directory must not already exist", Files.exists(directory));
        Path file = directory.resolve("10.json");
        String original = "{\"year\":9833,\"month\":10,\"workDays\":{}}";
        try {
            Files.createDirectories(directory);
            Files.writeString(file, original);
            try {
                new DataSaver().addWorkDay(new WorkDay(9, 0, 17, 0, LocalDate.of(year, 10, 1)));
                fail("Expected a load failure");
            } catch (IllegalStateException expected) {
                assertEquals(original, Files.readString(file));
            }
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }
}
