package bf.soumlankoande.carn_dett26.network.dettes;

import java.util.List;
import bf.soumlankoande.carn_dett26.models.dette.DetteProduit;
import retrofit2.Call;
import retrofit2.http.*;

public interface DetteProduitApi {

    // GET tous les produits d'une dette
    @GET("rest/v1/dette_produits")
    Call<List<DetteProduit>> getDetteProduits(
            @Header("Authorization") String auth,
            @Header("apikey") String apikey
    );

    // GET produits par dette_id
    @GET("rest/v1/dette_produits")
    Call<List<DetteProduit>> getProduitsByDette(
            @Header("Authorization") String auth,
            @Header("apikey") String apikey,
            @Query("dette_id") String detteIdFilter // "eq.<uuid>"
    );

    // POST ajouter un produit à une dette
    @Headers("Prefer: return=representation")
    @POST("rest/v1/dette_produits")
    Call<List<DetteProduit>> addDetteProduit(
            @Header("Authorization") String auth,
            @Header("apikey") String apikey,
            @Body DetteProduitRequest detteProduitRequest
    );

    // PATCH modifier un produit lié à une dette
    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/dette_produits")
    Call<List<DetteProduit>> updateDetteProduit(
            @Header("Authorization") String auth,
            @Header("apikey") String apikey,
            @Query("id") String idFilter, // "eq.<uuid>"
            @Body DetteProduit detteProduit
    );

    // DELETE un produit lié à une dette
    @DELETE("rest/v1/dette_produits")
    Call<Void> deleteDetteProduit(
            @Header("Authorization") String auth,
            @Header("apikey") String apikey,
            @Query("id") String idFilter // "eq.<uuid>"
    );
}
