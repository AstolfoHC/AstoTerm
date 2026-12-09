package dev.astolfo.astoterm;

import org.robolectric.RobolectricTestRunner;

import org.junit.Test;
import org.junit.runner.RunWith;

import dev.astolfo.astoterm.theme.AstoTheme;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class AstoThemeTest {

    private static final String JSON = "{\"schema\":1,\"id\":\"test-theme\",\"name\":\"Test Theme\",\"dark\":true," +
        "\"foreground\":\"#E8E8EA\",\"background\":\"#0B0B0D\",\"cursor\":\"#E5484D\",\"selection\":\"#2A1215\"," +
        "\"ansi\":[\"#000000\",\"#800000\",\"#008000\",\"#808000\",\"#000080\",\"#800080\",\"#008080\",\"#c0c0c0\"," +
        "\"#808080\",\"#ff0000\",\"#00ff00\",\"#ffff00\",\"#0000ff\",\"#ff00ff\",\"#00ffff\",\"#ffffff\"]," +
        "\"extended\":{\"16\":\"#123456\"}}";

    @Test
    public void testJsonRoundTrip() throws Exception {
        AstoTheme theme = AstoTheme.fromJson(JSON);
        assertEquals("test-theme", theme.id);
        assertEquals("Test Theme", theme.name);
        assertEquals(0xFFE8E8EA, theme.foreground);
        assertEquals(0xFF0B0B0D, theme.background);
        assertEquals(0xFFE5484D, theme.cursor);
        assertEquals(16, theme.ansi.length);
        assertEquals(0xFF123456, (int) theme.extended.get(16));

        AstoTheme reparsed = AstoTheme.fromJson(theme.toJsonString());
        assertEquals(theme.id, reparsed.id);
        assertEquals(theme.foreground, reparsed.foreground);
        assertEquals(theme.background, reparsed.background);
        assertEquals(theme.ansi[9], reparsed.ansi[9]);
    }

    @Test
    public void testToPropertiesIsTermuxCompatible() throws Exception {
        AstoTheme theme = AstoTheme.fromJson(JSON);
        assertEquals("#E8E8EA", theme.toProperties().getProperty("foreground"));
        assertEquals("#0B0B0D", theme.toProperties().getProperty("background"));
        assertEquals("#000000", theme.toProperties().getProperty("color0"));
        assertEquals("#FFFFFF", theme.toProperties().getProperty("color15"));
        assertEquals("#123456", theme.toProperties().getProperty("color16"));
    }

    @Test
    public void testColorSchemeMatchesTheme() throws Exception {
        AstoTheme theme = AstoTheme.fromJson(JSON);
        assertEquals(0xFFE8E8EA, theme.toColorScheme().mDefaultColors[256]);
        assertEquals(0xFF0B0B0D, theme.toColorScheme().mDefaultColors[257]);
        assertEquals(0xFFE5484D, theme.toColorScheme().mDefaultColors[258]);
        assertEquals(0xFF123456, theme.toColorScheme().mDefaultColors[16]);
        assertTrue(theme.dark);
    }
}
