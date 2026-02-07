package bf.soumlankoande.carn_dett26.network.dettes;

import java.util.List;
import bf.soumlankoande.carn_dett26.models.dette.Dette;
import retrofit2.Call;
import retrofit2.http.*;

public interface DetteApi {

    // GET toutes les dettes
    @GET("rest/v1/dettes")
    Call<List<Dette>> getDettes(
            @Header("Authorization") String auth,
            @Header("apikey") String apikey
    );

    @GET("rest/v1/dettes")
    Call<List<Dette>> getDetteById(
            @Header("Authorization") String auth,
            @Header("apikey") String apiKey,
            @Query("id") String id // ex: eq.5
    );

    // POST nouvelle dette
    @Headers("Prefer: return=representation")
    @POST("rest/v1/dettes")
    Call<List<Dette>> addDette(
            @Header("Authorization") String auth,
            @Header("apikey") String apikey,
            @Body DetteRequest detteRequest
    );

    // PATCH modifier dette
    @Headers("Prefer: return=representation")
    @PATCH("rest/v1/dettes")
    Call<List<Dette>> updateDette(
            @Header("Authorization") String auth,
            @Header("apikey") String apikey,
            @Query("id") String idFilter, // "eq.<uuid>"
            @Body DetteRequest detteRequest
    );

    // DELETE dette
    @DELETE("rest/v1/dettes")
    Call<Void> deleteDette(
            @Header("Authorization") String auth,
            @Header("apikey") String apikey,
            @Query("id") String idFilter // "eq.<uuid>"
    );

    @PATCH("dettes/{id}")
    Call<Void> updateSolde(
            @Header("Authorization") String token,
            @Path("id") String detteId,
            @Body DetteRequest request
    );

}
