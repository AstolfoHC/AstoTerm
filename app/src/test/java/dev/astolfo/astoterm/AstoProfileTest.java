package dev.astolfo.astoterm;

import org.robolectric.RobolectricTestRunner;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.LinkedHashMap;
import java.util.Map;

import dev.astolfo.astoterm.profile.AstoProfile;
import dev.astolfo.astoterm.theme.AstoTheme;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class AstoProfileTest {

    @Test
    public void testJsonRoundTrip() throws Exception {
        Map<String, String> env = new LinkedHashMap<>();
        env.put("EDITOR", "nvim");
        env.put("MOJEKY", "valeur avec espaces");
        AstoProfile profile = new AstoProfile("id-1", "Dev", "$PREFIX/bin/zsh", "~/src",
            "catppuccin-mocha", "~/fonts/mono.ttf", 14, 0xFFE5484D, 0xFF0B0B0D, env,
            "tmux new -A -s main", 3000);

        AstoProfile reparsed = AstoProfile.fromJson(profile.toJson());
        assertEquals(profile.id, reparsed.id);
        assertEquals(profile.name, reparsed.name);
        assertEquals(profile.shell, reparsed.shell);
        assertEquals(profile.workingDirectory, reparsed.workingDirectory);
        assertEquals(profile.themeId, reparsed.themeId);
        assertEquals(profile.fontPath, reparsed.fontPath);
        assertEquals(profile.fontSize, reparsed.fontSize);
        assertEquals(profile.cursorColor, reparsed.cursorColor);
        assertEquals(profile.backgroundColor, reparsed.backgroundColor);
        assertEquals(profile.environment, reparsed.environment);
        assertEquals(profile.startupCommand, reparsed.startupCommand);
        assertEquals(profile.transcriptRows, reparsed.transcriptRows);
    }

    @Test
    public void testExpandPath() {
        assertEquals("", AstoProfile.expandPath(""));
        assertEquals("/data/data/com.termux/files/home", AstoProfile.expandPath("~"));
        assertEquals("/data/data/com.termux/files/home/src", AstoProfile.expandPath("~/src"));
        assertEquals("/data/data/com.termux/files/usr/bin/bash", AstoProfile.expandPath("$PREFIX/bin/bash"));
        assertEquals("/absolute/path", AstoProfile.expandPath("/absolute/path"));
    }

    @Test
    public void testDefaultProfileUsesTheme() {
        AstoProfile profile = AstoProfile.createDefault("Default", AstoTheme.DEFAULT_THEME_ID);
        assertEquals("Default", profile.name);
        assertEquals(AstoTheme.DEFAULT_THEME_ID, profile.themeId);
        assertTrue(profile.environment.isEmpty());
    }
}
