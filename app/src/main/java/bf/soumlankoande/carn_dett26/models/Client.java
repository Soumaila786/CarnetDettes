package bf.soumlankoande.carn_dett26.models;

public class Client {
    private String id;
    private String user_id;
    private String nom;
    private String telephone;
    private String adresse;
    private String created_at;

    public Client() {}
    @Override
    public String toString() {
        return nom;
    }

    public String getId() { return id; }
    public String getUser_id() { return user_id; }
    public String getNom() { return nom; }
    public String getTelephone() { return telephone; }
    public String getAdresse() { return adresse; }
    public String getCreated_at() { return created_at; }

    public void setId(String id) { this.id = id; }
    public void setUser_id(String user_id) { this.user_id = user_id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public void setCreated_at(String created_at) { this.created_at = created_at; }
}
