package com.example.resume;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // ---------- AUTH ----------
    @POST("api/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("api/register")
    Call<RegisterResponse> register(@Body RegisterRequest request);

    // ---------- PROFIL ----------

    // Récupérer le profil
    @GET("api/profile")
    Call<UserDto> getProfile();

    // Mettre à jour le profil SANS image (JSON)
    @PUT("api/profile")
    Call<SimpleResponse> updateProfileJson(@Body UpdateProfileRequest request);

    // Mettre à jour le profil AVEC image (multipart)
    @Multipart
    @PUT("api/profile")
    Call<SimpleResponse> updateProfileWithImage(
            @Part("nom") RequestBody nom,
            @Part("email") RequestBody email,
            @Part("password") RequestBody password,
            @Part MultipartBody.Part file     // champ "file" attendu par Flask
    );



    // ---------- CATEGORIES ----------
    @GET("api/categories")
    Call<List<CategoryDto>> getCategories();

    // ---------- COURS ----------
    @GET("api/courses")
    Call<List<CourseDto>> getCourses();

    @POST("api/courses")
    Call<CourseDto> createCourse(@Body CourseCreateRequest request);

    @DELETE("api/courses/{id}")
    Call<SimpleResponse> deleteCourse(@Path("id") int courseId);

    // ---------- CHAPITRES ----------

    // GET /api/courses/{courseId}/chapters
    @GET("api/courses/{courseId}/chapters")
    Call<List<Chapter>> getChapters(@Path("courseId") int courseId);

    // Création d'un chapitre + upload d'un document
    @Multipart
    @POST("api/courses/{courseId}/chapters")
    Call<SimpleResponse> createChapter(
            @Path("courseId") int courseId,
            @Part("titre") RequestBody titre,
            @Part("description") RequestBody description,
            @Part MultipartBody.Part file  // peut être null côté appel
    );

    // (Optionnel) upload de document seul – si tu as une route backend séparée
    @Multipart
    @POST("api/chapters/{chapterId}/documents")
    Call<DocumentDto> uploadChapterDocument(
            @Path("chapterId") int chapterId,
            @Part MultipartBody.Part file
    );

    // Résumé d'un chapitre (génération si absent)
    @GET("api/chapters/{chapterId}/resume")
    Call<ResumeDto> getChapterResume(@Path("chapterId") int chapterId);

    // Suppression d'un chapitre
    @DELETE("api/chapters/{id}")
    Call<SimpleResponse> deleteChapter(@Path("id") int chapterId);

    @GET("api/chapters/{chapterId}/quiz")
    Call<QuizResponse> getChapterQuiz(@Path("chapterId") int chapterId);

    @POST("api/quizzes/{quiz_id}/submit")
    Call<QuizSubmitResponse> submitQuiz(
            @Path("quiz_id") int quizId,
            @Body QuizSubmitRequest request
    );

}
