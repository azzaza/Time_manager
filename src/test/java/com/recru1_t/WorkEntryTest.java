package com.recru1_t;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.util.Arrays;
import org.junit.Test;
import com.recru1_t.logik.WorkDay;
import com.recru1_t.ui.helper.WeekCalc;
public class WorkEntryTest {
    @Test(expected = IllegalArgumentException.class) public void rejectsInvalidHour() {
        new WorkDay(25, 0, 17, 0, LocalDate.of(2025, 5, 1));
    }
    @Test(expected = IllegalArgumentException.class) public void rejectsEndBeforeStartUntilOvernightIsSupported() {
        new WorkDay(22, 0, 6, 0, LocalDate.of(2025, 5, 1));
    }
    @Test public void includesWeekContainingFirstDayOfMonth() {
        assertEquals(Arrays.asList(18, 19, 20, 21, 22), new WeekCalc().getWeeksInMonth(2025, 5));
    }
    @Test public void includesWeeksAcrossNewYear() {
        assertEquals(Arrays.asList(1, 2, 3, 4, 5), new WeekCalc().getWeeksInMonth(2025, 1));
    }
}
