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
import bf.soumlankoande.carn_dett26.adapters.ClientAdapter;
import bf.soumlankoande.carn_dett26.models.Client;
import bf.soumlankoande.carn_dett26.network.clients.ClientApi;
import bf.soumlankoande.carn_dett26.network.clients.ClientRequest;
import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ClientFragment extends Fragment {

    private RecyclerView rvClients;
    private ClientApi clientApi;
    private FloatingActionButton fabAddClient;
    private String userId, token;
    private List<Client> clientList = new ArrayList<>();
    private ClientAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_client, container, false);
        rvClients = view.findViewById(R.id.rvListesClients);
        fabAddClient = view.findViewById(R.id.fabAddClient);
        clientApi = ApiConfig.createService(ClientApi.class);

        userId = AuthManager.getUserId(getContext());
        token = AuthManager.getToken(getContext());
        verifyExpirToken(token);

        // RecyclerView
        rvClients.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ClientAdapter(clientList);
        rvClients.setAdapter(adapter);

        // Gérer actions Adapter
        adapter.setListener(new ClientAdapter.ClientActionListener() {
            @Override
            public void onEditClient(Client client) {
                openDialogEdit(client);
            }
            @Override
            public void onDeleteClient(Client client) {
                confirmDelete(client);
            }
        });
        // Charger clients
        loadClients();
        // Ajouter client
        fabAddClient.setOnClickListener(v -> openDialogAdd());
        return view;
    }

    // Charger clients
    private void loadClients() {
        clientApi.getAllClients("Bearer " + token).enqueue(new Callback<List<Client>>() {
            @Override
            public void onResponse(Call<List<Client>> call, Response<List<Client>> response) {
                if(response.isSuccessful() && response.body() != null) {
                    clientList.clear();
                    clientList.addAll(response.body());
                    adapter.notifyDataSetChanged();

                }else{ handleTokenExpiration(response);}
            }

            @Override
            public void onFailure(Call<List<Client>> call, Throwable t) {
                Toast.makeText(getContext(), "Erreur chargement clients", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Ajouter client
    private void openDialogAdd() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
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

            if(nom.isEmpty() || tel.isEmpty()) {
                Toast.makeText(getContext(), "Nom et téléphone obligatoires", Toast.LENGTH_SHORT).show();
                return;
            }
            ClientRequest clientRequest = new ClientRequest(userId, nom, tel, adresse);
            clientApi.createClient("Bearer " + token, clientRequest).enqueue(new Callback<List<Client>>() {
                @Override
                public void onResponse(Call<List<Client>> call, Response<List<Client>> response) {
                    if(response.isSuccessful()) {
                        Toast.makeText(getContext(), "Client ajouté", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadClients();
                    }else{ handleTokenExpiration(response);}
                }
                @Override
                public void onFailure(Call<List<Client>> call, Throwable t) {
                    Toast.makeText(getContext(), "Erreur connexion réseau", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    // Modifier client
    private void openDialogEdit(Client client) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_add_client, null);
        builder.setView(view);

        EditText etNom = view.findViewById(R.id.etNom);
        EditText etTel = view.findViewById(R.id.etTel);
        EditText etAdresse = view.findViewById(R.id.etAdresse);
        Button btnAjouter = view.findViewById(R.id.btnSave);
        Button btnAnnuler = view.findViewById(R.id.btnCancel);

        etNom.setText(client.getNom());
        etTel.setText(client.getTelephone());
        etAdresse.setText(client.getAdresse());
        btnAjouter.setText("Modifier");

        AlertDialog dialog = builder.create();
        dialog.show();

        btnAnnuler.setOnClickListener(v -> dialog.dismiss());

        btnAjouter.setOnClickListener(v -> {
            String nom = etNom.getText().toString().trim();
            String tel = etTel.getText().toString().trim();
            String adresse = etAdresse.getText().toString().trim();
            client.setNom(nom);
            client.setTelephone(tel);
            client.setAdresse(adresse);
            clientApi.updateClient("Bearer " + token, "eq." + client.getId(), client).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if(response.isSuccessful()) {
                        Toast.makeText(getContext(), "Client modifié", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadClients();
                    }else{ handleTokenExpiration(response);}
                }
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(getContext(), "Erreur réseau", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    // Supprimer client
    private void confirmDelete(Client client) {
        new AlertDialog.Builder(getContext())
                .setTitle("Supprimer")
                .setMessage("Voulez-vous supprimer ce client ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    clientApi.deleteClient("Bearer " + token, "eq." + client.getId()).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if(response.isSuccessful()) {
                                Toast.makeText(getContext(), "Client supprimé", Toast.LENGTH_SHORT).show();
                                loadClients();
                            }else{handleTokenExpiration(response);}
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
