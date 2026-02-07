// Callbacks.java
package bf.soumlankoande.carn_dett26.network.clients;

import bf.soumlankoande.carn_dett26.models.Client;



// Callback pour récupérer un client
public interface ClientCallback {
    void onClientRecupere(Client client);
    void onErreur(String message);
}
