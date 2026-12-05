package com.cankurttekin.andmenu.applicationMain;

import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.cankurttekin.andmenu.R;
import com.cankurttekin.andmenu.applicationMain.lib.EditTextConfigurations;

public class PreferencesConfigureCommandActivity extends BaseWindowActivity {
    public static final String EXTRA_COMMAND_KEY = "extra_command_key";
    public static final String EXTRA_COMMAND_NAME = "extra_command_name";
    public static final String EXTRA_COMMAND_DEFAULT = "extra_command_default";

    private String commandKey;
    private String commandName;
    private String commandDefault;

    public PreferencesConfigureCommandActivity() {
        super(R.layout.preferences_configure_command, true);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        commandKey = intent.getStringExtra(EXTRA_COMMAND_KEY);
        commandName = intent.getStringExtra(EXTRA_COMMAND_NAME);
        commandDefault = intent.getStringExtra(EXTRA_COMMAND_DEFAULT);

        if (commandKey == null || commandName == null || commandDefault == null) {
            finish();
            return;
        }

        this.setHeaderFooterTexts(getString(R.string.preferences_title_configure_command_header) + ": " + commandName, "");
        this.setWindowBoundarySize(ROOT_WINDOW_FULL_WIDTH_IN_MOBILE, 3);

        TextView labelTextView = findViewById(R.id.configure_command_label);
        labelTextView.setText(getString(R.string.configure_command_label_prefix_format, commandName));

        final EditText inputEditText = findViewById(R.id.configure_command_edit_text);
        EditTextConfigurations.applyCommandEditTextConfigurations(inputEditText, this);

        String currentPrefix = PreferenceManager.getDefaultSharedPreferences(this).getString(commandKey, commandDefault);
        inputEditText.setText(currentPrefix);

        findViewById(R.id.configure_command_save_button).setOnClickListener(v -> {
            String newPrefix = inputEditText.getText().toString().trim();
            if (newPrefix.isEmpty()) {
                Toast.makeText(this, R.string.error_invalid_command_prefix, Toast.LENGTH_SHORT).show();
                return;
            }
            PreferenceManager.getDefaultSharedPreferences(this).edit().putString(commandKey, newPrefix).apply();
            Toast.makeText(this, getString(R.string.toast_command_prefix_updated_format, commandName, newPrefix), Toast.LENGTH_SHORT).show();
            finish();
        });

        findViewById(R.id.configure_command_reset_button).setOnClickListener(v -> {
            PreferenceManager.getDefaultSharedPreferences(this).edit().putString(commandKey, commandDefault).apply();
            Toast.makeText(this, getString(R.string.toast_command_prefix_reset_format, commandName, commandDefault), Toast.LENGTH_SHORT).show();
            finish();
        });

        this.changeBaseWindowElementSizeForAnimation(false);
        this.enableBaseWindowAnimation();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        this.changeBaseWindowElementSizeForAnimation(true);
    }
}
