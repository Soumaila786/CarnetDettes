package bf.soumlankoande.carn_dett26.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.app.Activity;

import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import androidx.activity.result.ActivityResultLauncher;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.activities.*;
import bf.soumlankoande.carn_dett26.adapters.DetteAdapter;
import bf.soumlankoande.carn_dett26.models.dette.Dette;
import bf.soumlankoande.carn_dett26.models.Client;
import bf.soumlankoande.carn_dett26.models.Produit;
import bf.soumlankoande.carn_dett26.models.dette.DetteProduit;
import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import bf.soumlankoande.carn_dett26.network.dettes.DetteApi;
import bf.soumlankoande.carn_dett26.network.clients.ClientApi;
import bf.soumlankoande.carn_dett26.network.produits.ProduitApi;
import bf.soumlankoande.carn_dett26.utils.AuthManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetteFragment extends Fragment {
    private static final int REQUEST_ADD_DETTE = 1001;
    private RecyclerView rvDettes;
    private EditText etSearch;
    private Button btnSearch;
    private FloatingActionButton fabAddDette;
    private String userId, token;

    private DetteAdapter adapter;
    private List<Dette> dettesList = new ArrayList<>();
    private List<Client> clientsList = new ArrayList<>();
    private List<Produit> produitsList = new ArrayList<>();
    private List<DetteProduit> tousLesDetteProduitsList = new ArrayList<>();

    private DetteApi detteApi;
    private ClientApi clientApi;
    private ProduitApi produitApi;
    private String nom;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,@Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dette, container, false);

        rvDettes = view.findViewById(R.id.rvListesDettes);
        etSearch = view.findViewById(R.id.edtSearchDette);
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {  }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                fetchDettes(query);
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {  }
        });

        fabAddDette = view.findViewById(R.id.fabAddDette);

        userId = AuthManager.getUserId(getContext());
        token = AuthManager.getToken(getContext());
        verifyExpirToken(token);

        rvDettes.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialiser API
        detteApi = ApiConfig.createService(DetteApi.class);
        clientApi = ApiConfig.createService(ClientApi.class);
        produitApi = ApiConfig.createService(ProduitApi.class);

        // Charger les dettes
        fetchDettes("");

        // Ajouter dette via BottomSheet
        fabAddDette.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), DetteActivity.class);
            addDetteLauncher.launch(intent);
        });


        return view;
    }

    // RAFRAÎCHISSEMENT AUTO
    private ActivityResultLauncher<Intent> addDetteLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),result -> {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            fetchDettes(""); // rafraîchissement automatique
                        }
                    }
            );

    private ActivityResultLauncher<Intent> paiementLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            // rafraîchissement après paiement
                            fetchDettes("");
                        }
                    }
            );


    // FETCH DETTES
    private void fetchDettes(String query) {
        clientApi.getAllClients("Bearer " + token).enqueue(new Callback<List<Client>>() {
            @Override
            public void onResponse(Call<List<Client>> call, Response<List<Client>> responseClients) {
                if (responseClients.isSuccessful() && responseClients.body() != null) {
                    clientsList.clear();
                    clientsList.addAll(responseClients.body());
                    detteApi.getDettes("Bearer " + token, ApiConfig.API_KEY).enqueue(new Callback<List<Dette>>() {
                                @Override
                                public void onResponse(Call<List<Dette>> call, Response<List<Dette>> response) {
                                    if (response.isSuccessful() && response.body() != null) {
                                        List<Dette> data = response.body();
                                        if (!TextUtils.isEmpty(query)) {
                                            Double montantRecherche = null;
                                            try {
                                                montantRecherche = Double.parseDouble(query);
                                            } catch (NumberFormatException e) { }

                                            List<Dette> filtered = new ArrayList<>();
                                            for (Dette d : data) {
                                                String nomClient = getClientNameById(d.getClient_id());
                                                boolean matchNom = nomClient.toLowerCase().contains(query.toLowerCase());
                                                boolean matchMontant = false;
                                                // Recherche par montant
                                                matchMontant = String.valueOf(d.getMontant()).contains(query);
                                                if (montantRecherche != null) {
                                                    matchMontant = d.getMontant() == montantRecherche;
                                                }
                                                if (matchNom || matchMontant) {  filtered.add(d); }
                                            }
                                            data = filtered;
                                        }

                                        adapter = new DetteAdapter(getContext(), data,clientsList,new DetteAdapter.OnItemClickListener() {
                                                    @Override
                                                    public void onViewClick(Dette dette) {
                                                        Intent i = new Intent(getContext(), DetailsDetteActivity.class);
                                                        i.putExtra("DETTE_ID", dette.getId());
                                                        startActivity(i);
                                                    }
                                                    @Override
                                                    public void onDeleteClick(Dette dette) {
                                                        confirmDeleteDette(dette);
                                                    }
                                                    @Override
                                                    public void onPayClick(Dette dette) {
                                                        Intent i = new Intent(getContext(), PaiementActivity.class);
                                                        i.putExtra("DETTE_ID", dette.getId());
                                                        paiementLauncher.launch(i);;
                                                    }
                                                }
                                        );
                                        rvDettes.setAdapter(adapter);
                                    }else {handleTokenExpiration(response);}
                                }

                                @Override
                                public void onFailure(Call<List<Dette>> call, Throwable t) {
                                    Toast.makeText(getContext(), "Erreur dettes", Toast.LENGTH_SHORT).show();
                                }
                            });
                }
            }

            @Override
            public void onFailure(Call<List<Client>> call, Throwable t) {
                Toast.makeText(getContext(), "Erreur clients", Toast.LENGTH_SHORT).show();
            }
        });
    }

    //GETNAMEBYID
    private String getClientNameById(String clientId) {
        for (Client c : clientsList) {
            if (c.getId().equals(clientId)) {
                return c.getNom();
            }
        }
        return "Inconnu"; // si pas trouvé
    }

    //SUPPRIMER DETTE
    private void confirmDeleteDette(Dette dette) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Supprimer la dette");
        builder.setMessage("Êtes-vous sûr de vouloir supprimer cette dette ?");
        builder.setPositiveButton("Supprimer", (dialog, which) -> deleteDette(dette));
        builder.setNegativeButton("Annuler", null);
        builder.show();
    }
    private void deleteDette(Dette dette) {
        detteApi.deleteDette("Bearer " + token, ApiConfig.API_KEY, "eq." + dette.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(), "Dette supprimée", Toast.LENGTH_SHORT).show();
                            fetchDettes(""); // rafraîchir la liste
                        }else {handleTokenExpiration(response);}
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(getContext(), "Erreur API : " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        t.printStackTrace();
                    }
                });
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
    private void verifyExpirToken(String token){
        if (token == null || token.isEmpty()) {
            Intent intent = new Intent(getContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
    }
}