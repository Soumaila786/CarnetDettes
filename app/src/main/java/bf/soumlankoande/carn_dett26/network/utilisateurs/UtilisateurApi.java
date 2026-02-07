package bf.soumlankoande.carn_dett26.network.utilisateurs;

import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import java.util.List;
import bf.soumlankoande.carn_dett26.models.utilisateur.Utilisateur;
import retrofit2.Call;
import retrofit2.http.*;

public interface UtilisateurApi {

    // ajouter un utilisateur
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY,
            "Prefer: return=representation"
    })
    @POST("rest/v1/utilisateurs")
    Call<List<Utilisateur>> createUtilisateur(
            @Header("Authorization") String token,
            @Body Utilisateur utilisateur
    );

    //tous les utilisateurs
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY
    })
    @GET("rest/v1/utilisateurs?select=*")
    Call<List<Utilisateur>> getAllUtilisateurs(
            @Header("Authorization") String token
    );

    // utilisateur par ID
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY
    })
    @GET("rest/v1/utilisateurs")
    Call<List<Utilisateur>> getUtilisateurById(
            @Header("Authorization") String token,
            @Query("id") String filter // eq.<uuid>
    );

    // modifier un utilisateur
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY
    })
    @PATCH("rest/v1/utilisateurs")
    Call<Void> updateUtilisateur(
            @Header("Authorization") String token,
            @Query("id") String filter, // eq.<uuid>
            @Body Utilisateur utilisateur
    );

    // supprimer un utilisateur
    @Headers({
            "Content-Type: application/json",
            "apikey: " + ApiConfig.API_KEY
    })
    @DELETE("rest/v1/utilisateurs")
    Call<Void> deleteUtilisateur(
            @Header("Authorization") String token,
            @Query("id") String filter // eq.<uuid>
    );
}
