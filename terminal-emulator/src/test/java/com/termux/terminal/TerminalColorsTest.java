package com.termux.terminal;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

/** Verifies that color schemes are owned by each terminal instance instead of being global. */
public class TerminalColorsTest {

    @Test
    public void testSchemesAreIndependentPerInstance() {
        TerminalColorScheme first = new TerminalColorScheme();
        first.mDefaultColors[1] = 0xFFFF0000;
        TerminalColors firstColors = new TerminalColors(first);

        TerminalColorScheme second = new TerminalColorScheme();
        second.mDefaultColors[1] = 0xFF00FF00;
        TerminalColors secondColors = new TerminalColors(second);

        assertEquals(0xFFFF0000, firstColors.mCurrentColors[1]);
        assertEquals(0xFF00FF00, secondColors.mCurrentColors[1]);

        firstColors.mCurrentColors[2] = 0xFF123456;
        assertEquals(TerminalColorScheme.class, secondColors.getDefaultScheme().getClass());
        assertEquals(second.mDefaultColors[2], secondColors.mCurrentColors[2]);
    }

    @Test
    public void testResetUsesInstanceScheme() {
        TerminalColorScheme scheme = new TerminalColorScheme();
        scheme.mDefaultColors[4] = 0xFFABCDEF;
        TerminalColors colors = new TerminalColors(scheme);

        colors.mCurrentColors[4] = 0xFF000000;
        colors.reset(4);

        assertEquals(0xFFABCDEF, colors.mCurrentColors[4]);
    }

    @Test
    public void testSettingAnEquivalentSchemeKeepsDynamicOverrides() {
        TerminalColors colors = new TerminalColors(new TerminalColorScheme());
        colors.mCurrentColors[3] = 0xFF654321;

        colors.setDefaultScheme(new TerminalColorScheme());

        assertEquals(0xFF654321, colors.mCurrentColors[3]);
    }

    @Test
    public void testSettingADifferentSchemeResetsColors() {
        TerminalColors colors = new TerminalColors(new TerminalColorScheme());
        colors.mCurrentColors[3] = 0xFF654321;

        TerminalColorScheme different = new TerminalColorScheme();
        different.mDefaultColors[3] = 0xFF111111;
        colors.setDefaultScheme(different);

        assertEquals(0xFF111111, colors.mCurrentColors[3]);
        assertArrayEquals(different.mDefaultColors, colors.mCurrentColors);
    }
}
