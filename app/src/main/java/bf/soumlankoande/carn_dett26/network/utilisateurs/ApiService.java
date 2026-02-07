package bf.soumlankoande.carn_dett26.network.utilisateurs;

import bf.soumlankoande.carn_dett26.models.utilisateur.*;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // Signup avec API key
    @POST("auth/v1/signup")
    Call<AuthResponse> signUp(
            @Body AuthRequest request,
            @Header("apikey") String apiKey
    );

    // Login avec API key
    @POST("auth/v1/token?grant_type=password")
    Call<AuthResponse> signIn(
            @Body AuthRequest request,
            @Header("apikey") String apiKey
    );

    // Créer un utilisateur dans la table personnalisée
    @POST("rest/v1/utilisateurs")
    Call<Void> createUser(
            @Body Utilisateur user,
            @Header("Authorization") String token,
            @Header("apikey") String apiKey);  // <-- ajouté


    // Récupérer un utilisateur par ID
    @GET("rest/v1/utilisateurs")
    Call<Utilisateur[]> getUserById(
            @Query("id") String id,
            @Header("Authorization") String token
    );
}

