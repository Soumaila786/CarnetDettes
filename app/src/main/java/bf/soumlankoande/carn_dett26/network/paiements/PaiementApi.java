package bf.soumlankoande.carn_dett26.network.paiements;

import java.util.List;

import bf.soumlankoande.carn_dett26.models.Paiement;
import bf.soumlankoande.carn_dett26.network.paiements.*;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;
public interface PaiementApi {
    @POST("rest/v1/paiements")
    @Headers("Prefer: return=representation")
    Call<List<Paiement>> effectuerPaiement(
            @Header("Authorization") String token,
            @Header("apikey") String apikey,
            @Body PaiementRequest request
    );
}
