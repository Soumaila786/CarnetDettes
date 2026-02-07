package bf.soumlankoande.carn_dett26.models;

public class Paiement {
    private String id;
    private String user_id;
    private String dette_id;
    private Double montant;
    private String telephone;
    private int otp;
    private String date_paiement;
    private String created_at;

    // Constructeur
    public Paiement() {}

    //Les getters
    public String getId() { return id; }
    public String getUser_id() { return user_id; }
    public String getDette_id() { return dette_id; }
    public Double getMontant() { return montant; }
    public String getDate_paiement() { return date_paiement; }
    public String getCreated_at() { return created_at; }

    //Les setters
    public void setId(String id) { this.id = id; }
    public void setUser_id(String user_id) { this.user_id = user_id; }
    public void setDette_id(String dette_id) { this.dette_id = dette_id; }
    public void setMontant(Double montant) { this.montant = montant; }
    public void setDate_paiement(String date_paiement) { this.date_paiement = date_paiement; }
    public void setCreated_at(String created_at) { this.created_at = created_at; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public int getOtp() { return otp; }
    public void setOtp(int otp) { this.otp = otp; }
}
