package bf.soumlankoande.carn_dett26.network.historiques;

import java.util.List;

import bf.soumlankoande.carn_dett26.models.Client;
import bf.soumlankoande.carn_dett26.models.Historique;
import bf.soumlankoande.carn_dett26.models.Paiement;
import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import bf.soumlankoande.carn_dett26.network.paiements.PaiementRequest;
import retrofit2.Call;
import retrofit2.http.*;

public interface HistoriqueApi {

    // CREATE
    @POST("rest/v1/historique")
    @Headers("Prefer: return=representation")
    Call<List<Historique>> createHistorique(
            @Header("Authorization") String token,
            @Header("apikey") String apikey,
            @Body HistoriqueRequest request
    );

    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY
    })
    @GET("rest/v1/historique?select=*")
    Call<List<Historique>> getAllHistoriques(
            @Header("Authorization") String token
    );

    @GET("rest/v1/historique")
    Call<List<Historique>> getHistoriqueById(
            @Header("Authorization") String bearer,
            @Header("apikey") String apiKey,
            @Query("id") String id // ici on fait un filtre exact : id=eq.<id>
    );
    // DELETE
    @DELETE("rest/v1/historique")
    Call<Void> deleteHistorique(
            @Header("Authorization") String token,
            @Header("apikey") String apiKey,
            @Query("id") String filtre // eq.id
    );

}