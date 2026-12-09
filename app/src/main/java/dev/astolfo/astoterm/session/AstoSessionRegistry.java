package dev.astolfo.astoterm.session;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Associates a running terminal session (identified by its handle) with the AstoTerm profile and
 * theme it was started with. The terminal engine and TermuxService stay independent of AstoTerm's
 * UI models; this registry is the bridge between the two.
 */
public final class AstoSessionRegistry {

    public static final class Metadata {
        @NonNull public final String profileId;
        @NonNull public String themeId;

        Metadata(@NonNull String profileId, @NonNull String themeId) {
            this.profileId = profileId;
            this.themeId = themeId;
        }
    }

    private static final Map<String, Metadata> sMetadata = new LinkedHashMap<>();

    private AstoSessionRegistry() {
    }

    public static synchronized void register(@NonNull String sessionHandle,
                                             @NonNull String profileId,
                                             @NonNull String themeId) {
        sMetadata.put(sessionHandle, new Metadata(profileId, themeId));
    }

    @Nullable
    public static synchronized Metadata get(@NonNull String sessionHandle) {
        return sMetadata.get(sessionHandle);
    }

    /** Override the theme used by a session without changing its profile. */
    public static synchronized void updateTheme(@NonNull String sessionHandle, @NonNull String themeId) {
        Metadata metadata = sMetadata.get(sessionHandle);
        if (metadata != null) metadata.themeId = themeId;
    }

    public static synchronized void remove(@NonNull String sessionHandle) {
        sMetadata.remove(sessionHandle);
    }

    /** Remove entries for sessions that are no longer present in the given handle list. */
    public static synchronized void retainOnly(@NonNull List<String> sessionHandles) {
        List<String> toRemove = new ArrayList<>();
        for (String handle : sMetadata.keySet())
            if (!sessionHandles.contains(handle)) toRemove.add(handle);
        for (String handle : toRemove) sMetadata.remove(handle);
    }
}
