package bf.soumlankoande.carn_dett26.network.messages;

import bf.soumlankoande.carn_dett26.network.config.ApiConfig;
import java.util.List;
import bf.soumlankoande.carn_dett26.models.Message;
import retrofit2.Call;
import retrofit2.http.*;

public interface MessageApi {

    // Lister tous les messages
    @Headers({
            "Content-Type: application/json",
           // "apikey: " + ApiConfig.API_KEY
    })
    @GET("rest/v1/messages?select=*")
    Call<List<Message>> getAllMessages(
            @Header("Authorization") String token
    );

    // Messages par client
    @Headers({
            "Content-Type: application/json",
           // "apikey: " + ApiConfig.API_KEY
    })
    @GET("rest/v1/messages")
    Call<List<Message>> getMessagesByClient(
            @Header("Authorization") String token,
            @Query("client_id") String filter // eq.client_id
    );

    // Créer un message (rappel)
    @Headers({
            "Content-Type: application/json",
           // "apikey: " + ApiConfig.API_KEY,
            "Prefer: return=representation"
    })
    @POST("rest/v1/messages")
    Call<List<Message>> createMessage(
            @Header("Authorization") String token,
            @Body Message message
    );

    // Marquer comme lu
    @Headers({
            "Content-Type: application/json",
           // "apikey: " + ApiConfig.API_KEY
    })
    @PATCH("rest/v1/messages")
    Call<Void> markAsRead(
            @Header("Authorization") String token,
            @Query("id") String filter, // eq.id
            @Body Message message
    );

    // Supprimer un message
    @Headers({
            "Content-Type: application/json",
           // "apikey: " + ApiConfig.API_KEY
    })
    @DELETE("rest/v1/messages")
    Call<Void> deleteMessage(
            @Header("Authorization") String token,
            @Query("id") String filter // eq.id
    );

    // Messages non lus
    @Headers({
            "Content-Type: application/json",
           // "apikey: " + ApiConfig.API_KEY
    })
    @GET("rest/v1/messages")
    Call<List<Message>> getUnreadMessages(
            @Header("Authorization") String token,
            @Query("lu") String filter // eq.false
    );
}
