package com.example.nutriai;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.Patterns;
import android.view.View;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.text.Editable;
import android.content.DialogInterface;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class Registration extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etDob, etPassword, etConfirmPassword;
    private CheckBox cbTerms;
    private MaterialButton btnCreate;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registration);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance("https://nutriguideai-7c6bf-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference();

        // Bind Views
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etDob = findViewById(R.id.etDob);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        cbTerms = findViewById(R.id.cbTerms);
        btnCreate = findViewById(R.id.btnCreate);

        setupTermsClickableSpans();

        btnCreate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });

        findViewById(R.id.tvLogin).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Go back to Login (MainActivity)
            }
        });
    }

    private void setupTermsClickableSpans() {
        String text = getString(R.string.terms_checkbox);
        SpannableString ss = new SpannableString(text);

        ClickableSpan termsSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                Toast.makeText(Registration.this, "Terms & Conditions page coming soon.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(true);
                ds.setColor(Color.parseColor("#2E7D32"));
            }
        };

        ClickableSpan privacySpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                Toast.makeText(Registration.this, "Privacy Policy page coming soon.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(true);
                ds.setColor(Color.parseColor("#2E7D32"));
            }
        };

        // Find positions of "Terms & Conditions" and "Privacy Policy"
        int termsStart = text.indexOf("Terms & Conditions");
        int termsEnd = termsStart + "Terms & Conditions".length();
        int privacyStart = text.indexOf("Privacy Policy");
        int privacyEnd = privacyStart + "Privacy Policy".length();

        if (termsStart != -1) {
            ss.setSpan(termsSpan, termsStart, termsEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (privacyStart != -1) {
            ss.setSpan(privacySpan, privacyStart, privacyEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        cbTerms.setText(ss);
        cbTerms.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private void registerUser() {Editable nameText = etName.getText();
        String name = (nameText != null) ? nameText.toString().trim() : "";

        Editable emailText = etEmail.getText();
        String email = (emailText != null) ? emailText.toString().trim() : "";

        Editable ageText = etDob.getText();
        String age = (ageText != null) ? ageText.toString().trim() : "";

        Editable passwordText = etPassword.getText();
        String password = (passwordText != null) ? passwordText.toString().trim() : "";

        Editable confirmPasswordText = etConfirmPassword.getText();
        String confirmPassword = (confirmPasswordText != null)
                ? confirmPasswordText.toString().trim()
                : "";
        // Validation
        if (TextUtils.isEmpty(name)) {
            etName.setError("Full name is required");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Valid email is required");
            return;
        }
        if (TextUtils.isEmpty(age)) {
            etDob.setError("Age is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }

        // Checkbox validation
        if (!cbTerms.isChecked()) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Terms & Conditions")
                    .setMessage("Please accept the Terms & Conditions and Privacy Policy before creating your account.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        btnCreate.setEnabled(false);

        // Firebase Auth
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                saveUserToDatabase(user.getUid(), name, email, age);
                            }
                        } else {
                            btnCreate.setEnabled(true);
                            String error = task.getException() != null ? task.getException().getMessage() : "Registration failed";
                            Toast.makeText(Registration.this, "Error: " + error, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void saveUserToDatabase(String uid, String name, String email, String age) {
        User userProfile = new User(name, email, age);

        mDatabase.child("users").child(uid).setValue(userProfile)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        btnCreate.setEnabled(true);
                        if (task.isSuccessful()) {
                            new MaterialAlertDialogBuilder(Registration.this)
                                    .setTitle("Registration Successful")
                                    .setMessage("Your account has been created successfully.\nYou can now log in.")
                                    .setPositiveButton("Login", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            startActivity(new Intent(Registration.this, MainActivity.class));
                                            finish();
                                        }
                                    })
                                    .setCancelable(false)
                                    .show();
                        } else {
                            String error = task.getException() != null ? task.getException().getMessage() : "Failed to save user data";
                            Toast.makeText(Registration.this, "Error: " + error, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}
