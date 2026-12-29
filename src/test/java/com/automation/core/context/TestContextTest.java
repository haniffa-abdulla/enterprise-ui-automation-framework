package com.automation.core.context;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class TestContextTest {

    @Test
    public void storesRetrievesAndClearsScenarioData() {
        TestContext context = new TestContext();
        context.set("employeeId", "12345678");
        context.set("retryCount", 3);

        assertTrue(context.contains("employeeId"));
        assertEquals("12345678", context.getString("employeeId"));
        assertEquals(Integer.valueOf(3), context.get("retryCount", Integer.class));
        assertEquals("12345678", context.getRequired("employeeId", String.class));

        context.remove("retryCount");
        assertFalse(context.contains("retryCount"));
        assertNull(context.get("retryCount", Integer.class));

        context.clear();
        assertFalse(context.contains("employeeId"));
    }

    @Test(expected = IllegalStateException.class)
    public void getRequiredThrowsWhenAbsent() {
        new TestContext().getRequired("missingKey", String.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsBlankKeys() {
        new TestContext().set("   ", "value");
    }
}
