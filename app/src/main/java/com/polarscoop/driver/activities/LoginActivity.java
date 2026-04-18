package com.polarscoop.driver.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.polarscoop.driver.R;

/**
 * LoginActivity – dark-themed entry screen.
 *
 * Hard-coded credentials for PoC:
 *   DRIVER01 / password123
 *   DRIVER02 / password123
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etDriverId;
    private EditText etPassword;
    private TextView tvError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etDriverId = findViewById(R.id.etDriverId);
        etPassword = findViewById(R.id.etPassword);
        tvError    = findViewById(R.id.tvError);
        Button btnSignIn = findViewById(R.id.btnSignIn);

        // Allow keyboard "Done" to trigger login
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });

        btnSignIn.setOnClickListener(v -> attemptLogin());
    }

    // ── Login logic ───────────────────────────────────────────────────────────

    private void attemptLogin() {
        String id  = etDriverId.getText().toString().trim().toUpperCase();
        String pwd = etPassword.getText().toString().trim();

        tvError.setVisibility(View.GONE);

        if (id.isEmpty() || pwd.isEmpty()) {
            tvError.setText(getString(R.string.err_fill_fields));
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        if (isValid(id, pwd)) {
            Intent intent = new Intent(this, DeliveryListActivity.class);
            intent.putExtra(DeliveryListActivity.EXTRA_DRIVER_ID, id);
            startActivity(intent);
            finish();
        } else {
            tvError.setText(getString(R.string.err_invalid_credentials));
            tvError.setVisibility(View.VISIBLE);
            etPassword.setText("");
            etPassword.requestFocus();
        }
    }

    /**
     * Validates against hard-coded driver accounts.
     * Replace with a real API call in production.
     */
    private boolean isValid(String id, String pwd) {
        boolean okId  = id.equals("DRIVER01") || id.equals("DRIVER02");
        boolean okPwd = pwd.equals("password123");
        return okId && okPwd;
    }
}
