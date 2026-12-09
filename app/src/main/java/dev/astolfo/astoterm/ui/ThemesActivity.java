package dev.astolfo.astoterm.ui;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.termux.R;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import dev.astolfo.astoterm.profile.AstoProfile;
import dev.astolfo.astoterm.profile.AstoProfileRepository;
import dev.astolfo.astoterm.theme.AstoTheme;
import dev.astolfo.astoterm.theme.AstoThemeRepository;

/** Lists, previews, imports and exports terminal color themes. */
public final class ThemesActivity extends AppCompatActivity {

    private AstoThemeRepository mThemeRepository;
    private AstoProfileRepository mProfileRepository;
    private ThemeAdapter mAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_astoterm_list);
        mThemeRepository = AstoThemeRepository.get(this);
        mProfileRepository = AstoProfileRepository.get(this);

        ListView listView = findViewById(R.id.astoterm_list);
        mAdapter = new ThemeAdapter();
        listView.setAdapter(mAdapter);
        listView.setOnItemClickListener((parent, view, position, id) -> showThemeActions(mAdapter.getItem(position)));

        findViewById(R.id.astoterm_import_button).setOnClickListener(v -> showImportDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        mThemeRepository.reload();
        mAdapter.notifyDataSetChanged();
    }

    private void showThemeActions(@NonNull AstoTheme theme) {
        final List<String> labels = new ArrayList<>();
        labels.add(getString(R.string.astoterm_apply_theme));
        labels.add(getString(R.string.astoterm_set_as_default_theme));
        labels.add(getString(R.string.astoterm_export));
        final boolean userTheme = mThemeRepository.isUserTheme(theme.id);
        if (userTheme) labels.add(getString(R.string.astoterm_delete));

        new AlertDialog.Builder(this)
            .setTitle(theme.name)
            .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                switch (which) {
                    case 0:
                        applyToCurrentTerminal(theme);
                        break;
                    case 1:
                        setAsDefaultTheme(theme);
                        break;
                    case 2:
                        exportTheme(theme);
                        break;
                    case 3:
                        if (userTheme) deleteTheme(theme);
                        break;
                }
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    private void applyToCurrentTerminal(@NonNull AstoTheme theme) {
        mProfileRepository.setPendingTheme(theme.id);
        Toast.makeText(this, R.string.astoterm_theme_applied, Toast.LENGTH_SHORT).show();
    }

    private void setAsDefaultTheme(@NonNull AstoTheme theme) {
        AstoProfile profile = mProfileRepository.getSelectedProfile();
        profile.themeId = theme.id;
        mProfileRepository.saveProfile(profile);
        mAdapter.notifyDataSetChanged();
        Toast.makeText(this, R.string.astoterm_profile_saved, Toast.LENGTH_SHORT).show();
    }

    private void exportTheme(@NonNull AstoTheme theme) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText(theme.name, theme.toJsonString()));
        Toast.makeText(this, R.string.astoterm_exported_to_clipboard, Toast.LENGTH_SHORT).show();
    }

    private void deleteTheme(@NonNull AstoTheme theme) {
        if (mThemeRepository.deleteUserTheme(theme.id)) {
            mAdapter.notifyDataSetChanged();
            Toast.makeText(this, R.string.astoterm_theme_deleted, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.astoterm_builtin_theme_cannot_be_deleted, Toast.LENGTH_SHORT).show();
        }
    }

    private void showImportDialog() {
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_astoterm_import_theme, null);
        EditText nameInput = content.findViewById(R.id.astoterm_import_name);
        EditText contentInput = content.findViewById(R.id.astoterm_import_content);
        new AlertDialog.Builder(this)
            .setTitle(R.string.astoterm_import)
            .setView(content)
            .setPositiveButton(R.string.astoterm_import, (dialog, which) -> {
                String text = contentInput.getText().toString().trim();
                if (text.isEmpty()) return;
                try {
                    AstoTheme theme;
                    if (text.startsWith("{")) {
                        theme = mThemeRepository.importTheme(text);
                    } else {
                        String name = nameInput.getText().toString().trim();
                        if (name.isEmpty()) name = "Imported colors";
                        theme = mThemeRepository.importTermuxColors(name, text);
                    }
                    mAdapter.notifyDataSetChanged();
                    Toast.makeText(this, getString(R.string.astoterm_theme_imported, theme.name), Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(this, getString(R.string.astoterm_import_failed, String.valueOf(e.getMessage())), Toast.LENGTH_LONG).show();
                }
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    private final class ThemeAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return mThemeRepository.getThemes().size();
        }

        @Override
        public AstoTheme getItem(int position) {
            return mThemeRepository.getThemes().get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null)
                view = LayoutInflater.from(ThemesActivity.this).inflate(R.layout.item_astoterm_theme, parent, false);
            AstoTheme theme = getItem(position);
            AstoThemePreviewView preview = view.findViewById(R.id.astoterm_theme_preview);
            TextView name = view.findViewById(R.id.astoterm_theme_name);
            TextView id = view.findViewById(R.id.astoterm_theme_id);
            TextView badge = view.findViewById(R.id.astoterm_theme_badge);
            preview.setTheme(theme);
            name.setText(theme.name);
            id.setText(theme.id);
            boolean selected = mProfileRepository.getSelectedProfile().themeId.equals(theme.id);
            badge.setVisibility(selected ? View.VISIBLE : View.GONE);
            badge.setText(R.string.astoterm_selected);
            return view;
        }
    }
}
