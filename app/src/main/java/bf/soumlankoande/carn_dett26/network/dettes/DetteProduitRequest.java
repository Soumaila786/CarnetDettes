package bf.soumlankoande.carn_dett26.network.dettes;

public class DetteProduitRequest {
    private String user_id;        // UUID utilisateur
    private String dette_id;       // UUID dette
    private String produit_id;     // UUID produit
    private int quantite;
    private double prix_unitaire;
    private double montant_ligne;


    public DetteProduitRequest( ) { }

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
