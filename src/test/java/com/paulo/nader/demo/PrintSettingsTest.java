package com.paulo.nader.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests the behavior of {@link PrintSettings}.
 */
class PrintSettingsTest {

    @Test
    void constructorSetsInfillPercentage() {
        PrintSettings settings = new PrintSettings(20, true, false);

        assertEquals(20, settings.getInfillPercentage());
    }

    @Test
    void constructorSetsRaftSetting() {
        PrintSettings settings = new PrintSettings(20, true, false);

        assertTrue(settings.useRaft());
    }

    @Test
    void constructorSetsSupportsSetting() {
        PrintSettings settings = new PrintSettings(20, true, false);

        assertFalse(settings.useSupports());
    }

    @Test
    void updatesInfillPercentage() {
        PrintSettings settings = new PrintSettings(20, true, false);

        settings.setInfillPercentage(75);

        assertEquals(75, settings.getInfillPercentage());
    }

    @Test
    void updatesRaftSetting() {
        PrintSettings settings = new PrintSettings(20, true, false);

        settings.setUseRaft(false);

        assertFalse(settings.useRaft());
    }

    @Test
    void updatesSupportsSetting() {
        PrintSettings settings = new PrintSettings(20, true, false);

        settings.setUseSupports(true);

        assertTrue(settings.useSupports());
    }

    @Test
    void storesZeroAndFalseValues() {
        PrintSettings settings = new PrintSettings(0, false, false);

        assertEquals(0, settings.getInfillPercentage());
        assertFalse(settings.useRaft());
        assertFalse(settings.useSupports());
    }

    @Test
    void returnsAStringRepresentationOfAllSettings() {
        PrintSettings settings = new PrintSettings(40, true, false);

        assertEquals(
                "PrintSettings [infillPercentage=40, useRaft=true, useSupports=false]",
                settings.toString());
    }
}
