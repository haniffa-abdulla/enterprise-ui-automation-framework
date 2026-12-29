package com.automation.core.utils;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class DataGeneratorUtilsTest {

    @Test
    public void generatesUniqueUsernamesWithSanitizedPrefix() {
        String u1 = DataGeneratorUtils.uniqueUsername("QA User!");
        String u2 = DataGeneratorUtils.uniqueUsername("QA User!");
        assertTrue(u1.startsWith("qa_user_"));
        assertNotEquals(u1, u2);
    }

    @Test
    public void generatesEightDigitEmployeeIds() {
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < 20; i++) {
            String id = DataGeneratorUtils.uniqueEmployeeId();
            assertTrue("Expected 8 numeric digits, got: " + id, id.matches("\\d{8}"));
            ids.add(id);
        }
        assertTrue("Expected unique employee IDs", ids.size() > 15);
    }

    @Test
    public void generatesSafeSyntheticEmails() {
        String defaultEmail = DataGeneratorUtils.uniqueEmail("Candidate");
        assertTrue(defaultEmail.startsWith("candidate."));
        assertTrue(defaultEmail.endsWith("@example.com"));

        String customEmail = DataGeneratorUtils.uniqueEmail("emp", "test.example.org");
        assertTrue(customEmail.endsWith("@test.example.org"));
    }

    @Test
    public void generatesUniqueTimestampAndIds() {
        String ts = DataGeneratorUtils.uniqueTimestamp();
        assertEquals(17, ts.length());

        String id1 = DataGeneratorUtils.uniqueId("rec");
        String id2 = DataGeneratorUtils.uniqueId("rec");
        assertTrue(id1.startsWith("rec_"));
        assertNotEquals(id1, id2);
    }
}
