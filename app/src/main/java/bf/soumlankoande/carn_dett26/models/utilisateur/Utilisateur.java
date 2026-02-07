package bf.soumlankoande.carn_dett26.models.utilisateur;

public class Utilisateur {
    private String id;        // auth.users.id
    private String nom;
    private String email;
    private String created_at;

    public Utilisateur() {}

    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getCreated_at() { return created_at; }

    public void setId(String id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setEmail(String email) { this.email = email; }
    public void setCreated_at(String created_at) { this.created_at = created_at; }
}
