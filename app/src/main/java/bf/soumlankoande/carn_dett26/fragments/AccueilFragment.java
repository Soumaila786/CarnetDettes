package bf.soumlankoande.carn_dett26.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.activities.DetailsDetteActivity;
import bf.soumlankoande.carn_dett26.activities.LoginActivity;
import bf.soumlankoande.carn_dett26.activities.PaiementActivity;
import bf.soumlankoande.carn_dett26.adapters.DetteAdapter;
import bf.soumlankoande.carn_dett26.models.Client;
import bf.soumlankoande.carn_dett26.models.Historique;
import bf.soumlankoande.carn_dett26.models.dette.Dette;
import bf.soumlankoande.carn_dett26.network.clients.ClientApi;
import bf.soumlankoande.carn_dett26.network.historiques.*;
import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import bf.soumlankoande.carn_dett26.network.dettes.DetteApi;
import bf.soumlankoande.carn_dett26.utils.AuthManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

// ...


public class AccueilFragment extends Fragment {

    private TextView tvEmail, tvClients, tvDettes, tvTotalDettes,tvHistorique;
    private RecyclerView rvDernieresDettes;
    private DetteAdapter dettesAdapter;
    private PieChart pieChartClients;
    private List<Historique> historiqueList = new ArrayList<>();


    private List<Dette> dettesList = new ArrayList<>();
    private List<Client> clientsList = new ArrayList<>();

    private ClientApi clientApi;
    private DetteApi detteApi;
    private HistoriqueApi historiqueApi;

    private String token;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_accueil, container, false);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvClients = view.findViewById(R.id.tvClients);
        tvDettes = view.findViewById(R.id.tvDettes);
        tvHistorique = view.findViewById(R.id.tvHistorique);
        tvTotalDettes = view.findViewById(R.id.tvTotalDettes);
        pieChartClients = view.findViewById(R.id.pieChartClients);
        rvDernieresDettes = view.findViewById(R.id.rvDernieresDettes);

        rvDernieresDettes.setLayoutManager(new LinearLayoutManager(getContext()));

        token = "Bearer " + AuthManager.getToken(getContext());
        if (token == null || token.isEmpty()) {
            Intent intent = new Intent(getContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }

        dettesAdapter = new DetteAdapter(getContext(), dettesList, clientsList,
                new DetteAdapter.OnItemClickListener() {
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
                        startActivity(i);
                    }
                });
        rvDernieresDettes.setAdapter(dettesAdapter);

        String email = AuthManager.getEmail(getContext());
        tvEmail.setText(email);

        clientApi = ApiConfig.createService(ClientApi.class);
        detteApi = ApiConfig.createService(DetteApi.class);
        historiqueApi = ApiConfig.createService(HistoriqueApi.class);

        fetchClientsAndDettes();
        allHistorique();
        return view;
    }

    // Les fonctions
    private void fetchClientsAndDettes() {
        // Étape 1: Récupérer tous les clients
        clientApi.getAllClients(token).enqueue(new Callback<List<Client>>() {
            @Override
            public void onResponse(Call<List<Client>> call, Response<List<Client>> responseClients) {
                if (responseClients.isSuccessful() && responseClients.body() != null) {
                    clientsList.clear();
                    clientsList.addAll(responseClients.body());
                    tvClients.setText(String.valueOf(clientsList.size()));
                    tvClients.setTextColor(getResources().getColor(R.color.color5));
                    // Étape 2: Récupérer toutes les dettes
                    fetchDettes();
                }else {
                    handleTokenExpiration(responseClients);
                }
            }
            @Override
            public void onFailure(Call<List<Client>> call, Throwable t) {
                Toast.makeText(getContext(), "Erreur clients: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void fetchDettes() {
        detteApi.getDettes(token, ApiConfig.API_KEY).enqueue(new Callback<List<Dette>>() {
            @Override
            public void onResponse(Call<List<Dette>> call, Response<List<Dette>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    dettesList.clear();
                    dettesList.addAll(response.body());
                    tvDettes.setText(String.valueOf(dettesList.size()));
                    tvDettes.setTextColor(getResources().getColor(R.color.orange_sombre));
                    // Calcul total dettes
                    double total = 0;
                    for (Dette d : dettesList) total += d.getMontant();
                    tvTotalDettes.setText(String.format("%.0f FCFA", total));
                    // Trier et garder les 5 clients les plus endettés
                    List<Dette> topDettes = getTopDettesParClient(5);
                    dettesAdapter.updateList(topDettes);
                    updatePieChart(topDettes);
                }
            }

            @Override
            public void onFailure(Call<List<Dette>> call, Throwable t) {
                Toast.makeText(getContext(), "Erreur dettes: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private List<Dette> getTopDettesParClient(int topN) {
        Map<String, Double> dettesParClient = new HashMap<>();
        for (Dette d : dettesList) {
            dettesParClient.put(d.getClient_id(),
                    dettesParClient.getOrDefault(d.getClient_id(), 0.0) + d.getMontant());
        }

        List<Dette> topList = new ArrayList<>();
        dettesParClient.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .limit(topN)
                .forEach(entry -> {
                    for (Dette d : dettesList) {
                        if (d.getClient_id().equals(entry.getKey())) {
                            topList.add(d);
                            break;
                        }
                    }
                });
        return topList;
    }
    private void confirmDeleteDette(Dette dette) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Supprimer la dette");
        builder.setMessage("Êtes-vous sûr de vouloir supprimer cette dette ?");
        builder.setPositiveButton("Supprimer", (dialog, which) -> deleteDette(dette));
        builder.setNegativeButton("Annuler", null);
        builder.show();
    }
    private void deleteDette(Dette dette) {
        detteApi.deleteDette(token, ApiConfig.API_KEY, "eq." + dette.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(getContext(), "Dette supprimée", Toast.LENGTH_SHORT).show();
                            fetchDettes(); // rafraîchir la liste

                        } else {
                            handleTokenExpiration(response);
                            Toast.makeText(getContext(), "Erreur suppression: " + response.code(), Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(getContext(), "Erreur API : " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void updatePieChart(List<Dette> dettesList) {
        PieChart pieChart = getView().findViewById(R.id.pieChartClients);

        // 1. Calculer le total des dettes par client
        Map<String, Double> dettesParClient = new HashMap<>();
        for (Dette d : dettesList) {
            dettesParClient.put(d.getClient_id(),
                    dettesParClient.getOrDefault(d.getClient_id(), 0.0) + d.getMontant());
        }

        // 2. Préparer les entrées pour PieChart
        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Double> entry : dettesParClient.entrySet()) {
            String clientName = getClientNameById(entry.getKey());
            entries.add(new PieEntry(entry.getValue().floatValue(), clientName));
        }

        // 3. Créer le DataSet
        PieDataSet dataSet = new PieDataSet(entries, "Dettes par client");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS); // couleurs automatiques
        dataSet.setValueTextSize(12f);
        dataSet.setSliceSpace(2f); // espace entre les parts

        // 4. Créer PieData
        PieData data = new PieData(dataSet);
        pieChart.setData(data);

        // 5. Paramètres du PieChart
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(40f);
        pieChart.setTransparentCircleRadius(45f);

        // Légende
        Legend legend = pieChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setWordWrapEnabled(true);

        pieChart.invalidate(); // rafraîchir
    }
    private String getClientNameById(String clientId) {
        for (Client c : clientsList) {
            if (c.getId().equals(clientId)) {
                return c.getNom();
            }
        }
        return "Inconnu"; // si pas trouvé
    }
    private void allHistorique() {
        historiqueApi.getAllHistoriques(token).enqueue(new Callback<List<Historique>>() {
            @Override
            public void onResponse(Call<List<Historique>> call, Response<List<Historique>> response) {
                if(response.isSuccessful() && response.body() != null) {
                    historiqueList.clear();
                    historiqueList.addAll(response.body());
                    tvHistorique.setText(String.valueOf(historiqueList.size()));
                    tvHistorique.setTextColor(getResources().getColor(R.color.bleue_ligth));
                }else {
                handleTokenExpiration(response);
                }
            }
            @Override
            public void onFailure(Call<List<Historique>> call, Throwable t) {
                Toast.makeText(getContext(), "Erreur chargement historique", Toast.LENGTH_SHORT).show();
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

}
