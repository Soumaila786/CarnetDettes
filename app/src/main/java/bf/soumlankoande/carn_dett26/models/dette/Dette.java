package bf.soumlankoande.carn_dett26.models.dette;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

public class Dette {
    private String id;           // UUID côté Supabase
    private String user_id;      // UUID utilisateur
    private String client_id;    // UUID client
    private double montant;      // Montant total
    private double solde;        // Montant restant
    private String date_dette;     // Date dette
    private String created_at;

    // Liste des produits pour cette dette (optionnelle pour l'affichage)
    private List<DetteProduit> produits;

    public Dette() {}

    public Dette(String id, String user_id, String client_id, double montant, double solde, String date_dette, String created_at, List<DetteProduit> produits) {
        this.id = id;
        this.user_id = user_id;
        this.client_id = client_id;
        this.montant = montant;
        this.solde = solde;
        this.date_dette = date_dette;
        this.created_at = created_at;
        this.produits = produits;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUser_id() { return user_id; }
    public void setUser_id(String user_id) { this.user_id = user_id; }

    public String getClient_id() { return client_id; }
    public void setClient_id(String client_id) { this.client_id = client_id; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    public double getSolde() { return solde; }
    public void setSolde(double solde) { this.solde = solde; }

    public String getDate_dette() { return date_dette; }
    public void setDate_dette(String date_dette) { this.date_dette = date_dette; }

    public String getCreated_at() { return created_at; }
    public void setCreated_at(String created_at) { this.created_at = created_at; }

    public List<DetteProduit> getProduits() { return produits; }
    public void setProduits(List<DetteProduit> produits) { this.produits = produits; }
}
