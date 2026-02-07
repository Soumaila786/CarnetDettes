package bf.soumlankoande.carn_dett26.network.dettes;

public class DetteRequest {

    private String client_id;
    private String user_id;
    private Double montant;
    private Double solde;
    private String date_dette;

    public DetteRequest() { }

    // Getters et setters
    public String getClient_id() { return client_id; }
    public void setClient_id(String client_id) { this.client_id = client_id; }
    public String getUser_id() { return user_id; }
    public void setUser_id(String user_id) { this.user_id = user_id; }
    public Double getMontant() { return montant; }
    public void setMontant(Double montant) { this.montant = montant; }
    public Double getSolde() { return solde; }
    public void setSolde(Double solde) { this.solde = solde; }
    public String getDate_dette() { return date_dette; }
    public void setDate_dette(String date_dette) { this.date_dette = date_dette; }
}
