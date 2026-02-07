package bf.soumlankoande.carn_dett26.fragments;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.activities.LoginActivity;
import bf.soumlankoande.carn_dett26.adapters.HistoriqueAdapter;
import bf.soumlankoande.carn_dett26.models.Historique;
import bf.soumlankoande.carn_dett26.network.historiques.HistoriqueApi;
import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import bf.soumlankoande.carn_dett26.utils.AuthManager;
import retrofit2.*;



public class HistoriqueFragment extends Fragment {
    private HistoriqueAdapter adapter;

    private RecyclerView rvHistorique;
    private ProgressBar progressBar;
    private List<Historique> historiqueList = new ArrayList<>();
    private HistoriqueApi historiqueApi;
    private String token,userId;


    @SuppressLint("MissingInflatedId")
    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_historique, container, false);

        rvHistorique = view.findViewById(R.id.rvHistorique);
        progressBar = view.findViewById(R.id.progressHistorique);

        historiqueApi = ApiConfig.createService(HistoriqueApi.class);

        userId = AuthManager.getUserId(getContext());
        token = AuthManager.getToken(getContext());
        verifyExpirToken(token);

        rvHistorique.setLayoutManager(new LinearLayoutManager(getContext()));

        // RecyclerView
        rvHistorique.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new HistoriqueAdapter(historiqueList);
        rvHistorique.setAdapter(adapter);
        // Gérer actions Adapter
        adapter.setListener(new HistoriqueAdapter.HistoriqueActionListener() {

            @Override
            public void onDeleteHistorique(Historique historique) {
                confirmDelete(historique);
            }
        });
        // Charger historique
        chargerHistorique();

        return view;
    }

    private void chargerHistorique() {
        progressBar.setVisibility(View.VISIBLE);
        historiqueApi.getAllHistoriques("Bearer " + token).enqueue(new Callback<List<Historique>>() {
            @Override
            public void onResponse(Call<List<Historique>> call, Response<List<Historique>> response) {
                if(response.isSuccessful() && response.body() != null) {
                    historiqueList.clear();
                    historiqueList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    progressBar.setVisibility(View.GONE);
                }else{ handleTokenExpiration(response);}
            }

            @Override
            public void onFailure(Call<List<Historique>> call, Throwable t) {
                Toast.makeText(getContext(), "Erreur chargement historique", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete(Historique historique) {
        new AlertDialog.Builder(getContext())
                .setTitle("Supprimer")
                .setMessage("Voulez-vous supprimer ce historique ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    historiqueApi.deleteHistorique("Bearer " + token,ApiConfig.API_KEY,"eq." + historique.getId()).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if(response.isSuccessful()) {
                                Toast.makeText(getContext(), "Historique supprimé avec succès", Toast.LENGTH_SHORT).show();
                                chargerHistorique();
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
