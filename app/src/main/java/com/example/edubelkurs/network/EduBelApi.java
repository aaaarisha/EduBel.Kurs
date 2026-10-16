package com.example.edubelkurs.network;

import com.example.edubelkurs.models.InviteCodeHistoryResponse;
import com.example.edubelkurs.models.LoginRequest;
import com.example.edubelkurs.models.LoginResponse;
import com.example.edubelkurs.models.RegisterRequest;
import com.example.edubelkurs.models.RoleRequestResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface EduBelApi {
    // Укажи здесь точный путь к авторизации на твоем бэкенде
    @POST("/api/login")
    Call<LoginResponse> loginUser(@Body LoginRequest request);
    @POST("/api/auth/register")
    Call<Object> registerUser(@Body RegisterRequest request);

    // Добавь это в интерфейс EduBelApi:
    @POST("/api/auth/request-role")
    Call<Object> requestRole(@Body java.util.Map<String, String> payload);

    @GET("/api/admin/codes/history") // Убедись, что путь совпадает с бэкендом
    Call<List<InviteCodeHistoryResponse>> getInviteCodesHistory();

    @GET("/api/admin/requests")
    Call<List<RoleRequestResponse>> getPendingRequests();

    @POST("/api/admin/requests/{id}/approve")
    Call<Object> approveRequest(@Path("id") String id);

    @POST("/api/admin/requests/{id}/reject")
    Call<Object> rejectRequest(@Path("id") String id);

    @retrofit2.http.GET("/api/auth/check-code")
    retrofit2.Call<java.util.Map<String, String>> checkApprovedCode(@retrofit2.http.Query("email") String email);

    // --- УПРАВЛЕНИЕ ПОЛЬЗОВАТЕЛЯМИ (SUPER ADMIN) ---

    // Получить всех юзеров
    @retrofit2.http.GET("/api/admin/users")
    retrofit2.Call<java.util.List<com.example.edubelkurs.models.UserModel>> getAllUsers();

    // Создать юзера (из шторки)
    @retrofit2.http.POST("/api/admin/users")
    retrofit2.Call<com.example.edubelkurs.models.UserModel> createUser(@retrofit2.http.Body com.example.edubelkurs.models.UserModel user);

    // Обновить юзера (экран редактирования)
    @retrofit2.http.PUT("/api/admin/users/{id}")
    retrofit2.Call<com.example.edubelkurs.models.UserModel> updateUser(@retrofit2.http.Path("id") String id, @retrofit2.http.Body com.example.edubelkurs.models.UserModel user);

    // Удалить юзера
    @retrofit2.http.DELETE("/api/admin/users/{id}")
    retrofit2.Call<Void> deleteUser(@retrofit2.http.Path("id") String id);

    @POST("/api/users/{id}/ui-mode")
    Call<Object> updateUiMode(@Path("id") String userId, @Body java.util.Map<String, String> body);

}