package bf.soumlankoande.carn_dett26.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import bf.soumlankoande.carn_dett26.activities.LoginActivity;
import bf.soumlankoande.carn_dett26.utils.*;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.adapters.ProduitAdapter;
import bf.soumlankoande.carn_dett26.models.Produit;
import bf.soumlankoande.carn_dett26.network.produits.*;
import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import retrofit2.*;

public class ProduitFragment extends Fragment {

    private RecyclerView rvProduits;
    private ProduitApi produitApi;
    private FloatingActionButton fabAddProduit;
    private String userId, token;
    private List<Produit> produitList = new ArrayList<>();
    private ProduitAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_produit, container, false);
        rvProduits = view.findViewById(R.id.rvListesProduits);
        fabAddProduit = view.findViewById(R.id.fabAddProduit);
        produitApi = ApiConfig.createService(ProduitApi.class);
        userId = AuthManager.getUserId(getContext());
        token = AuthManager.getToken(getContext());
        // Vérification avant d’appeler l’API
        if(userId == null || token == null) {
            Toast.makeText(getContext(), "Vous devez être connecté", Toast.LENGTH_SHORT).show();
            return view; // arrête ici
        }
        // RecyclerView
        rvProduits.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ProduitAdapter(produitList);
        rvProduits.setAdapter(adapter);
        // Gérer actions Adapter
        adapter.setListener(new ProduitAdapter.ProduitActionListener() {
            @Override
            public void onEditProduit(Produit produit) {
                openDialogEdit(produit);
            }
            @Override
            public void onDeleteProduit(Produit produit) {
                confirmDelete(produit);
            }
        });
        // Charger clients
        loadProduits();
        // Ajouter client
        fabAddProduit.setOnClickListener(v -> openDialogAdd());
        return view;
    }

    // Charger produits
    private void loadProduits() {
        produitApi.getAllProduits("Bearer " + token).enqueue(new Callback<List<Produit>>() {
            @Override
            public void onResponse(Call<List<Produit>> call, Response<List<Produit>> response) {
                if(response.isSuccessful() && response.body() != null) {
                    produitList.clear();
                    produitList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                }else {handleTokenExpiration(response);}
            }

            @Override
            public void onFailure(Call<List<Produit>> call, Throwable t) {
                Toast.makeText(getContext(), "Erreur chargement produits", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Ajouter produit
    private void openDialogAdd() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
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
                Toast.makeText(getContext(), "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            double prixUnitaire;
            try {
                prixUnitaire = Double.parseDouble(puStr);
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Prix invalide", Toast.LENGTH_SHORT).show();
                return;
            }

            ProduitRequest produitRequest = new ProduitRequest(userId, nom,prixUnitaire);
            produitApi.createProduit("Bearer " + token, produitRequest).enqueue(new Callback<List<Produit>>() {
                @Override
                public void onResponse(Call<List<Produit>> call, Response<List<Produit>> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(), "Produit ajouté", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadProduits();
                    }else {handleTokenExpiration(response);}

                }

                @Override
                public void onFailure(Call<List<Produit>> call, Throwable t) {
                    Toast.makeText(getContext(), "Erreur connexion réseau", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }


    // Modifier client
    private void openDialogEdit(Produit produit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_add_produit, null);
        builder.setView(view);

        EditText etNom = view.findViewById(R.id.etNom);
        EditText etPU = view.findViewById(R.id.etPU);
        Button btnAjouter = view.findViewById(R.id.btnSave);
        Button btnAnnuler = view.findViewById(R.id.btnCancel);

        // Pré-remplissage
        etNom.setText(produit.getNom());
        etPU.setText(String.valueOf(produit.getPrix_unitaire()));
        btnAjouter.setText("Modifier");

        AlertDialog dialog = builder.create();
        dialog.show();

        btnAnnuler.setOnClickListener(v -> dialog.dismiss());

        btnAjouter.setOnClickListener(v -> {
            String nom = etNom.getText().toString().trim();
            String puStr = etPU.getText().toString().trim();

            if (nom.isEmpty() || puStr.isEmpty()) {
                Toast.makeText(getContext(), "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            double prixUnitaire;
            try {
                prixUnitaire = Double.parseDouble(puStr);
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Prix invalide", Toast.LENGTH_SHORT).show();
                return;
            }

            produit.setNom(nom);
            produit.setPrix_unitaire(prixUnitaire);

            produitApi.updateProduit("Bearer " + token,"eq." + produit.getId(), produit).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(), "Produit modifié", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadProduits();
                    } else { handleTokenExpiration(response); }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(getContext(), "Erreur réseau", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }


    // Supprimer client
    private void confirmDelete(Produit produit) {
        new AlertDialog.Builder(getContext())
                .setTitle("Supprimer")
                .setMessage("Voulez-vous supprimer ce produit ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    produitApi.deleteProduit("Bearer " + token,"eq." + produit.getId()).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if(response.isSuccessful()) {
                                Toast.makeText(getContext(), "Produit supprimé", Toast.LENGTH_SHORT).show();
                                loadProduits();
                            }else{ handleTokenExpiration(response);}
                        }
                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(getContext(), "Erreur réseau", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Non", null)
                .show();
    }

    private void handleTokenExpiration(Response<?> response) {
        if (response.code() == 401) { // 401 = Unauthorized, token expiré
            Toast.makeText(getContext(), "Session expirée. Veuillez vous reconnecter.", Toast.LENGTH_SHORT).show();
            AuthManager.clearToken(getContext()); // optionnel : vider le token stocké
            Intent intent = new Intent(getContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
    }

    private void verifyExpirToken(String token) {
        if (token == null || token.isEmpty()) {
            Intent intent = new Intent(getContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
    }
}
