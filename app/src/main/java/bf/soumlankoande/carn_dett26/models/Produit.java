package bf.soumlankoande.carn_dett26.models;

public class Produit {
    private String id;          // UUID côté Supabase
    private String user_id;
    private String nom;
    private double prix;

    public Produit() {}
    @Override
    public String toString() {
        return nom;
    }

    public Produit(String id,String user_id, String nom, double prix) {
        this.id = id;
        this.user_id = user_id;
        this.nom = nom;
        this.prix = prix;
    }

    public String getId() { return id; }
    public String getUserId() { return user_id; }
    public void setId(String id) { this.id = id; }
    public void setUserId(String user_id) { this.user_id = user_id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public double getPrix_unitaire() { return prix; }
    public void setPrix_unitaire(double prix_unitaire) { this.prix = prix; }
}

