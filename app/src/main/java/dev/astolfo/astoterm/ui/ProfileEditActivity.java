package dev.astolfo.astoterm.ui;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.termux.R;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.astolfo.astoterm.profile.AstoProfile;
import dev.astolfo.astoterm.profile.AstoProfileRepository;
import dev.astolfo.astoterm.theme.AstoTheme;
import dev.astolfo.astoterm.theme.AstoThemeRepository;

/** Create or edit an {@link AstoProfile}. */
public final class ProfileEditActivity extends AppCompatActivity {

    public static final String EXTRA_PROFILE_ID = "dev.astolfo.astoterm.EXTRA_PROFILE_ID";

    private AstoProfileRepository mRepository;
    private List<AstoTheme> mThemes;
    private String mProfileId;
    private String mSelectedThemeId;

    private EditText mNameInput;
    private TextView mThemeValue;
    private EditText mShellInput;
    private EditText mCwdInput;
    private EditText mStartupInput;
    private EditText mFontInput;
    private EditText mFontSizeInput;
    private EditText mTranscriptInput;
    private EditText mCursorInput;
    private EditText mBackgroundInput;
    private EditText mEnvInput;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_astoterm_profile_edit);

        mRepository = AstoProfileRepository.get(this);
        mThemes = new ArrayList<>(AstoThemeRepository.get(this).getThemes());

        String requestedId = getIntent().getStringExtra(EXTRA_PROFILE_ID);
        AstoProfile profile = requestedId != null ? mRepository.getProfile(requestedId)
            : AstoProfile.createDefault("Profile " + (mRepository.getProfiles().size() + 1),
                mRepository.getSelectedProfile().themeId);
        mProfileId = profile.id;
        mSelectedThemeId = profile.themeId;

        mNameInput = findViewById(R.id.astoterm_profile_name_input);
        mThemeValue = findViewById(R.id.astoterm_profile_theme_value);
        mShellInput = findViewById(R.id.astoterm_profile_shell_input);
        mCwdInput = findViewById(R.id.astoterm_profile_cwd_input);
        mStartupInput = findViewById(R.id.astoterm_profile_startup_input);
        mFontInput = findViewById(R.id.astoterm_profile_font_input);
        mFontSizeInput = findViewById(R.id.astoterm_profile_font_size_input);
        mTranscriptInput = findViewById(R.id.astoterm_profile_transcript_input);
        mCursorInput = findViewById(R.id.astoterm_profile_cursor_input);
        mBackgroundInput = findViewById(R.id.astoterm_profile_background_input);
        mEnvInput = findViewById(R.id.astoterm_profile_env_input);

        mNameInput.setText(profile.name);
        mShellInput.setText(profile.shell);
        mCwdInput.setText(profile.workingDirectory);
        mStartupInput.setText(profile.startupCommand);
        mFontInput.setText(profile.fontPath);
        mFontSizeInput.setText(profile.fontSize > 0 ? String.valueOf(profile.fontSize) : "");
        mTranscriptInput.setText(profile.transcriptRows > 0 ? String.valueOf(profile.transcriptRows) : "");
        mCursorInput.setText(profile.cursorColor != 0 ? AstoTheme.toHex(profile.cursorColor) : "");
        mBackgroundInput.setText(profile.backgroundColor != 0 ? AstoTheme.toHex(profile.backgroundColor) : "");
        mEnvInput.setText(formatEnvironment(profile.environment));

        updateThemeValue();
        mThemeValue.setOnClickListener(v -> showThemePicker());

        findViewById(R.id.astoterm_save_button).setOnClickListener(v -> saveProfile());
        findViewById(R.id.astoterm_cancel_button).setOnClickListener(v -> finish());
    }

    private void showThemePicker() {
        String[] names = new String[mThemes.size()];
        int selected = 0;
        for (int i = 0; i < mThemes.size(); i++) {
            names[i] = mThemes.get(i).name;
            if (mThemes.get(i).id.equals(mSelectedThemeId)) selected = i;
        }
        new AlertDialog.Builder(this)
            .setTitle(R.string.astoterm_theme)
            .setSingleChoiceItems(names, selected, (dialog, which) -> {
                mSelectedThemeId = mThemes.get(which).id;
                updateThemeValue();
                dialog.dismiss();
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    private void updateThemeValue() {
        for (AstoTheme theme : mThemes) {
            if (theme.id.equals(mSelectedThemeId)) {
                mThemeValue.setText(theme.name);
                return;
            }
        }
        mThemeValue.setText(mSelectedThemeId);
    }

    private void saveProfile() {
        String name = mNameInput.getText().toString().trim();
        if (name.isEmpty()) {
            mNameInput.setError(getString(R.string.astoterm_profile_name));
            return;
        }

        int fontSize;
        int transcriptRows;
        int cursorColor;
        int backgroundColor;
        try {
            fontSize = parseOptionalInt(mFontSizeInput);
            transcriptRows = parseOptionalInt(mTranscriptInput);
            cursorColor = parseOptionalColor(mCursorInput);
            backgroundColor = parseOptionalColor(mBackgroundInput);
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        AstoProfile profile = new AstoProfile(mProfileId, name,
            mShellInput.getText().toString().trim(),
            mCwdInput.getText().toString().trim(),
            mSelectedThemeId,
            mFontInput.getText().toString().trim(),
            fontSize, cursorColor, backgroundColor,
            parseEnvironment(mEnvInput.getText().toString()),
            mStartupInput.getText().toString().trim(),
            transcriptRows);
        mRepository.saveProfile(profile);
        Toast.makeText(this, R.string.astoterm_profile_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    private static int parseOptionalInt(EditText input) {
        String value = input.getText().toString().trim();
        if (value.isEmpty()) return 0;
        try {
            int parsed = Integer.parseInt(value);
            if (parsed < 0) throw new NumberFormatException();
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number: " + value);
        }
    }

    private static int parseOptionalColor(EditText input) {
        String value = input.getText().toString().trim();
        if (value.isEmpty()) return 0;
        try {
            return Color.parseColor(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid color: " + value);
        }
    }

    private static String formatEnvironment(Map<String, String> environment) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, String> entry : environment.entrySet()) {
            if (builder.length() > 0) builder.append('\n');
            builder.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return builder.toString();
    }

    private static Map<String, String> parseEnvironment(String text) {
        Map<String, String> environment = new LinkedHashMap<>();
        for (String line : text.split("\\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
            int equals = trimmed.indexOf('=');
            if (equals <= 0) continue;
            String key = trimmed.substring(0, equals).trim();
            if (!key.matches("[A-Za-z_][A-Za-z0-9_]*")) continue;
            environment.put(key, trimmed.substring(equals + 1));
        }
        return environment;
    }
}
