package com.rituraj.freshsenseai.ui.auth;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.database.FirebaseDatabase;
import com.rituraj.freshsenseai.MainActivity;
import com.rituraj.freshsenseai.R;
import com.rituraj.freshsenseai.model.User;
import com.rituraj.freshsenseai.utils.ValidationUtils;

public class SignUpActivity extends AppCompatActivity {
    private FirebaseDatabase database;
    private FirebaseAuth auth;
    private GoogleSignInClient googleSignInClient;
    private final int RC_SIGN_IN = 80;
    private ProgressDialog progressDialog;

    // Input Fields
    private TextInputLayout nameLayout, emailLayout, phoneLayout, passwordLayout, confirmPasswordLayout;
    private TextInputEditText etFullName, etEmail, etPhone, etPassword, etConfirmPassword;

    // Buttons
    private MaterialButton btnSignUp, btnGoogle, btnFacebook;

    // Other Views
    private CheckBox cbTerms;
    private TextView tvTerms, tvPrivacy, tvLogin, tvPasswordStrength;
    private ProgressBar passwordStrengthBar;
    private CardView signupCard;
    private View logoContainer, pulseCircle;
    private View ivBack;

    // Constants
    private static final String PREF_NAME = "FreshSenseAiPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_PHONE = "userPhone";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        initializeViews();
        setupClickListeners();
        animateViews();
    }

    private void initializeViews() {
        database = FirebaseDatabase.getInstance();
        auth = FirebaseAuth.getInstance();
        progressDialog = new ProgressDialog(SignUpActivity.this);
        progressDialog.setTitle("Account Creating...");
        progressDialog.setMessage("Account Creating...");
        progressDialog.setCancelable(false);

        // Input Layouts
        nameLayout = findViewById(R.id.nameLayout);
        emailLayout = findViewById(R.id.emailLayout);
        phoneLayout = findViewById(R.id.phoneLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        confirmPasswordLayout = findViewById(R.id.confirmPasswordLayout);

        // Input EditTexts
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        // Buttons
        btnSignUp = findViewById(R.id.btnSignUp);
        btnGoogle = findViewById(R.id.btnGoogle);
        btnFacebook = findViewById(R.id.btnFacebook);

        // Other Views
        cbTerms = findViewById(R.id.cbTerms);
        tvTerms = findViewById(R.id.tvTerms);
        tvPrivacy = findViewById(R.id.tvPrivacy);
        tvLogin = findViewById(R.id.tvLogin);
        tvPasswordStrength = findViewById(R.id.tvPasswordStrength);
        passwordStrengthBar = findViewById(R.id.passwordStrengthBar);
        signupCard = findViewById(R.id.signupCard);
        logoContainer = findViewById(R.id.logoContainer);
        pulseCircle = findViewById(R.id.pulseCircleSignup);
        ivBack = findViewById(R.id.ivBack);

        // Set initial visibility
        findViewById(R.id.passwordStrengthContainer).setVisibility(View.GONE);
    }

    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> onBackPressed());

        btnSignUp.setOnClickListener(v -> {
            performSignUp();
        });

        btnGoogle.setOnClickListener(v -> {
            progressDialog.show();
            signInSetting();
        });
        btnFacebook.setOnClickListener(v -> {
            progressDialog.show();
            signInSetting();
        });

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        btnFacebook.setOnClickListener(v -> {
            Toast.makeText(this, "Facebook Sign Up coming soon", Toast.LENGTH_SHORT).show();
        });

        tvTerms.setOnClickListener(v -> showTermsDialog());

        tvPrivacy.setOnClickListener(v -> showPrivacyDialog());

        tvLogin.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        cbTerms.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                cbTerms.setButtonTintList(getResources().getColorStateList(R.color.fresh_green));
            }
        });
    }

    private void checkPasswordStrength(String password) {
        if (password.isEmpty()) {
            findViewById(R.id.passwordStrengthContainer).setVisibility(View.GONE);
            return;
        }

        findViewById(R.id.passwordStrengthContainer).setVisibility(View.VISIBLE);

        int strength = 0;
        String strengthText = "";
        int color = 0;

        // Length check
        if (password.length() >= 8) strength++;

        // Contains digit
        if (password.matches(".*\\d.*")) strength++;

        // Contains uppercase
        if (password.matches(".*[A-Z].*")) strength++;

        // Contains lowercase
        if (password.matches(".*[a-z].*")) strength++;

        // Contains special character
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) strength++;

        switch (strength) {
            case 0:
            case 1:
                strengthText = "Very Weak";
                color = getResources().getColor(R.color.overripe_red);
                passwordStrengthBar.setProgress(20);
                break;
            case 2:
                strengthText = "Weak";
                color = getResources().getColor(R.color.ripe_orange);
                passwordStrengthBar.setProgress(40);
                break;
            case 3:
                strengthText = "Fair";
                color = getResources().getColor(R.color.ripe_orange);
                passwordStrengthBar.setProgress(60);
                break;
            case 4:
                strengthText = "Strong";
                color = getResources().getColor(R.color.fresh_green);
                passwordStrengthBar.setProgress(80);
                break;
            case 5:
                strengthText = "Very Strong";
                color = getResources().getColor(R.color.fresh_green);
                passwordStrengthBar.setProgress(100);
                break;
            default:
                strengthText = "Weak";
                color = getResources().getColor(R.color.overripe_red);
                passwordStrengthBar.setProgress(20);
                break;
        }

        tvPasswordStrength.setText("Password Strength: " + strengthText);
        tvPasswordStrength.setTextColor(color);
        passwordStrengthBar.setProgressTintList(getResources().getColorStateList(color));
    }

    private boolean validateConfirmPassword() {
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (!TextUtils.isEmpty(confirmPassword) && !password.equals(confirmPassword)) {
            confirmPasswordLayout.setError("Passwords do not match");
            return false;
        } else {
            confirmPasswordLayout.setError(null);
            return true;
        }
    }

    private boolean validateInputs() {
        boolean isValid = true;

        // Validate Full Name
        String fullName = etFullName.getText().toString().trim();
        if (TextUtils.isEmpty(fullName)) {
            nameLayout.setError("Full name is required");
            isValid = false;
        } else if (fullName.length() < 3) {
            nameLayout.setError("Name must be at least 3 characters");
            isValid = false;
        } else {
            nameLayout.setError(null);
        }

        // Validate Email
        String email = etEmail.getText().toString().trim();
        if (TextUtils.isEmpty(email)) {
            emailLayout.setError("Email is required");
            isValid = false;
        } else if (!ValidationUtils.isValidEmail(email)) {
            emailLayout.setError("Please enter a valid email address");
            isValid = false;
        } else {
            emailLayout.setError(null);
        }

        // Validate Password
        String password = etPassword.getText().toString().trim();
        if (TextUtils.isEmpty(password)) {
            passwordLayout.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            passwordLayout.setError("Password must be at least 6 characters");
            isValid = false;
        } else {
            passwordLayout.setError(null);
        }

        // Validate Confirm Password
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        if (TextUtils.isEmpty(confirmPassword)) {
            confirmPasswordLayout.setError("Please confirm your password");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            confirmPasswordLayout.setError("Passwords do not match");
            isValid = false;
        } else {
            confirmPasswordLayout.setError(null);
        }

        // Validate Terms
        if (!cbTerms.isChecked()) {
            Toast.makeText(this, "Please accept Terms of Service and Privacy Policy", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        return isValid;
    }

    private void performSignUp() {
        if (!validateInputs()) {
            // Shake animation on error
            Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
            signupCard.startAnimation(shake);
            return;
        }
        saveUserData();
    }

    private void saveUserData() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        progressDialog.show();

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        User user1 = new User();
                        if (user != null) {
                            user1.setUserId(user.getUid());
                            user1.setEmail(user.getEmail());
                            user1.setUserName(fullName);
                            user1.setProfileUrl("");
                            database.getReference().child("Users").child(user.getUid()).setValue(user1);
                            Toast.makeText(SignUpActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                            navigateToLogin();
                        }
                    } else
                        Toast.makeText(SignUpActivity.this, task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    progressDialog.dismiss();
                });
    }

    private void navigateToLogin() {
        signupCard.animate()
                .alpha(0f)
                .translationY(-100f)
                .setDuration(300)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                        finish();
                    }
                })
                .start();
    }

    private void showTermsDialog() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Terms of Service")
                .setMessage("By using FreshSenseAi, you agree to:\n\n" +
                        "1. Use the app for detecting fruit freshness\n" +
                        "2. Provide accurate information\n" +
                        "3. Not misuse the AI detection system\n" +
                        "4. Respect privacy of others\n\n" +
                        "For full terms, visit our website.")
                .setPositiveButton("Accept", (dialog, which) -> {
                    cbTerms.setChecked(true);
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void showPrivacyDialog() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Privacy Policy")
                .setMessage("We value your privacy:\n\n" +
                        "• We collect only necessary data for freshness detection\n" +
                        "• Your scan history is stored locally on your device\n" +
                        "• We do not share your personal data with third parties\n" +
                        "• You can delete your data anytime\n\n" +
                        "For more details, visit our privacy policy page.")
                .setPositiveButton("Accept", (dialog, which) -> {
                    cbTerms.setChecked(true);
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void animateViews() {
        // Pulse animation for logo
        ObjectAnimator pulseAnimator = ObjectAnimator.ofPropertyValuesHolder(pulseCircle,
                android.animation.PropertyValuesHolder.ofFloat("scaleX", 1.0f, 1.2f),
                android.animation.PropertyValuesHolder.ofFloat("scaleY", 1.0f, 1.2f),
                android.animation.PropertyValuesHolder.ofFloat("alpha", 0.5f, 0.0f)
        );
        pulseAnimator.setDuration(1500);
        pulseAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        pulseAnimator.start();

        // Slide up animation for signup card
        signupCard.setTranslationY(100f);
        signupCard.setAlpha(0f);
        signupCard.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(500)
                .setStartDelay(200)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();

        // Fade in animation for logo container
        logoContainer.setAlpha(0f);
        logoContainer.animate()
                .alpha(1f)
                .setDuration(800)
                .start();

        // Fade in animation for back button
        ivBack.setAlpha(0f);
        ivBack.animate()
                .alpha(1f)
                .setDuration(600)
                .start();
    }

    public void signInSetting() {
        Intent singnIntent = googleSignInClient.getSignInIntent();
        startActivityForResult(singnIntent, RC_SIGN_IN);
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (RC_SIGN_IN == requestCode) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                if (account != null)
                    firebaseAuthWithGoogle(account.getIdToken());
            } catch (Exception e) {
                Toast.makeText(SignUpActivity.this, "SignIn Failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        auth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        User user1 = new User();
                        if (user != null) {
                            user1.setEmail(user.getEmail());
                            user1.setUserName(user.getDisplayName());
                            user1.setProfileUrl(user.getPhotoUrl().toString());
                            database.getReference().child("Users").child(user.getUid()).setValue(user1);
                            Toast.makeText(SignUpActivity.this, "Login", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(SignUpActivity.this, MainActivity.class));
                            finish();
                        }
                    } else
                        Toast.makeText(SignUpActivity.this, task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    progressDialog.dismiss();
                });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        // Apply animation before closing
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}