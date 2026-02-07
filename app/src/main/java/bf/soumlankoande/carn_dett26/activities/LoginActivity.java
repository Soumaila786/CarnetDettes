package bf.soumlankoande.carn_dett26.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.utils.*;
import bf.soumlankoande.carn_dett26.models.utilisateur.*;
import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import bf.soumlankoande.carn_dett26.network.utilisateurs.ApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegister;
    ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        progress = findViewById(R.id.progress);

        btnLogin.setOnClickListener(v -> loginUser());
        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );
    }

    private void loginUser() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email et mot de passe requis", Toast.LENGTH_SHORT).show();
            return;
        }

        progress.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        ApiService apiService = ApiConfig.getApiService();
        AuthRequest request = new AuthRequest(email, password);

        apiService.signIn(request,ApiConfig.API_KEY).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {

                progress.setVisibility(View.GONE);
                btnLogin.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse auth = response.body();
                    String accessToken = auth.access_token;
                    String userId = auth.user.id;
                    String email = auth.user.email;
                    Toast.makeText(LoginActivity.this,
                            "Connexion réussie",
                            Toast.LENGTH_SHORT).show();

                    AuthManager.saveSession(
                            LoginActivity.this,
                            accessToken,
                            userId,
                            email
                    );

                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    overridePendingTransition(0, 0);
                    finish();

                } else {
                    Toast.makeText(LoginActivity.this,
                            "Email ou mot de passe incorrect",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                progress.setVisibility(View.GONE);
                btnLogin.setEnabled(true);
                Toast.makeText(LoginActivity.this,
                        "Erreur réseau : " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
