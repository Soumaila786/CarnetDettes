package bf.soumlankoande.carn_dett26.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.models.utilisateur.*;
import bf.soumlankoande.carn_dett26.utils.*;
import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import bf.soumlankoande.carn_dett26.network.utilisateurs.ApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    EditText etNom, etEmail, etPassword, etConfirm;
    Button btnRegister;
    TextView tvLogin;
    ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        etNom = findViewById(R.id.etNom);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
        progress = findViewById(R.id.progress);

        btnRegister.setOnClickListener(v -> registerUser());
        tvLogin.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class))
        );
    }

    private void registerUser() {
        String nom = etNom.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();

        if (nom.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "Tous les champs sont obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirm)) {
            Toast.makeText(this, "Les mots de passe ne correspondent pas", Toast.LENGTH_SHORT).show();
            return;
        }
        progress.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        ApiService apiService = ApiConfig.getApiService();
        AuthRequest request = new AuthRequest(email, password);

        // Signup Supabase
        apiService.signUp(request,ApiConfig.API_KEY).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    AuthResponse auth = response.body();
                    // Variables pour la session utilisateur une fois connecté plus besoin de se connecter a chaque fois
                    String accessToken = auth.access_token;
                    String userId = auth.user.id;
                    String email = auth.user.email;

                    Utilisateur u = new Utilisateur();
                    u.setId(auth.user.id);
                    u.setNom(nom);
                    u.setEmail(email);

                    // Insert table utilisateurs
                    apiService.createUser(
                            u,
                            "Bearer " + auth.access_token,
                            ApiConfig.API_KEY
                    ).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> res) {
                            progress.setVisibility(View.GONE);
                            btnRegister.setEnabled(true);

                            if (res.isSuccessful()) {
                                Toast.makeText(RegisterActivity.this,
                                        "Compte créé avec succès", Toast.LENGTH_SHORT).show();
                                AuthManager.saveSession(
                                        RegisterActivity.this,
                                        accessToken,
                                        userId,
                                        email
                                );
                                startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                                overridePendingTransition(0, 0);
                                finish();
                            } else {
                                Toast.makeText(RegisterActivity.this,
                                        "Erreur insertion utilisateur", Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            progress.setVisibility(View.GONE);
                            btnRegister.setEnabled(true);
                            Toast.makeText(RegisterActivity.this,
                                    "Erreur réseau : " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });

                } else {
                    progress.setVisibility(View.GONE);
                    btnRegister.setEnabled(true);
                    Toast.makeText(RegisterActivity.this,
                            "Erreur création compte",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                progress.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                Toast.makeText(RegisterActivity.this,
                        "Erreur réseau : " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
