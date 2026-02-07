package bf.soumlankoande.carn_dett26.activities;

import static java.security.AccessController.getContext;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.adapters.DetteProduitAdapter;
import bf.soumlankoande.carn_dett26.models.Client;
import bf.soumlankoande.carn_dett26.models.Produit;
import bf.soumlankoande.carn_dett26.models.dette.Dette;
import bf.soumlankoande.carn_dett26.models.dette.DetteProduit;
import bf.soumlankoande.carn_dett26.network.clients.ClientApi;
import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import bf.soumlankoande.carn_dett26.network.dettes.DetteApi;
import bf.soumlankoande.carn_dett26.network.dettes.DetteProduitApi;
import bf.soumlankoande.carn_dett26.network.produits.ProduitApi;
import bf.soumlankoande.carn_dett26.utils.AuthManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailsDetteActivity extends AppCompatActivity {

    private String detteId;
    private String token , date;

    private RecyclerView recyclerViewProduits;
    private ProgressBar progressBarProduits;

    private TextView txtNomClient, txtTelephone, txtAdresse, txtMontant, txtSolde, txtDate;

    private DetteProduitAdapter produitAdapter;
    private List<DetteProduit> produitList = new ArrayList<>();

    private DetteApi detteApi;
    private DetteProduitApi detteProduitApi;
    private ProduitApi produitApi;
    private ClientApi clientApi;
    private double mnt, solde;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details_dette);

        token = AuthManager.getToken(getApplicationContext());
        verifyExpirToken(token);

        setupToolbar();
        initViews();
        setupRecyclerView();
        initApis();

        chargerData();
    }

    // ----- TOOLBAR
    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
            toolbar.setNavigationOnClickListener(v -> finish());
        }
    }

    // ----- INITIALISATION DES VUES
    private void initViews() {
        txtNomClient = findViewById(R.id.txtNomClient);
        txtTelephone = findViewById(R.id.txtTelephone);
        txtAdresse = findViewById(R.id.txtAdresse);
        txtMontant = findViewById(R.id.txtMontant);
        txtSolde = findViewById(R.id.txtSolde);
        txtDate = findViewById(R.id.txtDate);

        recyclerViewProduits = findViewById(R.id.recyclerViewProduits);
        progressBarProduits = findViewById(R.id.progressBarProduits);

        progressBarProduits.setVisibility(View.VISIBLE);
        recyclerViewProduits.setVisibility(View.GONE);

        detteId = getIntent().getStringExtra("DETTE_ID");
        token = AuthManager.getToken(this);
    }

    // ----- CONFIGURATION RECYCLER VIEW
    private void setupRecyclerView() {
        produitAdapter = new DetteProduitAdapter(this, produitList);
        recyclerViewProduits.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewProduits.setAdapter(produitAdapter);
    }

    //----- intialisation des api
    private void initApis() {
        detteApi = ApiConfig.createService(DetteApi.class);
        detteProduitApi = ApiConfig.createService(DetteProduitApi.class);
        produitApi = ApiConfig.createService(ProduitApi.class);
        clientApi = ApiConfig.createService(ClientApi.class);
    }

    // Chargement des donnes
    private void chargerData() {
        recupererDetteInitiale();
        recupererDetteProduit();
    }

    //----- RECUPERATION DETTE
    private void recupererDetteInitiale() {
        detteApi.getDetteById("Bearer " + token, ApiConfig.API_KEY, "eq." + detteId)
                .enqueue(new Callback<List<Dette>>() {
                    @Override
                    public void onResponse(Call<List<Dette>> call, Response<List<Dette>> response) {
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            Dette dette = response.body().get(0);
                            solde = dette.getSolde();
                            mnt = dette.getMontant();
                            date = dette.getDate_dette();
                            recupererClient(dette.getClient_id());
                        } else {
                            handleTokenExpiration(response);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Dette>> call, Throwable t) {
                        Toast.makeText(DetailsDetteActivity.this,
                                "Erreur récupération dette", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    //----- RECUPERATION CLIENT
    private void recupererClient(String clientId) {
        clientApi.getClientById("Bearer " + token, ApiConfig.API_KEY, "eq." + clientId, "*")
                .enqueue(new Callback<List<Client>>() {
                    @Override
                    public void onResponse(Call<List<Client>> call, Response<List<Client>> response) {
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            afficherClient(response.body().get(0));
                        } else {
                            handleTokenExpiration(response);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Client>> call, Throwable t) {
                        Log.e("DetailsDette", "Erreur récupération client", t);
                    }
                });
    }

    // ----- AFFICHAGE CLIENT
    private void afficherClient(Client c) {
        txtNomClient.setText(c.getNom() != null ? c.getNom() : "");
        txtTelephone.setText(c.getTelephone() != null ? c.getTelephone() : "");
        txtAdresse.setText(c.getAdresse() != null ? c.getAdresse() : "");
        txtMontant.setText(String.valueOf(mnt));
        txtSolde.setText(String.valueOf(solde));
        txtDate.setText(date != null ? date : "");
    }

    // ----- RECUPERATION PRODUITS
    private void recupererDetteProduit() {
        progressBarProduits.setVisibility(View.VISIBLE);
        recyclerViewProduits.setVisibility(View.GONE);

        detteProduitApi.getProduitsByDette("Bearer " + token, ApiConfig.API_KEY, "eq." + detteId)
                .enqueue(new Callback<List<DetteProduit>>() {
                    @Override
                    public void onResponse(Call<List<DetteProduit>> call, Response<List<DetteProduit>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            produitList.clear();
                            produitList.addAll(response.body());
                            produitAdapter.notifyDataSetChanged();

                            // Récupérer le nom des produits
                            for (DetteProduit dp : produitList) {
                                recupererNomProduit(dp);
                            }
                        } else {
                            handleTokenExpiration(response);
                        }

                        progressBarProduits.setVisibility(View.GONE);
                        recyclerViewProduits.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onFailure(Call<List<DetteProduit>> call, Throwable t) {
                        Log.e("DetailsDette", "Erreur récupération produits", t);
                        Toast.makeText(DetailsDetteActivity.this,
                                "Erreur récupération produits", Toast.LENGTH_SHORT).show();
                        progressBarProduits.setVisibility(View.GONE);
                    }
                });
    }

    /// ---- RECUPERATION NOM PRODUIT
    private void recupererNomProduit(DetteProduit dp) {
        if (dp.getProduit_id() == null || dp.getProduit_id().isEmpty()) {
            dp.setProduitName("Produit inconnu");
            produitAdapter.notifyDataSetChanged();
            return;
        }

        produitApi.getProduitById("Bearer " + token, ApiConfig.API_KEY, "eq." + dp.getProduit_id())
                .enqueue(new Callback<List<Produit>>() {
                    @Override
                    public void onResponse(Call<List<Produit>> call, Response<List<Produit>> response) {
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            dp.setProduitName(response.body().get(0).getNom());
                        } else {
                            dp.setProduitName("Produit inconnu");
                        }
                        produitAdapter.notifyDataSetChanged();
                        handleTokenExpiration(response);
                    }

                    @Override
                    public void onFailure(Call<List<Produit>> call, Throwable t) {
                        dp.setProduitName("Produit inconnu");
                        produitAdapter.notifyDataSetChanged();
                    }
                });
    }

    private void handleTokenExpiration(Response<?> response) {
        if (response.code() == 401) { // 401 = Unauthorized, token expiré
            Toast.makeText(getApplicationContext(), "Session expirée. Veuillez vous reconnecter.", Toast.LENGTH_SHORT).show();
            AuthManager.clearToken(getApplicationContext()); // optionnel : vider le token stocké
            Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
    }

    private void verifyExpirToken(String token) {
        if (token == null || token.isEmpty()) {
            Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
    }
}
