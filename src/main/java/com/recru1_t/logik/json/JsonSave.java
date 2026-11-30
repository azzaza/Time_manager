
package com.recru1_t.logik.json;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.DateFormat;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.recru1_t.logik.WorkMonth;

public class JsonSave {
    ObjectMapper mapper = new ObjectMapper();
    String filePath = "files/%s/%s.json";
    DateFormat df = DateFormat.getDateInstance();

    public JsonSave() {
        SimpleModule  monthModule = new SimpleModule();
        monthModule.addDeserializer(WorkMonth.class, new MonthDeserializer());
        mapper.registerModule(new JavaTimeModule());
        SimpleModule  dayModule = new SimpleModule();
        dayModule.addDeserializer(com.recru1_t.logik.WorkDay.class, new DayDeserializer());
        mapper.registerModule(dayModule);
        mapper.registerModule(monthModule);
    }


    public void saveWorkMonth(WorkMonth workMonth) {
        Path temporaryFile = null;
        try {
            Path directory = Path.of("files", Integer.toString(workMonth.getYear()));
            Files.createDirectories(directory);
            Path destination = directory.resolve(workMonth.getMonth() + ".json");
            temporaryFile = Files.createTempFile(directory, ".work-month-", ".tmp");
            mapper.writerWithDefaultPrettyPrinter().writeValue(temporaryFile.toFile(), workMonth);
            Files.move(temporaryFile, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            throw new IllegalStateException("Could not save work month", e);
        } finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (java.io.IOException ignored) {
                    // A leftover temporary file must not mask the original save error.
                }
            }
        }
    }
    

    public WorkMonth loadWorkMonth(int month, int year) {
        try {
            String fullPath = filePath.formatted(year, month);
            File file = new File(fullPath);
            if (file.exists()) {
                WorkMonth result = mapper.readValue(file, new TypeReference<WorkMonth>() {
                });
                if (result.getMonth() != month || result.getYear() != year) {
                    throw new IllegalStateException("Work month does not match its file name");
                }
                return result;
            }
        } catch (Exception e) {
            throw new IllegalStateException("Could not load work month", e);
        }
        return null;
    }


}
