package bf.soumlankoande.carn_dett26.activities;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import bf.soumlankoande.carn_dett26.R;
import bf.soumlankoande.carn_dett26.models.dette.Dette;
import bf.soumlankoande.carn_dett26.models.Client;
import bf.soumlankoande.carn_dett26.models.Paiement;
import bf.soumlankoande.carn_dett26.models.Historique;
import bf.soumlankoande.carn_dett26.network.clients.ClientApi;
import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import bf.soumlankoande.carn_dett26.network.dettes.*;
import bf.soumlankoande.carn_dett26.network.historiques.*;
import bf.soumlankoande.carn_dett26.network.paiements.*;
import bf.soumlankoande.carn_dett26.utils.AuthManager;

import com.google.android.material.appbar.MaterialToolbar;

import java.text.SimpleDateFormat;
import java.util.*;

import retrofit2.*;

public class PaiementActivity extends AppCompatActivity {

    private String detteId, userId, token;
    private double solde = 0;

    private DetteApi detteApi;
    private ClientApi clientApi;
    private PaiementApi paiementApi;
    private HistoriqueApi historiqueApi;

    // UI
    private TextView txtNomClient, txtTelephone, txtAdresse, txtMontant, txtSolde, txtDate;
    private Spinner spinnerModePaiement;
    private EditText edtMontant, edtNumTel, edtOtp;
    private Button btnSaveChanges;
    private double mnt;
    private String date;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_paiement);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        initViews();
        chargerSpinner();

        detteId = getIntent().getStringExtra("DETTE_ID");
        if (detteId == null) {
            Toast.makeText(this, "Dette invalide", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userId = AuthManager.getUserId(this);
        token = AuthManager.getToken(this);

        detteApi = ApiConfig.createService(DetteApi.class);
        clientApi = ApiConfig.createService(ClientApi.class);
        paiementApi = ApiConfig.createService(PaiementApi.class);
        historiqueApi = ApiConfig.createService(HistoriqueApi.class);

        recupererDetteInitiale();

        btnSaveChanges.setOnClickListener(v -> validerPaiement());
    }

    private void initViews() {
        txtNomClient = findViewById(R.id.txtNomClient);
        txtTelephone = findViewById(R.id.txtTelephone);
        txtAdresse = findViewById(R.id.txtAdresse);
        txtMontant = findViewById(R.id.txtMontant);
        txtSolde = findViewById(R.id.txtSolde);
        txtDate = findViewById(R.id.txtDate);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);

        spinnerModePaiement = findViewById(R.id.spinnerModePaiement);
        edtMontant = findViewById(R.id.edtMontant);
        edtNumTel = findViewById(R.id.edtNumTel);
        edtOtp = findViewById(R.id.edtOtp);

        btnSaveChanges = findViewById(R.id.btnSaveChanges);
    }

    private void chargerSpinner() {
        List<String> modes = Arrays.asList("Espèces", "Orange Money", "Moov Money", "Carte Bancaire");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, modes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerModePaiement.setAdapter(adapter);
    }

    // ================== RÉCUPÉRATION DETTE ==================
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
                            String clientid = dette.getClient_id();
                            recupererClient(clientid);

                        }
                    }
                    @Override
                    public void onFailure(Call<List<Dette>> call, Throwable t) {
                        Toast.makeText(PaiementActivity.this,
                                "Erreur récupération dette", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void recupererClient(String clientId) {
        clientApi.getClientById("Bearer " + token, ApiConfig.API_KEY,"eq." + clientId,"*")
                .enqueue(new Callback<List<Client>>() {
                    @Override
                    public void onResponse(Call<List<Client>> call, Response<List<Client>> response) {
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            Client c = response.body().get(0);
                            //Infos sur le client
                            txtNomClient.setText(c.getNom());
                            txtTelephone.setText(c.getTelephone());
                            txtAdresse.setText(c.getAdresse());
                            //Infos sur la dette
                            txtMontant.setText(String.valueOf(mnt));
                            txtSolde.setTextColor(solde <= 0 ?
                                    ContextCompat.getColor(PaiementActivity.this, R.color.colorSoldePaye) :
                                    ContextCompat.getColor(PaiementActivity.this, R.color.colorSoldeRestant));

                            // Masquer bouton si la dette est réglée
                            btnSaveChanges.setVisibility(solde <= 0 ? View.GONE : View.VISIBLE);
                            txtSolde.setText(String.valueOf(solde));
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Client>> call, Throwable t) { }
                });
    }


    // ================== PAIEMENT ==================
    private void validerPaiement() {

        String mode = spinnerModePaiement.getSelectedItem().toString();
        String montantStr = edtMontant.getText().toString().trim();

        if (TextUtils.isEmpty(montantStr)) {
            edtMontant.setError("Montant requis");
            return;
        }

        double montant = Double.parseDouble(montantStr);
        if (montant <= 0 || montant > solde) {
            Toast.makeText(this, "Montant invalide", Toast.LENGTH_SHORT).show();
            return;
        }

        String tel = edtNumTel.getText().toString().trim();
        String otp = edtOtp.getText().toString().trim();

        if (mode.equals("Orange Money") || mode.equals("Moov Money")) {
            if (TextUtils.isEmpty(tel) || TextUtils.isEmpty(otp)) {
                Toast.makeText(this, "Téléphone et OTP requis", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (mode.equals("Carte Bancaire") && TextUtils.isEmpty(tel)) {
            Toast.makeText(this, "Numéro de carte requis", Toast.LENGTH_SHORT).show();
            return;
        }

        PaiementRequest req = new PaiementRequest();
        req.setDette_id(detteId);
        req.setUser_id(userId);
        req.setMontant(montant);
        req.setMode_paiement(mode);
        req.setDate_paiement(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));

        if (!mode.equals("Espèces")) req.setTelephone(tel);
        if (mode.equals("Orange Money") || mode.equals("Moov Money")) req.setOtp(Integer.parseInt(otp));

        enregistrerPaiement(req, montant);
    }

    private void enregistrerPaiement(PaiementRequest request, double montantPaye) {

        paiementApi.effectuerPaiement("Bearer " + token, ApiConfig.API_KEY, request)
                .enqueue(new Callback<List<Paiement>>() {
                    @Override
                    public void onResponse(Call<List<Paiement>> call, Response<List<Paiement>> response) {
                        if (response.isSuccessful()) {
                            double nouveauSolde = solde - montantPaye;
                            mettreAJourSolde(nouveauSolde);
                            enregistrerHistorique(montantPaye);

                        }
                    }

                    @Override
                    public void onFailure(Call<List<Paiement>> call, Throwable t) {
                        Toast.makeText(PaiementActivity.this,
                                "Erreur réseau paiement", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void mettreAJourSolde(double nouveauSolde) {
        DetteRequest req = new DetteRequest();
        req.setSolde(nouveauSolde);
        detteApi.updateDette("Bearer " + token, ApiConfig.API_KEY, "eq." + detteId, req)
                .enqueue(new Callback<List<Dette>>() {
                    @Override
                    public void onResponse(Call<List<Dette>> call, Response<List<Dette>> response) {
                        solde = nouveauSolde;
                        // Couleur solde
                        txtSolde.setTextColor(solde <= 0 ?
                                ContextCompat.getColor(PaiementActivity.this, R.color.colorSoldePaye) :
                                ContextCompat.getColor(PaiementActivity.this, R.color.colorSoldeRestant));
                        // Masquer bouton si la dette est réglée
                        btnSaveChanges.setVisibility(solde <= 0 ? View.GONE : View.VISIBLE);
                        txtSolde.setText(String.valueOf(solde));
                    }

                    @Override
                    public void onFailure(Call<List<Dette>> call, Throwable t) {
                        Toast.makeText(PaiementActivity.this,
                                "Erreur mise à jour solde", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void enregistrerHistorique(double montant) {
        HistoriqueRequest h = new HistoriqueRequest();
        h.setUser_id(userId);
        h.setAction("Paiement");
        h.setDescription("Paiement de " + montant);
        h.setDate(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));

        historiqueApi.createHistorique("Bearer " + token, ApiConfig.API_KEY, h).enqueue(new Callback<List<Historique>>() {
            @Override public void onResponse(Call<List<Historique>> call, Response<List<Historique>> response) {
                // Notifier le fragment parent
                setResult(Activity.RESULT_OK);
                finish();
            }
            @Override public void onFailure(Call<List<Historique>> call, Throwable t) {}
        });
    }

}
