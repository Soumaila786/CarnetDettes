package bf.soumlankoande.carn_dett26.network.produits;

import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import bf.soumlankoande.carn_dett26.models.Produit;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface ProduitApi {

    // Lister tous les produit
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY
    })
    @GET("rest/v1/produits?select=*")
    Call<List<Produit>> getAllProduits(
            @Header("Authorization") String token
    );

    // Récupérer un produit par ID
    @GET("rest/v1/produits")
    Call<List<Produit>> getProduitById(
            @Header("Authorization") String bearer,
            @Header("apikey") String apiKey,
            @Query("id") String id // ici on fait un filtre exact : id=eq.<id>
    );

    // -----------------------------
    // Créer un produit (utilise produitRequest)
    // -----------------------------
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY,
            "Prefer: return=representation"
    })
    @POST("rest/v1/produits")
    Call<List<Produit>> createProduit(
            @Header("Authorization") String token,
            @Body ProduitRequest produitRequest // <--- ici on envoie produitRequest
    );

    // Modifier un client
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY
    })
    @PATCH("rest/v1/produits")
    Call<Void> updateProduit(
            @Header("Authorization") String token,
            @Query("id") String filter, // eq.id
            @Body Produit produit
    );

    // Supprimer un produits
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY
    })
    @DELETE("rest/v1/produits")
    Call<Void> deleteProduit(
            @Header("Authorization") String token,
            @Query("id") String filter // eq.id
    );

    // Rechercher par nom
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY
    })
    @GET("rest/v1/produits")
    Call<List<Produit>> searchProduitByName(
            @Header("Authorization") String token,
            @Query("nom") String filter // ex: ilike.%fanta%
    );


}
