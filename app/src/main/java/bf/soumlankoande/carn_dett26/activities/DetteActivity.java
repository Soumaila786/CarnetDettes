package bf.soumlankoande.carn_dett26.activities;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.adapters.ProduitSelectionneAdapter;
import bf.soumlankoande.carn_dett26.models.Historique;
import bf.soumlankoande.carn_dett26.models.Produit;
import bf.soumlankoande.carn_dett26.models.dette.Dette;
import bf.soumlankoande.carn_dett26.models.Client;
import bf.soumlankoande.carn_dett26.models.dette.DetteProduit;
import bf.soumlankoande.carn_dett26.network.clients.ClientApi;
import bf.soumlankoande.carn_dett26.network.clients.ClientRequest;
import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import bf.soumlankoande.carn_dett26.network.dettes.*;

import bf.soumlankoande.carn_dett26.network.historiques.HistoriqueApi;
import bf.soumlankoande.carn_dett26.network.historiques.HistoriqueRequest;
import bf.soumlankoande.carn_dett26.network.produits.ProduitApi;
import bf.soumlankoande.carn_dett26.network.produits.ProduitRequest;
import bf.soumlankoande.carn_dett26.utils.AuthManager;

import com.google.android.material.appbar.MaterialToolbar;

import java.text.SimpleDateFormat;
import java.util.*;

import retrofit2.*;

public class DetteActivity extends AppCompatActivity {

    private Spinner spinnerClients, spinnerProduits;
    private EditText edtQuantite;
    private TextView txtMontantTotal;
    private ImageView btnBack;

    private Button btnAddProduit, btnSaveDette,btnAddNewProduit, btnAddClient;
    private RecyclerView rvProduits;
    private ProduitApi produitApi;
    private HistoriqueApi historiqueApi;



    private final List<Client> clientsList = new ArrayList<>();
    private final List<Produit> produitsList = new ArrayList<>();
    private final List<ProduitSelectionneAdapter.ProduitSelectionne> produitsSelectionnes = new ArrayList<>();

    private ProduitSelectionneAdapter produitsAdapter;

    private DetteApi detteApi;
    private DetteProduitApi detteProduitApi;
    private ClientApi clientApi;
    private String token, userId;

    private double montantTotal = 0;

    // -------------------- INTERFACE --------------------
    public interface OnDetteAddedListener {
        void onDetteAdded();
    }


    // -------------------- VIEWS --------------------
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dette);

        // 🔙 Bouton retour (ImageView)
        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        initViews();

        rvProduits.setLayoutManager(new LinearLayoutManager(getApplicationContext()));

        produitsAdapter = new ProduitSelectionneAdapter(produitsSelectionnes, position -> {
            ProduitSelectionneAdapter.ProduitSelectionne ps = produitsSelectionnes.get(position);
            montantTotal -= ps.montantLigne;
            produitsSelectionnes.remove(position);
            produitsAdapter.notifyDataSetChanged();
            txtMontantTotal.setText("Montant total : " + montantTotal);
        });
        rvProduits.setAdapter(produitsAdapter);

        userId = AuthManager.getUserId(getApplicationContext());
        token = AuthManager.getToken(getApplicationContext());

        clientApi = ApiConfig.createService(ClientApi.class);
        detteApi = ApiConfig.createService(DetteApi.class);
        historiqueApi = ApiConfig.createService(HistoriqueApi.class);
        detteProduitApi = ApiConfig.createService(DetteProduitApi.class);
        produitApi = ApiConfig.createService(ProduitApi.class);

        loadClients();
        loadProduits();

        btnAddProduit.setOnClickListener(v -> addProduit());
        btnSaveDette.setOnClickListener(v -> saveDette());
        btnAddClient.setOnClickListener(v -> showAddClientDialog());
        btnAddNewProduit.setOnClickListener(v -> showAddProduitDialog());
    }


    private void initViews() {
        spinnerClients = findViewById(R.id.spinnerClients);
        spinnerProduits = findViewById(R.id.spinnerProduits);
        edtQuantite = findViewById(R.id.edtQuantite);
        txtMontantTotal = findViewById(R.id.txtMontantTotal);
        btnAddProduit = findViewById(R.id.btnAddProduit);
        btnAddNewProduit = findViewById(R.id.btnAddNewPoduit);
        btnSaveDette = findViewById(R.id.btnSaveDette);
        rvProduits = findViewById(R.id.rvProduitsSelectionnes);
        btnAddClient = findViewById(R.id.btnAddClient);


    }
    // ================= CLIENTS =================
    private void loadClients() {
        clientApi.getAllClients("Bearer " + token).enqueue(new Callback<List<Client>>() {
            @Override
            public void onResponse(Call<List<Client>> call, Response<List<Client>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    clientsList.clear();
                    clientsList.addAll(response.body());
                    // Créer une liste de noms uniquement
                    List<String> nomsClients = new ArrayList<>();
                    for (Client c : clientsList) {
                        nomsClients.add(c.getNom());
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            DetteActivity.this,
                            android.R.layout.simple_spinner_item,
                            nomsClients
                    );
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerClients.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<List<Client>> call, Throwable t) {
                Toast.makeText(DetteActivity.this, "Erreur clients", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ================= PRODUITS =================
    private void loadProduits() {
        ApiConfig.createService(ProduitApi.class)
                .getAllProduits("Bearer " + token)
                .enqueue(new Callback<List<Produit>>() {
                    @Override
                    public void onResponse(Call<List<Produit>> call, Response<List<Produit>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            produitsList.clear();
                            produitsList.addAll(response.body());

                            List<String> nomsProduits = new ArrayList<>();
                            for (Produit p : produitsList) {
                                nomsProduits.add(p.getNom());
                            }

                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    DetteActivity.this,
                                    android.R.layout.simple_spinner_item,
                                    nomsProduits
                            );
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerProduits.setAdapter(adapter);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Produit>> call, Throwable t) {
                        Toast.makeText(DetteActivity.this, "Erreur produits", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ================= AJOUT PRODUIT =================
    private void addProduit() {
        int pos = spinnerProduits.getSelectedItemPosition();
        if (pos < 0) return;

        String qtStr = edtQuantite.getText().toString();
        if (qtStr.isEmpty()) {
            Toast.makeText(DetteActivity.this, "Quantité invalide", Toast.LENGTH_SHORT).show();
            return;
        }

        int qte = Integer.parseInt(qtStr);
        Produit p = produitsList.get(pos);
        double total = p.getPrix_unitaire() * qte;

        produitsSelectionnes.add(new ProduitSelectionneAdapter.ProduitSelectionne(p, qte, total));
        produitsAdapter.notifyDataSetChanged();

        montantTotal += total;
        txtMontantTotal.setText("Montant total : " + montantTotal);
        edtQuantite.setText("");
    }

    // ================= ENREGISTRER DETTE =================
    private void saveDette() {
        int clientPos = spinnerClients.getSelectedItemPosition();
        if (clientPos < 0 || produitsSelectionnes.isEmpty()) {
            Toast.makeText(DetteActivity.this, "Client ou produits manquants", Toast.LENGTH_SHORT).show();
            return;
        }

        String dateJour = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
        Client client = clientsList.get(clientPos);
        DetteRequest detteRequest = new DetteRequest();
        detteRequest.setClient_id(client.getId());
        detteRequest.setUser_id(userId);
        detteRequest.setMontant(montantTotal);
        detteRequest.setSolde(montantTotal);
        detteRequest.setDate_dette(dateJour);

        detteApi.addDette("Bearer " + token, ApiConfig.API_KEY, detteRequest).enqueue(new Callback<List<Dette>>() {
            @Override
            public void onResponse(Call<List<Dette>> call, Response<List<Dette>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    Dette newDette = response.body().get(0);
                    saveDetteProduits(newDette.getId());
                    enregistrerHistorique(montantTotal);
                }
            }

            @Override
            public void onFailure(Call<List<Dette>> call, Throwable t) {
                Toast.makeText(DetteActivity.this, "Erreur API dette: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveDetteProduits(String detteId) {
        for (ProduitSelectionneAdapter.ProduitSelectionne ps : produitsSelectionnes) {
            DetteProduitRequest detteProduitRequest = new DetteProduitRequest();
            detteProduitRequest.setUser_id(userId);
            detteProduitRequest.setDette_id(detteId);
            detteProduitRequest.setProduit_id(ps.produit.getId());
            detteProduitRequest.setQuantite(ps.quantite);
            detteProduitRequest.setPrix_unitaire(ps.produit.getPrix_unitaire());
            detteProduitRequest.setMontant_ligne(ps.montantLigne);
            detteProduitApi.addDetteProduit("Bearer " + token, ApiConfig.API_KEY, detteProduitRequest)
                    .enqueue(new Callback<List<DetteProduit>>() {
                        @Override
                        public void onResponse(Call<List<DetteProduit>> call, Response<List<DetteProduit>> response) {
                            // Rien à faire pour chaque produit
                        }
                        @Override
                        public void onFailure(Call<List<DetteProduit>> call, Throwable t) {
                            Toast.makeText(DetteActivity.this, "Erreur produit: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        }
        Toast.makeText(DetteActivity.this, "Dette enregistrée", Toast.LENGTH_SHORT).show();
        // Notifier le fragment parent
        setResult(Activity.RESULT_OK);
        finish();

    }

    private void showAddClientDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(DetteActivity.this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_client, null);
        builder.setView(view);

        EditText etNom = view.findViewById(R.id.etNom);
        EditText etTel = view.findViewById(R.id.etTel);
        EditText etAdresse = view.findViewById(R.id.etAdresse);
        Button btnAjouter = view.findViewById(R.id.btnSave);
        Button btnAnnuler = view.findViewById(R.id.btnCancel);

        AlertDialog dialog = builder.create();
        dialog.show();

        btnAnnuler.setOnClickListener(v -> dialog.dismiss());

        btnAjouter.setOnClickListener(v -> {
            String nom = etNom.getText().toString().trim();
            String tel = etTel.getText().toString().trim();
            String adresse = etAdresse.getText().toString().trim();

            if (nom.isEmpty() || tel.isEmpty()) {
                Toast.makeText(DetteActivity.this, "Nom et téléphone obligatoires", Toast.LENGTH_SHORT).show();
                return;
            }

            ClientRequest clientRequest = new ClientRequest(userId, nom, tel, adresse);

            clientApi.createClient("Bearer " + token, clientRequest)
                    .enqueue(new Callback<List<Client>>() {
                        @Override
                        public void onResponse(Call<List<Client>> call, Response<List<Client>> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                Toast.makeText(DetteActivity.this, "Client ajouté", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                // Rafraîchir la liste du spinner
                                clientsList.clear();
                                clientsList.addAll(response.body());
                                ArrayAdapter<Client> adapter = new ArrayAdapter<>(
                                        DetteActivity.this,
                                        android.R.layout.simple_spinner_item,
                                        clientsList
                                );
                                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                spinnerClients.setAdapter(adapter);
                            } else {
                                Toast.makeText(DetteActivity.this, "Erreur ajout client", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<List<Client>> call, Throwable t) {
                            Toast.makeText(DetteActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    private void showAddProduitDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(DetteActivity.this);
        View view = getLayoutInflater().inflate(R.layout.dialog_add_produit, null);
        builder.setView(view);

        EditText etNom = view.findViewById(R.id.etNom);
        EditText etPU = view.findViewById(R.id.etPU);
        Button btnAjouter = view.findViewById(R.id.btnSave);
        Button btnAnnuler = view.findViewById(R.id.btnCancel);

        btnAjouter.setText("Ajouter");

        AlertDialog dialog = builder.create();
        dialog.show();

        btnAnnuler.setOnClickListener(v -> dialog.dismiss());

        btnAjouter.setOnClickListener(v -> {
            String nom = etNom.getText().toString().trim();
            String puStr = etPU.getText().toString().trim();

            if (nom.isEmpty() || puStr.isEmpty()) {
                Toast.makeText(DetteActivity.this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            double prixUnitaire;
            try {
                prixUnitaire = Double.parseDouble(puStr);
            } catch (NumberFormatException e) {
                Toast.makeText(DetteActivity.this, "Prix invalide", Toast.LENGTH_SHORT).show();
                return;
            }

            ProduitRequest produitRequest = new ProduitRequest(userId, nom, prixUnitaire);
            produitApi.createProduit("Bearer " + token, produitRequest).enqueue(new Callback<List<Produit>>() {
                @Override
                public void onResponse(Call<List<Produit>> call, Response<List<Produit>> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(DetteActivity.this, "Produit ajouté", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadProduits();
                    } else {
                        try {
                            String error = response.errorBody().string();
                            Toast.makeText(DetteActivity.this, error, Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            Toast.makeText(DetteActivity.this, "Erreur inconnue", Toast.LENGTH_SHORT).show();
                        }
                    }
                }

                @Override
                public void onFailure(Call<List<Produit>> call, Throwable t) {
                    Toast.makeText(DetteActivity.this, "Erreur connexion réseau", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void enregistrerHistorique(double montantTotal) {
        HistoriqueRequest h = new HistoriqueRequest();
        h.setUser_id(userId);
        h.setAction("Dette");
        h.setDescription("Dette de " + montantTotal+" fcfa");
        h.setDate(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));

        historiqueApi.createHistorique("Bearer " + token, ApiConfig.API_KEY, h).enqueue(new Callback<List<Historique>>() {
            @Override public void onResponse(Call<List<Historique>> call, Response<List<Historique>> response) {
            }
            @Override public void onFailure(Call<List<Historique>> call, Throwable t) {}
        });
    }
}
