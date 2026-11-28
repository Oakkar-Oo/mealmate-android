package com.oakkaroo.mealmate;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.util.TypedValue;
import android.text.InputFilter;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class RegisterActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAuth = FirebaseAuth.getInstance();

        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.WHITE);
        rootLayout.setGravity(Gravity.CENTER_HORIZONTAL);
        rootLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));

        Space topSpace = new Space(this);
        LinearLayout.LayoutParams spaceParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        topSpace.setLayoutParams(spaceParams);
        rootLayout.addView(topSpace);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(32, 32, 32, 32);
        mainLayout.setGravity(Gravity.CENTER_HORIZONTAL);
        scrollView.addView(mainLayout);

        rootLayout.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        Space bottomSpace = new Space(this);
        bottomSpace.setLayoutParams(spaceParams);
        rootLayout.addView(bottomSpace);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.meal_mate_logo);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(450, 450);
        logoParams.gravity = Gravity.CENTER_HORIZONTAL;
        logo.setLayoutParams(logoParams);
        mainLayout.addView(logo);

        TextView title = new TextView(this);
        title.setText("Create Your Account");
        title.setTextSize(24);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.parseColor("#222222"));
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        title.setPadding(0, 32, 0, 32);
        mainLayout.addView(title);

        EditText fullNameEditText = new EditText(this);
        fullNameEditText.setHint("Full Name");
        setEditTextStyle(fullNameEditText);
        fullNameEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(50)});
        fullNameEditText.setSingleLine(true);
        mainLayout.addView(fullNameEditText);

        EditText emailEditText = new EditText(this);
        emailEditText.setHint("Email Address");
        emailEditText.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        emailEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(50)});
        setEditTextStyle(emailEditText);
        emailEditText.setMinEms(10);
        emailEditText.setMaxEms(20);
        mainLayout.addView(emailEditText);

        EditText passwordEditText = new EditText(this);
        passwordEditText.setHint("Password");
        passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passwordEditText.setTypeface(Typeface.MONOSPACE);
        passwordEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(32)});
        setEditTextStyle(passwordEditText);
        passwordEditText.setMinEms(10);
        passwordEditText.setMaxEms(20);
        Drawable eyeClosed = getResources().getDrawable(R.drawable.ic_eye_closed, null);
        Drawable eyeOpen = getResources().getDrawable(R.drawable.ic_eye_open, null);
        passwordEditText.setCompoundDrawablesWithIntrinsicBounds(null, null, eyeClosed, null);
        passwordEditText.setCompoundDrawablePadding(16);
        mainLayout.addView(passwordEditText);

        EditText confirmPasswordEditText = new EditText(this);
        confirmPasswordEditText.setHint("Confirm Password");
        confirmPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        confirmPasswordEditText.setTypeface(Typeface.MONOSPACE);
        confirmPasswordEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(32)});
        setEditTextStyle(confirmPasswordEditText);
        confirmPasswordEditText.setMinEms(10);
        confirmPasswordEditText.setMaxEms(20);
        confirmPasswordEditText.setCompoundDrawablesWithIntrinsicBounds(null, null, eyeClosed, null);
        confirmPasswordEditText.setCompoundDrawablePadding(16);
        mainLayout.addView(confirmPasswordEditText);

        Button registerButton = new Button(this);
        registerButton.setText("Register");
        registerButton.setBackgroundColor(Color.parseColor("#228B22"));
        registerButton.setTextColor(Color.WHITE);
        registerButton.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        btnParams.setMargins(0, 32, 0, 0);
        registerButton.setLayoutParams(btnParams);
        mainLayout.addView(registerButton);

        TextView loginTextView = new TextView(this);
        loginTextView.setText("Already have an account? Login");
        loginTextView.setTextColor(Color.parseColor("#228B22"));
        loginTextView.setTextSize(16);
        loginTextView.setGravity(Gravity.CENTER_HORIZONTAL);
        loginTextView.setPadding(0, 32, 0, 0);
        mainLayout.addView(loginTextView);

        setContentView(rootLayout);

        final boolean[] isPasswordVisible = {false};
        passwordEditText.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                int drawableRight = 2;
                if (event.getRawX() >= (passwordEditText.getRight() - passwordEditText.getCompoundDrawables()[drawableRight].getBounds().width())) {
                    isPasswordVisible[0] = !isPasswordVisible[0];
                    if (isPasswordVisible[0]) {
                        passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                        passwordEditText.setCompoundDrawablesWithIntrinsicBounds(null, null, eyeOpen, null);
                    } else {
                        passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                        passwordEditText.setCompoundDrawablesWithIntrinsicBounds(null, null, eyeClosed, null);
                    }
                    passwordEditText.setTypeface(Typeface.MONOSPACE);
                    passwordEditText.setSelection(passwordEditText.getText().length());
                    return true;
                }
            }
            return false;
        });

        final boolean[] isConfirmPasswordVisible = {false};
        confirmPasswordEditText.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                int drawableRight = 2;
                if (event.getRawX() >= (confirmPasswordEditText.getRight() - confirmPasswordEditText.getCompoundDrawables()[drawableRight].getBounds().width())) {
                    isConfirmPasswordVisible[0] = !isConfirmPasswordVisible[0];
                    if (isConfirmPasswordVisible[0]) {
                        confirmPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                        confirmPasswordEditText.setCompoundDrawablesWithIntrinsicBounds(null, null, eyeOpen, null);
                    } else {
                        confirmPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                        confirmPasswordEditText.setCompoundDrawablesWithIntrinsicBounds(null, null, eyeClosed, null);
                    }
                    confirmPasswordEditText.setTypeface(Typeface.MONOSPACE);
                    confirmPasswordEditText.setSelection(confirmPasswordEditText.getText().length());
                    return true;
                }
            }
            return false;
        });

        registerButton.setOnClickListener(v -> {
            String fullName = fullNameEditText.getText().toString().trim();
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();
            String confirmPassword = confirmPasswordEditText.getText().toString().trim();

            if (TextUtils.isEmpty(fullName)) {
                fullNameEditText.setError("Full Name is required");
                return;
            }
            if (TextUtils.isEmpty(email)) {
                emailEditText.setError("Email is required");
                return;
            }
            if (!email.contains("@")) {
                emailEditText.setError("Please enter a valid Gmail address");
                return;
            }
            if (TextUtils.isEmpty(password)) {
                passwordEditText.setError("Password is required");
                return;
            }
            if (!password.equals(confirmPassword)) {
                confirmPasswordEditText.setError("Passwords do not match");
                return;
            }
            mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        Toast.makeText(RegisterActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this, "Registration failed: " +
                                (task.getException() != null ? task.getException().getMessage() : "Unknown error"),
                                Toast.LENGTH_LONG).show();
                    }
                });
        });

        loginTextView.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    private void setEditTextStyle(EditText editText) {
        editText.setBackgroundResource(android.R.drawable.edit_text);
        editText.setPadding(24, 24, 24, 24);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 24);
        editText.setLayoutParams(params);
    }
}