package bf.soumlankoande.carn_dett26.network.paiements;

public class PaiementRequest {
    private String user_id;
    private String dette_id;
    private Double montant;
    private String telephone;
    private Integer otp;
    private String date_paiement;
    private String mode_paiement;

    public PaiementRequest() {}



    // Getters et setters
    public String getUser_id() { return user_id; }
    public void setUser_id(String user_id) { this.user_id = user_id; }

    public String getDette_id() { return dette_id; }
    public void setDette_id(String dette_id) { this.dette_id = dette_id; }

    public Double getMontant() { return montant; }
    public void setMontant(Double montant) { this.montant = montant; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public Integer getOtp() { return otp; }
    public void setOtp(Integer otp) { this.otp = otp; }

    public String getMode_paiement() { return mode_paiement; }
    public void setMode_paiement(String mode_paiement) { this.mode_paiement = mode_paiement; }

    public String getDate_paiement() {
        return date_paiement;
    }

    public void setDate_paiement(String date_paiement) {
        this.date_paiement = date_paiement;
    }
}
