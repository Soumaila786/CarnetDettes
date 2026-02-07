package bf.soumlankoande.carn_dett26.network.clients;

// Classe pour envoyer un client à Supabase (POST)
public class ClientRequest {

    private String user_id;   // FK pour savoir qui a ajouté le client
    private String nom;       // Nom complet
    private String telephone; // Numéro de téléphone
    private String adresse;   // Adresse du client

    // Constructeur
    public ClientRequest(String user_id, String nom, String telephone, String adresse) {
        this.user_id = user_id;
        this.nom = nom;
        this.telephone = telephone;
        this.adresse = adresse;
    }

    // Getters (optionnel si Retrofit utilise Gson)
    public String getUser_id() { return user_id; }
    public String getNom() { return nom; }
    public String getTelephone() { return telephone; }
    public String getAdresse() { return adresse; }

    // Setters (optionnel)
    public void setUser_id(String user_id) { this.user_id = user_id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
}
