package dev.astolfo.astoterm.theme;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.termux.shared.logger.Logger;

import org.json.JSONException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Properties;

/**
 * Loads built-in themes from {@code assets/themes} and user themes from the app's private
 * directory. Adding a new palette only requires dropping a JSON file in one of those places.
 */
public final class AstoThemeRepository {

    private static final String LOG_TAG = "AstoThemeRepository";
    private static final String THEMES_ASSET_DIR = "themes";
    private static final String USER_THEMES_DIR = "themes";

    private static AstoThemeRepository sInstance;

    private final Context mContext;
    private final LinkedHashMap<String, AstoTheme> mThemes = new LinkedHashMap<>();
    private final LinkedHashMap<String, File> mUserThemeFiles = new LinkedHashMap<>();

    private AstoThemeRepository(@NonNull Context context) {
        mContext = context.getApplicationContext();
        reload();
    }

    @NonNull
    public static synchronized AstoThemeRepository get(@NonNull Context context) {
        if (sInstance == null) sInstance = new AstoThemeRepository(context);
        return sInstance;
    }

    /** Reload built-in and user themes from disk. */
    public synchronized void reload() {
        mThemes.clear();
        mUserThemeFiles.clear();
        loadBuiltInThemes();
        loadUserThemes();
        if (!mThemes.containsKey(AstoTheme.DEFAULT_THEME_ID) && !mThemes.isEmpty()) {
            AstoTheme first = mThemes.values().iterator().next();
            mThemes.put(AstoTheme.DEFAULT_THEME_ID, new AstoTheme(AstoTheme.DEFAULT_THEME_ID,
                first.name, first.dark, first.foreground, first.background, first.cursor,
                first.selection, first.ansi, first.extended));
        }
    }

    private void loadBuiltInThemes() {
        try {
            String[] names = mContext.getAssets().list(THEMES_ASSET_DIR);
            if (names == null) return;
            for (String name : names) {
                if (!name.endsWith(".json")) continue;
                try (InputStream in = mContext.getAssets().open(THEMES_ASSET_DIR + "/" + name)) {
                    AstoTheme theme = AstoTheme.fromJson(readString(in));
                    mThemes.put(theme.id, theme);
                } catch (Exception e) {
                    Logger.logStackTraceWithMessage(LOG_TAG, "Failed to load built-in theme " + name, e);
                }
            }
        } catch (IOException e) {
            Logger.logStackTraceWithMessage(LOG_TAG, "Failed to list built-in themes", e);
        }
    }

    private void loadUserThemes() {
        File directory = getUserThemesDirectory();
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return;
        for (File file : files) {
            try (InputStream in = new FileInputStream(file)) {
                AstoTheme theme = AstoTheme.fromJson(readString(in));
                mThemes.put(theme.id, theme);
                mUserThemeFiles.put(theme.id, file);
            } catch (Exception e) {
                Logger.logStackTraceWithMessage(LOG_TAG, "Failed to load user theme " + file.getName(), e);
            }
        }
    }

    @NonNull
    public synchronized List<AstoTheme> getThemes() {
        return Collections.unmodifiableList(new ArrayList<>(mThemes.values()));
    }

    @Nullable
    public synchronized AstoTheme findTheme(@Nullable String id) {
        if (id == null) return null;
        return mThemes.get(id);
    }

    @NonNull
    public synchronized AstoTheme getTheme(@Nullable String id) {
        AstoTheme theme = findTheme(id);
        if (theme != null) return theme;
        theme = mThemes.get(AstoTheme.DEFAULT_THEME_ID);
        if (theme != null) return theme;
        if (!mThemes.isEmpty()) return mThemes.values().iterator().next();
        throw new IllegalStateException("No theme available");
    }

    public synchronized boolean isUserTheme(@NonNull String id) {
        return mUserThemeFiles.containsKey(id);
    }

    /**
     * Save a user theme. If the id matches a built-in theme, a suffix is added so that the
     * built-in theme is not shadowed.
     */
    @NonNull
    public synchronized AstoTheme saveUserTheme(@NonNull AstoTheme theme) throws IOException {
        String id = theme.id;
        int suffix = 2;
        while (mThemes.containsKey(id) && !mUserThemeFiles.containsKey(id)) {
            id = theme.id + "-" + suffix++;
        }
        AstoTheme saved = id.equals(theme.id) ? theme : new AstoTheme(id, theme.name, theme.dark,
            theme.foreground, theme.background, theme.cursor, theme.selection, theme.ansi, theme.extended);
        File file = new File(getUserThemesDirectory(), id + ".json");
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(saved.toJsonString().getBytes(StandardCharsets.UTF_8));
        }
        mThemes.put(saved.id, saved);
        mUserThemeFiles.put(saved.id, file);
        return saved;
    }

    public synchronized boolean deleteUserTheme(@NonNull String id) {
        File file = mUserThemeFiles.remove(id);
        if (file == null) return false;
        boolean deleted = file.delete();
        mThemes.remove(id);
        return deleted;
    }

    /** Import a theme from JSON and persist it as a user theme. */
    @NonNull
    public synchronized AstoTheme importTheme(@NonNull String json) throws JSONException, IOException {
        return saveUserTheme(AstoTheme.fromJson(json));
    }

    /** Import a Termux {@code colors.properties} content and persist it as a user theme. */
    @NonNull
    public synchronized AstoTheme importTermuxColors(@NonNull String name, @NonNull String content) throws IOException {
        Properties properties = new Properties();
        try {
            properties.load(new java.io.StringReader(content));
            return saveUserTheme(AstoTheme.fromTermuxProperties(name, properties));
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid colors.properties: " + e.getMessage(), e);
        }
    }

    @NonNull
    public synchronized String exportTheme(@NonNull String id) {
        return getTheme(id).toJsonString();
    }

    @NonNull
    private File getUserThemesDirectory() {
        File directory = new File(mContext.getFilesDir(), USER_THEMES_DIR);
        if (!directory.exists() && !directory.mkdirs()) {
            Logger.logError(LOG_TAG, "Failed to create user themes directory: " + directory.getAbsolutePath());
        }
        return directory;
    }

    @NonNull
    private static String readString(@NonNull InputStream in) throws IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
        return out.toString(StandardCharsets.UTF_8.name());
    }
}
