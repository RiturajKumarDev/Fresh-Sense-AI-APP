package com.rituraj.freshsenseai.ui.auth;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.rituraj.freshsenseai.MainActivity;
import com.rituraj.freshsenseai.R;
import com.rituraj.freshsenseai.model.LanguageModel;
import com.rituraj.freshsenseai.model.User;
import com.rituraj.freshsenseai.utils.ValidationUtils;

import java.util.ArrayList;

public class LoginActivity extends AppCompatActivity {
    private FirebaseDatabase database;
    private DatabaseReference reference;
    private FirebaseAuth auth;
    private GoogleSignInClient googleSignInClient;
    private final int RC_SIGN_IN = 80;
    private ProgressDialog progressDialog;

    private TextInputLayout emailLayout, passwordLayout;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin, btnGoogle, btnFacebook;
    private TextView tvForgotPassword, tvSignUp;
    private CardView loginCard;
    private View pulseCircle;
    private View logoContainer;
    private Spinner selectLanguage;
    private final ArrayList<LanguageModel> languages = new ArrayList<>();

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    private static final String PREF_NAME = "FreshSenseAiPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_NAME = "userName";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initializeViews();
        setupSharedPreferences();
        setupClickListeners();
        setupInputListeners();
        animateViews();
    }

    private void initializeViews() {
        database = FirebaseDatabase.getInstance();
        reference = database.getReference();
        auth = FirebaseAuth.getInstance();
        progressDialog = new ProgressDialog(LoginActivity.this);
        progressDialog.setTitle("Login");
        progressDialog.setMessage("Login ....");
        progressDialog.setCancelable(false);

        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogle = findViewById(R.id.btnGoogle);
        btnFacebook = findViewById(R.id.btnFacebook);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvSignUp = findViewById(R.id.tvSignUp);
        loginCard = findViewById(R.id.loginCard);
        pulseCircle = findViewById(R.id.pulseCircleLogin);
        logoContainer = findViewById(R.id.logoContainer);
        selectLanguage = findViewById(R.id.selectLanguage);
        languageSetting();

        btnGoogle.setOnClickListener((v) -> {
            progressDialog.show();
            signInSetting();
        });
        btnFacebook.setOnClickListener((v) -> {
            progressDialog.show();
            saveLanguage(LoginActivity.this, languages.get(selectLanguage.getSelectedItemPosition()));
            signInSetting();
        });
        if (auth.getCurrentUser() != null) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        }

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void languageSetting() {
        Spinner spinner = findViewById(R.id.selectLanguage);
        languages.add(new LanguageModel("English", "en"));
        languages.add(new LanguageModel("Afrikaans", "af"));
        languages.add(new LanguageModel("Albanian", "sq"));
        languages.add(new LanguageModel("Arabic", "ar"));
        languages.add(new LanguageModel("Belarusian", "be"));
        languages.add(new LanguageModel("Bengali", "bn"));
        languages.add(new LanguageModel("Bulgarian", "bg"));
        languages.add(new LanguageModel("Catalan", "ca"));
        languages.add(new LanguageModel("Chinese", "zh"));
        languages.add(new LanguageModel("Croatian", "hr"));
        languages.add(new LanguageModel("Czech", "cs"));
        languages.add(new LanguageModel("Danish", "da"));
        languages.add(new LanguageModel("Dutch", "nl"));
        languages.add(new LanguageModel("Esperanto", "eo"));
        languages.add(new LanguageModel("Estonian", "et"));
        languages.add(new LanguageModel("Finnish", "fi"));
        languages.add(new LanguageModel("French", "fr"));
        languages.add(new LanguageModel("Galician", "gl"));
        languages.add(new LanguageModel("Georgian", "ka"));
        languages.add(new LanguageModel("German", "de"));
        languages.add(new LanguageModel("Greek", "el"));
        languages.add(new LanguageModel("Gujarati", "gu"));
        languages.add(new LanguageModel("Haitian Creole", "ht"));
        languages.add(new LanguageModel("Hebrew", "he"));
        languages.add(new LanguageModel("Hindi", "hi"));
        languages.add(new LanguageModel("Hungarian", "hu"));
        languages.add(new LanguageModel("Icelandic", "is"));
        languages.add(new LanguageModel("Indonesian", "id"));
        languages.add(new LanguageModel("Irish", "ga"));
        languages.add(new LanguageModel("Italian", "it"));
        languages.add(new LanguageModel("Japanese", "ja"));
        languages.add(new LanguageModel("Kannada", "kn"));
        languages.add(new LanguageModel("Korean", "ko"));
        languages.add(new LanguageModel("Latvian", "lv"));
        languages.add(new LanguageModel("Lithuanian", "lt"));
        languages.add(new LanguageModel("Macedonian", "mk"));
        languages.add(new LanguageModel("Malay", "ms"));
        languages.add(new LanguageModel("Maltese", "mt"));
        languages.add(new LanguageModel("Marathi", "mr"));
        languages.add(new LanguageModel("Norwegian", "no"));
        languages.add(new LanguageModel("Persian", "fa"));
        languages.add(new LanguageModel("Polish", "pl"));
        languages.add(new LanguageModel("Portuguese", "pt"));
        languages.add(new LanguageModel("Romanian", "ro"));
        languages.add(new LanguageModel("Russian", "ru"));
        languages.add(new LanguageModel("Slovak", "sk"));
        languages.add(new LanguageModel("Slovenian", "sl"));
        languages.add(new LanguageModel("Spanish", "es"));
        languages.add(new LanguageModel("Swahili", "sw"));
        languages.add(new LanguageModel("Swedish", "sv"));
        languages.add(new LanguageModel("Tagalog", "tl"));
        languages.add(new LanguageModel("Tamil", "ta"));
        languages.add(new LanguageModel("Telugu", "te"));
        languages.add(new LanguageModel("Thai", "th"));
        languages.add(new LanguageModel("Turkish", "tr"));
        languages.add(new LanguageModel("Ukrainian", "uk"));
        languages.add(new LanguageModel("Urdu", "ur"));
        languages.add(new LanguageModel("Vietnamese", "vi"));
        languages.add(new LanguageModel("Welsh", "cy"));

        ArrayAdapter<LanguageModel> arrayAdapter = new ArrayAdapter<>(LoginActivity.this, android.R.layout.simple_list_item_1, languages);
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(arrayAdapter);
    }

    private void saveLanguage(Context context, LanguageModel language) {
        SharedPreferences prefs =
                context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("language_name", language.name);
        editor.putString("language_code", language.code);
        editor.apply();
    }

    private void setupSharedPreferences() {
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener((v) -> {
            performLogin();
        });

        tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());

        tvSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }

    private void setupInputListeners() {
        // Clear errors when user starts typing
        etEmail.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                validateEmail();
            } else {
                emailLayout.setError(null);
            }
        });

        etPassword.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                validatePassword();
            } else {
                passwordLayout.setError(null);
            }
        });
    }

    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        if (!validateInputs(email, password)) {
            return;
        }
        progressDialog.show();
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else
                        Toast.makeText(LoginActivity.this, "Login Failed!", Toast.LENGTH_SHORT).show();
                    progressDialog.dismiss();
                });
    }

    private boolean validateInputs(String email, String password) {
        boolean isValid = true;

        if (!validateEmail()) isValid = false;
        if (!validatePassword()) isValid = false;

        return isValid;
    }

    private boolean validateEmail() {
        String email = etEmail.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            emailLayout.setError("Email is required");
            return false;
        } else if (!ValidationUtils.isValidEmail(email)) {
            emailLayout.setError("Please enter a valid email address");
            return false;
        } else {
            emailLayout.setError(null);
            return true;
        }
    }

    private boolean validatePassword() {
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(password)) {
            passwordLayout.setError("Password is required");
            return false;
        } else if (password.length() < 6) {
            passwordLayout.setError("Password must be at least 6 characters");
            return false;
        } else {
            passwordLayout.setError(null);
            return true;
        }
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            btnLogin.setEnabled(false);
            btnLogin.setText("LOGGING IN...");
            btnLogin.setIcon(null);

            // Scale animation
            btnLogin.animate()
                    .scaleX(0.98f)
                    .scaleY(0.98f)
                    .setDuration(150)
                    .start();
        } else {
            btnLogin.setEnabled(true);
            btnLogin.setText("LOGIN");
            btnLogin.setIconResource(R.drawable.ic_login);

            btnLogin.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(150)
                    .start();
        }
    }

    private void showLoginError() {
        Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();

        // Shake animation
        Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
        loginCard.startAnimation(shake);

        // Clear password field
        etPassword.setText("");
        etPassword.requestFocus();

        // Highlight password field
        passwordLayout.setBoxStrokeColor(getResources().getColor(R.color.overripe_red));
        new Handler().postDelayed(() -> {
            passwordLayout.setBoxStrokeColorStateList(null);
        }, 1000);
    }

    private String extractUserName(String email) {
        String namePart = email.split("@")[0];
        namePart = namePart.replace(".", " ");
        namePart = namePart.replace("_", " ");

        String[] words = namePart.split(" ");
        StringBuilder capitalized = new StringBuilder();
        for (String word : words) {
            if (word.length() > 0) {
                capitalized.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }
        return capitalized.toString().trim();
    }

    private void navigateToMainActivity() {
        loginCard.animate()
                .alpha(0f)
                .translationY(-100f)
                .setDuration(300)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {

                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                        finish();
                    }
                })
                .start();
    }

    private void showForgotPasswordDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Reset Password");
        builder.setMessage("Enter your email address to receive password reset instructions");

        final TextInputEditText input = new TextInputEditText(this);
        input.setHint("Email Address");
        input.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        builder.setView(input);

        builder.setPositiveButton("Send", (dialog, which) -> {
            String email = input.getText().toString().trim();
            if (ValidationUtils.isValidEmail(email)) {
                Toast.makeText(this, "Password reset instructions sent to " + email, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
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

        // Slide up animation for login card
        loginCard.setTranslationY(100f);
        loginCard.setAlpha(0f);
        loginCard.animate()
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
                Toast.makeText(LoginActivity.this, "SignIn Failed", Toast.LENGTH_SHORT).show();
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
                            user1.setUserId(user.getUid());
                            user1.setEmail(user.getEmail());
                            user1.setUserName(user.getDisplayName());
                            user1.setProfileUrl(user.getPhotoUrl().toString());
                            database.getReference().child("Users").child(user.getUid()).setValue(user1);
                            Toast.makeText(LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        }
                    } else
                        Toast.makeText(LoginActivity.this, task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    progressDialog.dismiss();
                });
    }

    @Override
    public void onResume() {
        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null)
            finish();
        super.onResume();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}