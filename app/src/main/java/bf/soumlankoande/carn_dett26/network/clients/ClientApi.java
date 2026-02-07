package bf.soumlankoande.carn_dett26.network.clients;

import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import bf.soumlankoande.carn_dett26.models.Client;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface ClientApi {

    // Lister tous les clients
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY
    })
    @GET("rest/v1/clients?select=*")
    Call<List<Client>> getAllClients(
            @Header("Authorization") String token
    );

    // Récupérer un client par ID
    @GET("rest/v1/clients")
    Call<List<Client>> getClientById(
            @Header("Authorization") String auth,
            @Header("apikey") String apiKey,
            @Query("id") String id,
            @Query("select") String select
    );

    // Créer un client (utilise ClientRequest)
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY,
            "Prefer: return=representation"
    })
    @POST("rest/v1/clients")
    Call<List<Client>> createClient(
            @Header("Authorization") String token,
            @Body ClientRequest clientRequest // <--- ici on envoie ClientRequest
    );

    // Modifier un client
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY
    })
    @PATCH("rest/v1/clients")
    Call<Void> updateClient(
            @Header("Authorization") String token,
            @Query("id") String filter, // eq.id
            @Body Client client
    );

    // Supprimer un client
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY
    })
    @DELETE("rest/v1/clients")
    Call<Void> deleteClient(
            @Header("Authorization") String token,
            @Query("id") String filter // eq.id
    );

    // Rechercher par nom
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY
    })
    @GET("rest/v1/clients")
    Call<List<Client>> searchClientByName(
            @Header("Authorization") String token,
            @Query("nom") String filter // ex: ilike.%soumaila%
    );


}
