package dev.astolfo.astoterm.profile;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.termux.shared.logger.Logger;
import com.termux.shared.termux.TermuxConstants;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Persistent store for {@link AstoProfile}. Profiles are stored as a JSON array in the app's
 * private directory. The selected profile is stored in shared preferences.
 */
public final class AstoProfileRepository {

    private static final String LOG_TAG = "AstoProfileRepository";
    private static final String PROFILES_DIR = "profiles";
    private static final String PROFILES_FILE = "profiles.json";
    private static final String PREFS_NAME = "astoterm";
    private static final String KEY_SELECTED_PROFILE = "selected_profile_id";
    private static final String KEY_PENDING_THEME = "pending_theme_id";

    private static AstoProfileRepository sInstance;

    private final Context mContext;
    private final SharedPreferences mPreferences;
    private final List<AstoProfile> mProfiles = new ArrayList<>();

    private AstoProfileRepository(@NonNull Context context) {
        mContext = context.getApplicationContext();
        mPreferences = mContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        load();
    }

    @NonNull
    public static synchronized AstoProfileRepository get(@NonNull Context context) {
        if (sInstance == null) sInstance = new AstoProfileRepository(context);
        return sInstance;
    }

    private synchronized void load() {
        mProfiles.clear();
        File file = getProfilesFile();
        if (file.isFile()) {
            try (InputStream in = new FileInputStream(file)) {
                java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
                JSONArray array = new JSONArray(out.toString(StandardCharsets.UTF_8.name()));
                for (int i = 0; i < array.length(); i++)
                    mProfiles.add(AstoProfile.fromJson(array.getJSONObject(i)));
            } catch (Exception e) {
                Logger.logStackTraceWithMessage(LOG_TAG, "Failed to load profiles", e);
            }
        }
        if (mProfiles.isEmpty()) {
            mProfiles.add(AstoProfile.createDefault("AstoTerm", "astoterm-dark"));
            save();
        }
    }

    @NonNull
    public synchronized List<AstoProfile> getProfiles() {
        return Collections.unmodifiableList(new ArrayList<>(mProfiles));
    }

    @Nullable
    public synchronized AstoProfile findProfile(@Nullable String id) {
        if (id == null) return null;
        for (AstoProfile profile : mProfiles)
            if (profile.id.equals(id)) return profile;
        return null;
    }

    @NonNull
    public synchronized AstoProfile getProfile(@Nullable String id) {
        AstoProfile profile = findProfile(id);
        if (profile != null) return profile;
        if (!mProfiles.isEmpty()) return mProfiles.get(0);
        AstoProfile profile2 = AstoProfile.createDefault("AstoTerm", "astoterm-dark");
        mProfiles.add(profile2);
        save();
        return profile2;
    }

    @NonNull
    public synchronized AstoProfile getSelectedProfile() {
        return getProfile(mPreferences.getString(KEY_SELECTED_PROFILE, null));
    }

    public synchronized void setSelectedProfile(@NonNull String id) {
        mPreferences.edit().putString(KEY_SELECTED_PROFILE, id).apply();
    }

    /** Store a theme to apply to the current terminal the next time the terminal activity starts. */
    public synchronized void setPendingTheme(@NonNull String themeId) {
        mPreferences.edit().putString(KEY_PENDING_THEME, themeId).apply();
    }

    /** Return and clear the pending theme id, or null if none. */
    @Nullable
    public synchronized String consumePendingTheme() {
        String themeId = mPreferences.getString(KEY_PENDING_THEME, null);
        if (themeId != null) mPreferences.edit().remove(KEY_PENDING_THEME).apply();
        return themeId;
    }

    @NonNull
    public synchronized AstoProfile saveProfile(@NonNull AstoProfile profile) {
        for (int i = 0; i < mProfiles.size(); i++) {
            if (mProfiles.get(i).id.equals(profile.id)) {
                mProfiles.set(i, profile);
                save();
                return profile;
            }
        }
        mProfiles.add(profile);
        save();
        return profile;
    }

    public synchronized boolean deleteProfile(@NonNull String id) {
        if (mProfiles.size() <= 1) return false;
        for (int i = 0; i < mProfiles.size(); i++) {
            if (mProfiles.get(i).id.equals(id)) {
                mProfiles.remove(i);
                if (id.equals(mPreferences.getString(KEY_SELECTED_PROFILE, null)))
                    mPreferences.edit().putString(KEY_SELECTED_PROFILE, mProfiles.get(0).id).apply();
                save();
                return true;
            }
        }
        return false;
    }

    private synchronized void save() {
        try {
            JSONArray array = new JSONArray();
            for (AstoProfile profile : mProfiles) array.put(profile.toJson());
            File file = getProfilesFile();
            File parent = file.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs())
                throw new IOException("Failed to create " + parent.getAbsolutePath());
            try (FileOutputStream out = new FileOutputStream(file)) {
                out.write(array.toString(2).getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            Logger.logStackTraceWithMessage(LOG_TAG, "Failed to save profiles", e);
        }
    }

    @NonNull
    private File getProfilesFile() {
        File directory = new File(mContext.getFilesDir(), PROFILES_DIR);
        if (!directory.exists()) directory.mkdirs();
        return new File(directory, PROFILES_FILE);
    }
}
