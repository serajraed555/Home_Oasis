package com.example.homeoasis.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.homeoasis.R;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class AuthActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private EditText etEmail, etPassword, etName;
    private MaterialButton btnSubmit, btnGuest;
    private TextView btnModeLogin, btnModeRegister, tvForgotPassword, tvNameLabel, tvEmailLabel;
    private ProgressBar progressBar;
    private boolean isLoginMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() != null) {
            goToDashboard();
            return;
        }

        setContentView(R.layout.activity_auth);

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etName = findViewById(R.id.et_name);
        btnSubmit = findViewById(R.id.btn_login);
        btnGuest = findViewById(R.id.btn_guest);
        btnModeLogin = findViewById(R.id.btn_mode_login);
        btnModeRegister = findViewById(R.id.btn_mode_register);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);
        tvNameLabel = findViewById(R.id.tv_name_label);
        tvEmailLabel = findViewById(R.id.tv_email_label);
        progressBar = findViewById(R.id.auth_progress);

        btnSubmit.setOnClickListener(v -> handleAuth());
        btnGuest.setOnClickListener(v -> anonymousLogin());
        
        btnModeLogin.setOnClickListener(v -> {
            isLoginMode = true;
            updateUI();
        });
        
        btnModeRegister.setOnClickListener(v -> {
            isLoginMode = false;
            updateUI();
        });

        tvForgotPassword.setOnClickListener(v -> handleForgotPassword());
    }

    private void updateUI() {
        if (isLoginMode) {
            btnModeLogin.setBackgroundResource(R.drawable.bg_btn_primary);
            btnModeLogin.setTextColor(android.graphics.Color.WHITE);
            btnModeRegister.setBackground(null);
            btnModeRegister.setTextColor(getResources().getColor(R.color.text_muted));
            btnSubmit.setText(R.string.login_btn);
            btnGuest.setVisibility(View.VISIBLE);
            tvForgotPassword.setVisibility(View.VISIBLE);
            etName.setVisibility(View.GONE);
            tvNameLabel.setVisibility(View.GONE);
            tvEmailLabel.setVisibility(View.VISIBLE);
        } else {
            btnModeRegister.setBackgroundResource(R.drawable.bg_btn_primary);
            btnModeRegister.setTextColor(android.graphics.Color.WHITE);
            btnModeLogin.setBackground(null);
            btnModeLogin.setTextColor(getResources().getColor(R.color.text_muted));
            btnSubmit.setText(R.string.register_btn);
            btnGuest.setVisibility(View.GONE);
            tvForgotPassword.setVisibility(View.GONE);
            etName.setVisibility(View.VISIBLE);
            tvNameLabel.setVisibility(View.VISIBLE);
            tvEmailLabel.setVisibility(View.VISIBLE);
        }
    }

    private void handleAuth() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String name = etName.getText().toString().trim();

        if (email.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.isEmpty()) {
            Toast.makeText(this, "يرجى إدخال كلمة المرور", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (!isLoginMode && name.isEmpty()) {
            Toast.makeText(this, "يرجى إدخال اسمك الكامل", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);
        if (isLoginMode) {
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, R.string.login_success, Toast.LENGTH_SHORT).show();
                            goToDashboard();
                        } else {
                            showLoading(false);
                            handleAuthError(task.getException());
                        }
                    });
        } else {
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                        .setDisplayName(name)
                                        .build();
                                user.updateProfile(profileUpdates).addOnCompleteListener(updateTask -> {
                                    Toast.makeText(this, R.string.register_success, Toast.LENGTH_LONG).show();
                                    isLoginMode = true;
                                    updateUI();
                                    showLoading(false);
                                });
                            }
                        } else {
                            showLoading(false);
                            handleAuthError(task.getException());
                        }
                    });
        }
    }

    private void handleAuthError(Exception exception) {
        if (exception instanceof com.google.firebase.FirebaseNetworkException) {
            Toast.makeText(this, getString(R.string.no_internet_ai), Toast.LENGTH_LONG).show();
        } else if (exception instanceof com.google.firebase.auth.FirebaseAuthInvalidUserException) {
            Toast.makeText(this, getString(R.string.error_user_not_found), Toast.LENGTH_LONG).show();
        } else if (exception instanceof com.google.firebase.auth.FirebaseAuthInvalidCredentialsException) {
            Toast.makeText(this, getString(R.string.error_wrong_password), Toast.LENGTH_LONG).show();
        } else if (exception instanceof com.google.firebase.auth.FirebaseAuthUserCollisionException) {
            Toast.makeText(this, getString(R.string.error_email_exists), Toast.LENGTH_LONG).show();
        } else if (exception instanceof com.google.firebase.auth.FirebaseAuthWeakPasswordException) {
            Toast.makeText(this, getString(R.string.error_weak_password), Toast.LENGTH_LONG).show();
        } else {
            // رسالة الاعتذار العامة
            Toast.makeText(this, getString(R.string.auth_apology), Toast.LENGTH_LONG).show();
        }
    }

    private void handleForgotPassword() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty()) {
            Toast.makeText(this, "يرجى إدخال بريدك الإلكتروني أولاً", Toast.LENGTH_SHORT).show();
            return;
        }
        
        showLoading(true);
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    showLoading(false);
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "تم إرسال رابط إعادة تعيين كلمة المرور إلى بريدك", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "فشلت العملية، تأكد من صحة البريد", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void anonymousLogin() {
        showLoading(true);
        mAuth.signInAnonymously()
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, R.string.welcome_guest_msg, Toast.LENGTH_LONG).show();
                        goToDashboard();
                    } else {
                        showLoading(false);
                        Toast.makeText(this, getString(R.string.no_internet_ai), Toast.LENGTH_SHORT).show();
                        Toast.makeText(this, R.string.welcome_guest_msg, Toast.LENGTH_LONG).show();
                        goToDashboard();
                    }
                });
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSubmit.setEnabled(!show);
        btnGuest.setEnabled(!show);
        etEmail.setEnabled(!show);
        etPassword.setEnabled(!show);
        etName.setEnabled(!show);
    }

    private void goToDashboard() {
        startActivity(new Intent(this, HomeDashboard.class));
        finish();
    }
}
