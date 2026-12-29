package com.automation.core.utils;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Path;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class ScreenshotUtilsTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Test
    public void generatesSanitizedUniquePngFileNames() {
        String name1 = ScreenshotUtils.generateUniqueFileName("Login: Invalid / User?");
        String name2 = ScreenshotUtils.generateUniqueFileName("Login: Invalid / User?");

        assertTrue(name1.startsWith("Login_Invalid_User_"));
        assertTrue(name1.endsWith(".png"));
        assertNotEquals(name1, name2);
    }

    @Test
    public void handlesNullDriverSafely() {
        byte[] bytes = ScreenshotUtils.captureAsBytes(null);
        assertEquals(0, bytes.length);

        Optional<Path> saved = ScreenshotUtils.saveScreenshot(null, tempFolder.getRoot().toPath(), "null_test");
        assertFalse(saved.isPresent());
    }
}
