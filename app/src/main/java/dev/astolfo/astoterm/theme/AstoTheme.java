package dev.astolfo.astoterm.theme;

import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.termux.terminal.TerminalColorScheme;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * An AstoTerm color theme. It contains the 16 ANSI colors plus the special colors and can be
 * converted to a {@link TerminalColorScheme} for a single terminal session.
 *
 * <p>The JSON format is intentionally a superset of Termux's {@code colors.properties} format so
 * that themes can be imported from and exported to a Termux compatible file.</p>
 */
public final class AstoTheme {

    public static final int ANSI_COLOR_COUNT = 16;

    public static final String DEFAULT_THEME_ID = "astoterm-dark";

    @NonNull public final String id;
    @NonNull public final String name;
    public final boolean dark;
    public final int foreground;
    public final int background;
    public final int cursor;
    public final int selection;
    @NonNull public final int[] ansi;
    /** Optional overrides for indexed colors 16-255. */
    @NonNull public final Map<Integer, Integer> extended;

    public AstoTheme(@NonNull String id, @NonNull String name, boolean dark,
                     int foreground, int background, int cursor, int selection,
                     @NonNull int[] ansi, @Nullable Map<Integer, Integer> extended) {
        if (ansi.length != ANSI_COLOR_COUNT)
            throw new IllegalArgumentException("ansi must contain exactly " + ANSI_COLOR_COUNT + " colors");
        this.id = id;
        this.name = name;
        this.dark = dark;
        this.foreground = foreground;
        this.background = background;
        this.cursor = cursor;
        this.selection = selection;
        this.ansi = ansi;
        this.extended = extended != null ? extended : new LinkedHashMap<>();
    }

    /** Convert this theme to a properties object understood by {@link TerminalColorScheme#updateWith}. */
    @NonNull
    public Properties toProperties() {
        Properties props = new Properties();
        for (int i = 0; i < ANSI_COLOR_COUNT; i++) {
            props.setProperty("color" + i, toHex(ansi[i]));
        }
        props.setProperty("foreground", toHex(foreground));
        props.setProperty("background", toHex(background));
        props.setProperty("cursor", toHex(cursor));
        for (Map.Entry<Integer, Integer> entry : extended.entrySet()) {
            props.setProperty("color" + entry.getKey(), toHex(entry.getValue()));
        }
        return props;
    }

    /** Create a terminal color scheme for this theme. */
    @NonNull
    public TerminalColorScheme toColorScheme() {
        TerminalColorScheme scheme = new TerminalColorScheme();
        scheme.updateWith(toProperties());
        return scheme;
    }

    @NonNull
    public JSONObject toJson() {
        try {
            JSONObject object = new JSONObject();
            object.put("schema", 1);
            object.put("id", id);
            object.put("name", name);
            object.put("dark", dark);
            object.put("foreground", toHex(foreground));
            object.put("background", toHex(background));
            object.put("cursor", toHex(cursor));
            object.put("selection", toHex(selection));
            JSONArray colors = new JSONArray();
            for (int color : ansi) colors.put(toHex(color));
            object.put("ansi", colors);
            if (!extended.isEmpty()) {
                JSONObject ext = new JSONObject();
                for (Map.Entry<Integer, Integer> entry : extended.entrySet()) {
                    ext.put(String.valueOf(entry.getKey()), toHex(entry.getValue()));
                }
                object.put("extended", ext);
            }
            return object;
        } catch (JSONException e) {
            throw new IllegalStateException("Unable to serialize theme", e);
        }
    }

    @NonNull
    public String toJsonString() {
        try {
            return toJson().toString(2);
        } catch (JSONException e) {
            throw new IllegalStateException("Unable to serialize theme", e);
        }
    }

    @NonNull
    public static AstoTheme fromJson(@NonNull JSONObject object) throws JSONException {
        String name = object.getString("name");
        String id = object.optString("id", slugify(name));
        boolean dark = object.optBoolean("dark", true);
        int foreground = parseColor(object.getString("foreground"), 0xFFE8E8EA);
        int background = parseColor(object.getString("background"), 0xFF0B0B0D);
        int cursor = parseColor(object.optString("cursor", ""), foreground);
        int selection = parseColor(object.optString("selection", ""), 0xFF2A1215);

        JSONArray ansiArray = object.getJSONArray("ansi");
        if (ansiArray.length() != ANSI_COLOR_COUNT)
            throw new JSONException("The 'ansi' array must contain exactly " + ANSI_COLOR_COUNT + " colors");
        int[] ansi = new int[ANSI_COLOR_COUNT];
        for (int i = 0; i < ANSI_COLOR_COUNT; i++) {
            ansi[i] = parseColor(ansiArray.getString(i), foreground);
        }

        Map<Integer, Integer> extended = new LinkedHashMap<>();
        JSONObject extendedObject = object.optJSONObject("extended");
        if (extendedObject != null) {
            Iterator<String> keys = extendedObject.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                try {
                    int index = Integer.parseInt(key);
                    if (index >= 0 && index <= 255)
                        extended.put(index, parseColor(extendedObject.getString(key), foreground));
                } catch (NumberFormatException ignored) {
                    // Ignore invalid extended color index.
                }
            }
        }

        return new AstoTheme(id, name, dark, foreground, background, cursor, selection, ansi, extended);
    }

    @NonNull
    public static AstoTheme fromJson(@NonNull String json) throws JSONException {
        return fromJson(new JSONObject(json));
    }

    /**
     * Parse a theme from Termux's {@code colors.properties}. Only foreground, background, cursor
     * and color0-color255 are read. The theme name is used as the identifier.
     */
    @NonNull
    public static AstoTheme fromTermuxProperties(@NonNull String name, @NonNull Properties props) {
        int foreground = parseColor(props.getProperty("foreground", ""), 0xFFE8E8EA);
        int background = parseColor(props.getProperty("background", ""), 0xFF0B0B0D);
        int cursor = parseColor(props.getProperty("cursor", ""), foreground);
        int[] ansi = new int[ANSI_COLOR_COUNT];
        Map<Integer, Integer> extended = new LinkedHashMap<>();
        for (int i = 0; i < ANSI_COLOR_COUNT; i++)
            ansi[i] = parseColor(props.getProperty("color" + i, ""), foreground);
        for (int i = ANSI_COLOR_COUNT; i <= 255; i++) {
            String value = props.getProperty("color" + i);
            if (value != null) extended.put(i, parseColor(value, foreground));
        }
        return new AstoTheme(slugify(name), name, true, foreground, background, cursor,
            0xFF2A1215, ansi, extended);
    }

    /** Parse an Android color string, returning the fallback if it is empty or invalid. */
    public static int parseColor(@Nullable String value, int fallback) {
        if (value == null || value.isEmpty()) return fallback;
        try {
            return Color.parseColor(value);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }

    @NonNull
    public static String toHex(int color) {
        return String.format("#%06X", color & 0xFFFFFF);
    }

    @NonNull
    public static String slugify(@NonNull String value) {
        String slug = value.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        return slug.isEmpty() ? "theme" : slug;
    }
}
