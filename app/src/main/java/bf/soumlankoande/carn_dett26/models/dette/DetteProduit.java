package bf.soumlankoande.carn_dett26.models.dette;

public class DetteProduit {
    private String id;             // UUID côté Supabase
    private String user_id;        // UUID utilisateur
    private String dette_id;       // UUID dette
    private String produit_id;     // UUID produit
    private int quantite;
    private double prix_unitaire;
    private double montant_ligne;

    public DetteProduit() {}

    public DetteProduit(String id, String user_id, String dette_id, String produit_id, int quantite, double prix_unitaire, double montant_ligne) {
        this.id = id;
        this.user_id = user_id;
        this.dette_id = dette_id;
        this.produit_id = produit_id;
        this.quantite = quantite;
        this.prix_unitaire = prix_unitaire;
        this.montant_ligne = montant_ligne;
    }

    private String produitName; // temporaire pour affichage
    public String getProduitName() { return produitName; }
    public void setProduitName(String produitName) { this.produitName = produitName; }


    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUser_id() { return user_id; }
    public void setUser_id(String user_id) { this.user_id = user_id; }

    public String getDette_id() { return dette_id; }
    public void setDette_id(String dette_id) { this.dette_id = dette_id; }

    public String getProduit_id() { return produit_id; }
    public void setProduit_id(String produit_id) { this.produit_id = produit_id; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public double getPrix_unitaire() { return prix_unitaire; }
    public void setPrix_unitaire(double prix_unitaire) { this.prix_unitaire = prix_unitaire; }

    public double getMontant_ligne() { return montant_ligne; }
    public void setMontant_ligne(double montant_ligne) { this.montant_ligne = montant_ligne; }
}
