package bf.soumlankoande.carn_dett26.network.historiques;


public class HistoriqueRequest {
    private String user_id;
    private String action;
    private String date;
    private String description;
    private String created_at;

    public HistoriqueRequest() {}

    public String getUser_id() { return user_id; }
    public String getAction() { return action; }
    public String getDescription() { return description; }
    public String getCreated_at() { return created_at; }
    public String getDate() { return date; }

    public void setUser_id(String user_id) { this.user_id = user_id; }
    public void setAction(String action) { this.action = action; }
    public void setDescription(String description) { this.description = description; }
    public void setDate(String date) { this.date = date; }
    public void setCreated_at(String created_at) { this.created_at = created_at; }
}
