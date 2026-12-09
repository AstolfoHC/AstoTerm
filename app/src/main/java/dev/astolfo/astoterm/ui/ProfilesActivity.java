package dev.astolfo.astoterm.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.termux.R;

import java.util.ArrayList;
import java.util.List;

import dev.astolfo.astoterm.profile.AstoProfile;
import dev.astolfo.astoterm.profile.AstoProfileRepository;
import dev.astolfo.astoterm.theme.AstoThemeRepository;

/** Lists and manages terminal profiles. */
public final class ProfilesActivity extends AppCompatActivity {

    private AstoProfileRepository mRepository;
    private AstoThemeRepository mThemeRepository;
    private ProfileAdapter mAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_astoterm_list);
        mRepository = AstoProfileRepository.get(this);
        mThemeRepository = AstoThemeRepository.get(this);

        ((TextView) findViewById(R.id.astoterm_title)).setText(R.string.astoterm_profiles);
        Button addButton = findViewById(R.id.astoterm_import_button);
        addButton.setText(R.string.astoterm_add);
        addButton.setOnClickListener(v -> startActivity(new Intent(this, ProfileEditActivity.class)));

        ListView listView = findViewById(R.id.astoterm_list);
        mAdapter = new ProfileAdapter();
        listView.setAdapter(mAdapter);
        listView.setOnItemClickListener((parent, view, position, id) -> showProfileActions(mAdapter.getItem(position)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        mAdapter.notifyDataSetChanged();
    }

    private void showProfileActions(@NonNull AstoProfile profile) {
        List<String> labels = new ArrayList<>();
        labels.add(getString(R.string.astoterm_select_profile));
        labels.add(getString(R.string.astoterm_edit));
        labels.add(getString(R.string.astoterm_duplicate));
        if (mRepository.getProfiles().size() > 1) labels.add(getString(R.string.astoterm_delete));

        new AlertDialog.Builder(this)
            .setTitle(profile.name)
            .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                switch (which) {
                    case 0:
                        mRepository.setSelectedProfile(profile.id);
                        mAdapter.notifyDataSetChanged();
                        break;
                    case 1:
                        Intent intent = new Intent(this, ProfileEditActivity.class);
                        intent.putExtra(ProfileEditActivity.EXTRA_PROFILE_ID, profile.id);
                        startActivity(intent);
                        break;
                    case 2:
                        mRepository.saveProfile(profile.copy(profile.name + " copy"));
                        mAdapter.notifyDataSetChanged();
                        break;
                    case 3:
                        confirmDelete(profile);
                        break;
                }
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }

    private void confirmDelete(@NonNull AstoProfile profile) {
        new AlertDialog.Builder(this)
            .setMessage(getString(R.string.astoterm_delete_profile_confirm, profile.name))
            .setPositiveButton(android.R.string.yes, (dialog, which) -> {
                if (!mRepository.deleteProfile(profile.id))
                    Toast.makeText(this, R.string.astoterm_cannot_delete_last_profile, Toast.LENGTH_SHORT).show();
                mAdapter.notifyDataSetChanged();
            })
            .setNegativeButton(android.R.string.no, null)
            .show();
    }

    private final class ProfileAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return mRepository.getProfiles().size();
        }

        @Override
        public AstoProfile getItem(int position) {
            return mRepository.getProfiles().get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null)
                view = LayoutInflater.from(ProfilesActivity.this).inflate(R.layout.item_astoterm_profile, parent, false);
            AstoProfile profile = getItem(position);
            TextView name = view.findViewById(R.id.astoterm_profile_name);
            TextView summary = view.findViewById(R.id.astoterm_profile_summary);
            TextView badge = view.findViewById(R.id.astoterm_profile_badge);

            name.setText(profile.name);
            String shell = profile.shell.isEmpty() ? "login shell" : profile.shell;
            String theme = mThemeRepository.getTheme(profile.themeId).name;
            summary.setText(shell + "  ·  " + theme);

            boolean selected = mRepository.getSelectedProfile().id.equals(profile.id);
            badge.setVisibility(selected ? View.VISIBLE : View.GONE);
            badge.setText(R.string.astoterm_selected);
            return view;
        }
    }
}
