package dev.astolfo.astoterm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import dev.astolfo.astoterm.profile.AstoProfile;
import dev.astolfo.astoterm.profile.AstoProfileRepository;
import dev.astolfo.astoterm.theme.AstoTheme;
import dev.astolfo.astoterm.theme.AstoThemeRepository;
import dev.astolfo.astoterm.ui.ProfileEditActivity;
import dev.astolfo.astoterm.ui.ProfilesActivity;
import dev.astolfo.astoterm.ui.ThemesActivity;

/** Smoke tests that inflate and start the AstoTerm management screens on the JVM. */
@RunWith(RobolectricTestRunner.class)
public class AstoTermActivitiesTest {

    @Test
    public void testBuiltInThemesAreLoaded() {
        Context context = RuntimeEnvironment.getApplication();
        AstoThemeRepository repository = AstoThemeRepository.get(context);
        assertTrue("Expected the 7 built-in themes", repository.getThemes().size() >= 7);
        assertNotNull(repository.findTheme("catppuccin-mocha"));
        assertNotNull(repository.findTheme("dracula"));
        assertNotNull(repository.findTheme("nord"));
        assertNotNull(repository.findTheme("tokyo-night"));
        assertNotNull(repository.findTheme("gruvbox-dark"));
        assertNotNull(repository.findTheme("one-dark"));
        assertEquals(AstoTheme.DEFAULT_THEME_ID, repository.getTheme("does-not-exist").id);
    }

    @Test
    public void testProfileRepositoryPersistsProfiles() {
        Context context = RuntimeEnvironment.getApplication();
        AstoProfileRepository repository = AstoProfileRepository.get(context);
        int initial = repository.getProfiles().size();
        AstoProfile profile = AstoProfile.createDefault("Robolectric", "dracula");
        repository.saveProfile(profile);
        assertEquals(initial + 1, repository.getProfiles().size());
        assertNotNull(repository.findProfile(profile.id));
    }

    @Test
    public void testTerminalLayoutsInflate() {
        Context context = new android.view.ContextThemeWrapper(RuntimeEnvironment.getApplication(),
            com.termux.R.style.Theme_TermuxActivity_DayNight_NoActionBar);
        assertNotNull(android.view.LayoutInflater.from(context).inflate(com.termux.R.layout.activity_termux, null));
        assertNotNull(android.view.LayoutInflater.from(context).inflate(com.termux.R.layout.item_astoterm_tab, null));
        assertNotNull(android.view.LayoutInflater.from(context).inflate(com.termux.R.layout.item_astoterm_theme, null));
        assertNotNull(android.view.LayoutInflater.from(context).inflate(com.termux.R.layout.item_astoterm_profile, null));
    }

    @Test
    public void testThemesActivityStarts() {
        assertNotNull(Robolectric.buildActivity(ThemesActivity.class).setup().get());
    }

    @Test
    public void testProfilesActivityStarts() {
        assertNotNull(Robolectric.buildActivity(ProfilesActivity.class).setup().get());
    }

    @Test
    public void testProfileEditActivityStarts() {
        assertNotNull(Robolectric.buildActivity(ProfileEditActivity.class).setup().get());
    }
}
