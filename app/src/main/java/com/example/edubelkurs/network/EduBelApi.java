package com.example.edubelkurs.network;

import com.example.edubelkurs.models.ActiveOrganizationResponse;
import com.example.edubelkurs.models.CourseResponse;
import com.example.edubelkurs.models.CreateCourseRequest;
import com.example.edubelkurs.models.CreateCourseResponse;
import com.example.edubelkurs.models.InviteCodeHistoryResponse;
import com.example.edubelkurs.models.LoginRequest;
import com.example.edubelkurs.models.LoginResponse;
import com.example.edubelkurs.models.OrganizationModel;
import com.example.edubelkurs.models.RegisterRequest;
import com.example.edubelkurs.models.RoleRequestPayload;
import com.example.edubelkurs.models.RoleRequestResponse;

import java.util.List;
import java.util.Map;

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
    // Для первого этапа (Запрос роли у системного админа)
    @POST("api/auth/request-role")
    Call<Map<String, String>> requestRole(@Body Map<String, String> payload);

    // Для второго этапа (Запрос в школу у глобального админа)
    @POST("api/organizations/requests")
    Call<Map<String, String>> requestOrganizationJoin(@Body RoleRequestPayload payload);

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
    // Получить всех юзеров (с указанием роли того, кто смотрит)
    @retrofit2.http.GET("/api/admin/users")
    retrofit2.Call<java.util.List<com.example.edubelkurs.models.UserModel>> getAllUsers(@retrofit2.http.Query("viewerRole") String viewerRole);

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

    // Получить список всех организаций
    @retrofit2.http.GET("/api/organizations")
    retrofit2.Call<java.util.List<OrganizationModel>> getAllOrganizations();

    // Создать новую организацию
    @retrofit2.http.POST("/api/organizations")
    retrofit2.Call<java.util.Map<String, String>> createOrganization(@retrofit2.http.Body com.example.edubelkurs.models.CreateOrgRequest request);

    // Обновить организацию
    @retrofit2.http.PUT("/api/organizations/{id}")
    retrofit2.Call<java.util.Map<String, String>> updateOrganization(
            @retrofit2.http.Path("id") String id,
            @retrofit2.http.Body com.example.edubelkurs.models.CreateOrgRequest request
    ); // Используем CreateOrgRequest, так как поля те же

    // Удалить организацию
    @retrofit2.http.DELETE("/api/organizations/{id}")
    retrofit2.Call<java.util.Map<String, String>> deleteOrganization(
            @retrofit2.http.Path("id") String id
    );

    // Получить участников организации
    @retrofit2.http.GET("/api/organizations/{id}/members")
    retrofit2.Call<java.util.List<com.example.edubelkurs.models.UserModel>> getOrganizationMembers(
            @retrofit2.http.Path("id") String id
    );

    // Удалить участника
    @retrofit2.http.DELETE("/api/organizations/{orgId}/members/{userId}")
    retrofit2.Call<java.util.Map<String, String>> removeOrganizationMember(
            @retrofit2.http.Path("orgId") String orgId,
            @retrofit2.http.Path("userId") String userId
    );

    // Добавить участника (понадобится тебе на экране добавления)
    @retrofit2.http.POST("/api/organizations/{id}/members")
    retrofit2.Call<java.util.Map<String, String>> addOrganizationMember(
            @retrofit2.http.Path("id") String orgId,
            @retrofit2.http.Body java.util.Map<String, String> requestBody // Передаем {"email": "...", "role": "..."}
    );

    // Получение статистики для дашборда
    @retrofit2.http.GET("/api/dashboard/stats")
    retrofit2.Call<com.example.edubelkurs.models.DashboardStats> getDashboardStats();

    // График организаций
    @retrofit2.http.GET("/api/dashboard/chart")
    retrofit2.Call<java.util.List<com.example.edubelkurs.models.ChartDataModel>> getChartData();

    // График заявок
    @retrofit2.http.GET("/api/dashboard/requests")
    retrofit2.Call<java.util.List<com.example.edubelkurs.models.RequestsChartModel>> getRequestsChartData();

    // Получить список заявок (Глобальный админ)
    @retrofit2.http.GET("/api/requests/pending")
    retrofit2.Call<java.util.List<com.example.edubelkurs.models.PendingRequestModel>> getLocalAdminRequests();

    // Одобрить
    @retrofit2.http.PATCH("/api/requests/{id}/approve")
    retrofit2.Call<Void> approveLocalAdminRequest(@retrofit2.http.Path("id") String requestId);

    // Отклонить
    @retrofit2.http.PATCH("/api/requests/{id}/reject")
    retrofit2.Call<Void> rejectLocalAdminRequest(@retrofit2.http.Path("id") String requestId);

    // ПОЛУЧИТЬ ПОСЛЕДНИЕ КУРСЫ ОРГАНИЗАЦИИ
    @GET("api/organizations/{orgId}/courses")
    Call<List<CourseResponse>> getOrganizationCourses(@Path("orgId") String orgId);

    // СОЗДАТЬ КАРКАС КУРСА
    @POST("api/organizations/{orgId}/courses")
    Call<CreateCourseResponse> createCourse(@Path("orgId") String orgId, @Body CreateCourseRequest request);

    // ПОЛУЧИТЬ АКТИВНЫЕ ОРГАНИЗАЦИИ (Для выпадающего списка)
    @GET("api/organizations/active")
    Call<List<ActiveOrganizationResponse>> getActiveOrganizations();

    @GET("api/organizations/{orgId}/requests")
    Call<List<Map<String, String>>> getOrganizationRequests(@Path("orgId") String orgId);

    @POST("api/organizations/{orgId}/requests/{reqId}/approve")
    Call<Map<String, String>> approveTeacherRequest(@Path("orgId") String orgId, @Path("reqId") String reqId);

    @POST("api/organizations/{orgId}/requests/{reqId}/reject")
    Call<Map<String, String>> rejectTeacherRequest(@Path("orgId") String orgId, @Path("reqId") String reqId);

    @retrofit2.http.PUT("api/organizations/{orgId}/courses/{courseId}")
    retrofit2.Call<java.util.Map<String, String>> updateCourse(
            @retrofit2.http.Path("orgId") String orgId,
            @retrofit2.http.Path("courseId") String courseId,
            @retrofit2.http.Body com.example.edubelkurs.models.CreateCourseRequest request
    );

    @retrofit2.http.DELETE("api/organizations/{orgId}/courses/{courseId}")
    retrofit2.Call<java.util.Map<String, String>> deleteCourse(
            @retrofit2.http.Path("orgId") String orgId,
            @retrofit2.http.Path("courseId") String courseId
    );

    @retrofit2.http.GET("api/organizations/{orgId}/schedules")
    retrofit2.Call<java.util.List<com.example.edubelkurs.models.ScheduleResponse>> getSchedules(@retrofit2.http.Path("orgId") String orgId);

    @retrofit2.http.POST("api/organizations/{orgId}/schedules")
    retrofit2.Call<java.util.Map<String, String>> createSchedule(@retrofit2.http.Path("orgId") String orgId, @retrofit2.http.Body com.example.edubelkurs.models.ScheduleRequest request);

    @retrofit2.http.DELETE("api/organizations/{orgId}/schedules/{scheduleId}")
    retrofit2.Call<java.util.Map<String, String>> deleteSchedule(@retrofit2.http.Path("orgId") String orgId, @retrofit2.http.Path("scheduleId") String scheduleId);

    @retrofit2.http.PUT("api/organizations/{orgId}/schedules/{scheduleId}")
    retrofit2.Call<java.util.Map<String, String>> updateSchedule(
            @retrofit2.http.Path("orgId") String orgId,
            @retrofit2.http.Path("scheduleId") String scheduleId,
            @retrofit2.http.Body com.example.edubelkurs.models.ScheduleRequest request
    );


}