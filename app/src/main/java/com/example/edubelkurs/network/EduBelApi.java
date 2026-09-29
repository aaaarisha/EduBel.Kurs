package com.example.edubelkurs.network;

import com.example.edubelkurs.models.LoginRequest;
import com.example.edubelkurs.models.LoginResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface EduBelApi {
    // Укажи здесь точный путь к авторизации на твоем бэкенде
    @POST("/api/login")
    Call<LoginResponse> loginUser(@Body LoginRequest request);
}