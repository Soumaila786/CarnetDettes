package bf.soumlankoande.carn_dett26.network.produits;

// Classe pour envoyer un client à Supabase (POST)
public class ProduitRequest {
    private  String user_id;
    private String nom;       //libellé
    private double prix;

    // Constructeur


    public ProduitRequest(String user_id, String nom, Double prix) {
        this.user_id = user_id;
        this.nom = nom;
        this.prix = prix;
    }

    // Getters
    public String getNom() { return nom; }
    public Double getPrixUnitaire() { return prix; }

    // Setters (optionnel)
    public void setNom(String nom) { this.nom = nom; }
    public void setPrixUnitaire(Double prix) { this.prix = prix; }
}
