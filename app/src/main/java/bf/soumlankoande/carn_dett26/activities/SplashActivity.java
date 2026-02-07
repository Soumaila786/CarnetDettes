package bf.soumlankoande.carn_dett26.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.utils.AuthManager;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 2000; // 2 secondes

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        // On laisse le splash s'afficher SPLASH_DURATION millisecondes
        new Handler().postDelayed(() -> {

            String token = AuthManager.getToken(this);

            if (token != null && !token.isEmpty()) {
                // Déjà connecté → passer à MainActivity
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                // Pas de token → afficher erreur puis LoginActivity
                Toast.makeText(this, "Erreur de connexion", Toast.LENGTH_LONG).show();
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }

            finish();

        }, SPLASH_DURATION);
    }
}
