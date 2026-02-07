package bf.soumlankoande.carn_dett26.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import bf.soumlankoande.carn_dett26.fragments.DetteFragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import bf.soumlankoande.carn_dett26.utils.*;
import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.fragments.*;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;
    private Toolbar toolbar;
    private ActionBarDrawerToggle toggle;
    TextView tvNbClients;

    @SuppressLint({"MissingInflatedId", "NonConstantResourceId"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Liaisons vues
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        toolbar = findViewById(R.id.toolbar);


        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("");
        }
        toolbar.setTitleTextColor(getResources().getColor(android.R.color.white));

        // Drawer toggle
        toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.open, R.string.close
        );
        // Changer la couleur de l'icône
        toggle.getDrawerArrowDrawable().setColor(getResources().getColor(android.R.color.white));
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // EMAIL UTILISATEUR CONNECTÉ
        View headerView = navigationView.getHeaderView(0);
        TextView tvEmail = headerView.findViewById(R.id.tvEmail);

        String email = AuthManager.getEmail(MainActivity.this);
        tvEmail.setText(email);


        if (PreferenceManager.isDarkMode(this)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        // Charger fragment Accueil par défaut
        loadFragment(new AccueilFragment());


        // Listener BottomNavigation
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_accueil) {
                selectedFragment = new AccueilFragment();
            } else if (id == R.id.nav_dettes) {
                selectedFragment = new DetteFragment();
            } else if (id == R.id.nav_clients) {
                selectedFragment = new ClientFragment();
            } else if (id == R.id.nav_historique) {
                selectedFragment = new HistoriqueFragment();
            }
            if (selectedFragment != null) loadFragment(selectedFragment);
            return true;
        });

        // Listener Navigation Drawer
        navigationView.setNavigationItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_accueil) {
                selectedFragment = new AccueilFragment();
            }  else if (id == R.id.nav_paiement) {
                selectedFragment = new PaiementFragment();
            } else if (id == R.id.nav_parametres) {
                selectedFragment = new ParametreFragment();
            } else if (id == R.id.nav_produits) {
                selectedFragment = new ProduitFragment();
            } else if (id == R.id.nav_deconnexion) {
                logout();
            }

            if (selectedFragment != null) loadFragment(selectedFragment);
            drawerLayout.closeDrawers();
            return true;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void logout() {
        // 1. Supprimer les données de session
        AuthManager.clear(MainActivity.this);
        // 2. Retour à l’écran de login
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        // 3. Fermer MainActivity
        finish();
    }


}