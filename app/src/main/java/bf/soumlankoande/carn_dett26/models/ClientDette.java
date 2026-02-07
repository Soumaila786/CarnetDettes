package bf.soumlankoande.carn_dett26.models;

public class ClientDette {
    private Client client;
    private double totalDette;

    public ClientDette(Client client, double totalDette) {
        this.setClient(client);
        this.setTotalDette(totalDette);
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public double getTotalDette() {
        return totalDette;
    }

    public void setTotalDette(double totalDette) {
        this.totalDette = totalDette;
    }
}
