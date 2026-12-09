package dev.astolfo.astoterm.profile;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.termux.shared.termux.TermuxConstants;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A terminal profile: it describes how a new session is started and how it is rendered.
 * Colors are referenced by theme id so that palettes can be changed without touching the engine.
 */
public final class AstoProfile {

    @NonNull public final String id;
    @NonNull public String name;
    /** Absolute shell path, or empty to let Termux choose the default login shell. */
    @NonNull public String shell;
    /** Starting directory, or empty to use the previous session's directory / home. */
    @NonNull public String workingDirectory;
    @NonNull public String themeId;
    /** Absolute font file path, or empty for the default monospace font. */
    @NonNull public String fontPath;
    /** Font size in sp, or 0 to use the global terminal font size. */
    public int fontSize;
    /** Cursor color override (ARGB), or 0 to use the theme cursor color. */
    public int cursorColor;
    /** Background color override (ARGB), or 0 to use the theme background. */
    public int backgroundColor;
    /** Extra environment variables exported for the session. */
    @NonNull public final Map<String, String> environment;
    /** Optional command run instead of an interactive shell (e.g. tmux). */
    @NonNull public String startupCommand;
    /** Transcript rows, or 0 to use the global setting. */
    public int transcriptRows;

    public AstoProfile(@NonNull String id, @NonNull String name, @NonNull String shell,
                       @NonNull String workingDirectory, @NonNull String themeId,
                       @NonNull String fontPath, int fontSize, int cursorColor, int backgroundColor,
                       @NonNull Map<String, String> environment, @NonNull String startupCommand,
                       int transcriptRows) {
        this.id = id;
        this.name = name;
        this.shell = shell;
        this.workingDirectory = workingDirectory;
        this.themeId = themeId;
        this.fontPath = fontPath;
        this.fontSize = fontSize;
        this.cursorColor = cursorColor;
        this.backgroundColor = backgroundColor;
        this.environment = environment;
        this.startupCommand = startupCommand;
        this.transcriptRows = transcriptRows;
    }

    @NonNull
    public static AstoProfile createDefault(@NonNull String name, @NonNull String themeId) {
        return new AstoProfile(UUID.randomUUID().toString(), name, "", "",
            themeId, "", 0, 0, 0, new LinkedHashMap<>(), "", 0);
    }

    @NonNull
    public AstoProfile copy(@NonNull String newName) {
        return new AstoProfile(UUID.randomUUID().toString(), newName, shell, workingDirectory,
            themeId, fontPath, fontSize, cursorColor, backgroundColor,
            new LinkedHashMap<>(environment), startupCommand, transcriptRows);
    }

    @NonNull
    public JSONObject toJson() {
        try {
            JSONObject object = new JSONObject();
            object.put("id", id);
            object.put("name", name);
            object.put("shell", shell);
            object.put("workingDirectory", workingDirectory);
            object.put("themeId", themeId);
            object.put("fontPath", fontPath);
            object.put("fontSize", fontSize);
            object.put("cursorColor", cursorColor);
            object.put("backgroundColor", backgroundColor);
            object.put("startupCommand", startupCommand);
            object.put("transcriptRows", transcriptRows);
            JSONObject env = new JSONObject();
            for (Map.Entry<String, String> entry : environment.entrySet())
                env.put(entry.getKey(), entry.getValue());
            object.put("environment", env);
            return object;
        } catch (JSONException e) {
            throw new IllegalStateException("Unable to serialize profile", e);
        }
    }

    @NonNull
    public static AstoProfile fromJson(@NonNull JSONObject object) throws JSONException {
        Map<String, String> environment = new LinkedHashMap<>();
        JSONObject env = object.optJSONObject("environment");
        if (env != null) {
            Iterator<String> keys = env.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                environment.put(key, env.optString(key, ""));
            }
        }
        return new AstoProfile(
            object.optString("id", UUID.randomUUID().toString()),
            object.optString("name", "Profil"),
            object.optString("shell", ""),
            object.optString("workingDirectory", ""),
            object.optString("themeId", "astoterm-dark"),
            object.optString("fontPath", ""),
            object.optInt("fontSize", 0),
            object.optInt("cursorColor", 0),
            object.optInt("backgroundColor", 0),
            environment,
            object.optString("startupCommand", ""),
            object.optInt("transcriptRows", 0));
    }

    /** Resolve a path that may start with "~" or "$PREFIX". */
    @NonNull
    public static String expandPath(@Nullable String path) {
        if (path == null || path.isEmpty()) return "";
        if (path.equals("~")) return TermuxConstants.TERMUX_HOME_DIR_PATH;
        if (path.startsWith("~/")) return TermuxConstants.TERMUX_HOME_DIR_PATH + path.substring(1);
        if (path.equals("$PREFIX")) return TermuxConstants.TERMUX_PREFIX_DIR_PATH;
        if (path.startsWith("$PREFIX/")) return TermuxConstants.TERMUX_PREFIX_DIR_PATH + path.substring(7);
        return path;
    }
}
