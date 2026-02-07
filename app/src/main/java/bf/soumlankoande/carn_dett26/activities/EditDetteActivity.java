package bf.soumlankoande.carn_dett26.activities;

import bf.soumlankoande.carn_dett26.utils.AuthManager;

import bf.soumlankoande.carn_dett26.R;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import  bf.soumlankoande.carn_dett26.network.dettes.*;
import  bf.soumlankoande.carn_dett26.models.dette.*;
import  bf.soumlankoande.carn_dett26.models.Client;
import  bf.soumlankoande.carn_dett26.network.clients.*;
import  bf.soumlankoande.carn_dett26.network.config.*;
import retrofit2.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

public class EditDetteActivity extends AppCompatActivity {

    private String detteId;
    private String token;
    private EditText etMontant, etSolde;
    private TextView txtClient, txtDate;
    private Button btnSave;

    private DetteApi detteApi;
    private ClientApi clientApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_dette);

        // Toolbar avec retour
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }



        // récupérer ID dette
        detteId = getIntent().getStringExtra("DETTE_ID");
        // token
        token = AuthManager.getToken(this);
        // APIs
        detteApi = ApiConfig.createService(DetteApi.class);
        clientApi = ApiConfig.createService(ClientApi.class);

        // vues
        txtClient = findViewById(R.id.txtClient);
        txtDate = findViewById(R.id.txtDate);
        etMontant = findViewById(R.id.etMontant);
        etSolde = findViewById(R.id.etSolde);
        btnSave = findViewById(R.id.btnSave);

        loadDette();

        toolbar.setNavigationOnClickListener(v->finish());
        btnSave.setOnClickListener(v -> updateDette());

    }

        private void loadDette() {
            detteApi.getDetteById("Bearer " + token, ApiConfig.API_KEY, "eq." + detteId).enqueue(new Callback<List<Dette>>() {
                        @Override
                        public void onResponse(Call<List<Dette>> call, Response<List<Dette>> response) {
                            if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                                Dette dette = response.body().get(0);
                                etMontant.setText(String.valueOf(dette.getMontant()));
                                etSolde.setText(String.valueOf(dette.getSolde()));
                                txtDate.setText(dette.getDate_dette());
                                // Fonction trouve client
                                loadClientName(dette.getClient_id());
                            }
                        }
                        @Override
                        public void onFailure(Call<List<Dette>> call, Throwable t) {
                            Toast.makeText(EditDetteActivity.this, "Erreur dette", Toast.LENGTH_SHORT).show();
                        }
                    });
        }

        private void loadClientName(String clientId) {
            clientApi.getClientById("Bearer " + token,ApiConfig.API_KEY ,"eq." + clientId,"*").enqueue(new Callback<List<Client>>() {
                        @Override
                        public void onResponse(Call<List<Client>> call, Response<List<Client>> response) {
                            if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                                txtClient.setText(response.body().get(0).getNom());
                            }
                        }
                        @Override
                        public void onFailure(Call<List<Client>> call, Throwable t) {
                            txtClient.setText("Client inconnu");
                        }
                    });
        }

        private void updateDette() {
            double montant = Double.parseDouble(etMontant.getText().toString());
            double solde = Double.parseDouble(etSolde.getText().toString());

            DetteRequest updatedRequest = new DetteRequest();
            updatedRequest.setMontant(montant);
            updatedRequest.setSolde(solde);

            detteApi.updateDette("Bearer " + token, ApiConfig.API_KEY,"eq." + detteId, updatedRequest)
                    .enqueue(new Callback<List<Dette>>() {
                @Override
                public void onResponse(Call<List<Dette>> call, Response<List<Dette>> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(EditDetteActivity.this, "Dette modifiée", Toast.LENGTH_SHORT).show();
                        finish(); // retour à la liste
                    }
                }
                @Override
                public void onFailure(Call<List<Dette>> call, Throwable t) {
                    Toast.makeText(EditDetteActivity.this, "Erreur modification", Toast.LENGTH_SHORT).show();
                }
            });
        }

    }
