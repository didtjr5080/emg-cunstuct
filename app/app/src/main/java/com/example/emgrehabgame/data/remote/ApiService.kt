package com.example.emgrehabgame.data.remote

import com.example.emgrehabgame.data.model.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @GET("patients") suspend fun getPatients(): List<Patient>
    @GET("patients/{id}") suspend fun getPatient(@Path("id") id: String): Patient
    @POST("patients/{id}/records") suspend fun postRecord(@Path("id") patientId: String, @Body payload: RecordPayload): Response<RehabRecord>
    @Multipart @POST("records/{record_id}/video") suspend fun postVideo(@Path("record_id") recordId: String, @Part video: MultipartBody.Part): Response<Unit>
    @GET("records/{record_id}/feedback") suspend fun getFeedback(@Path("record_id") recordId: String): Feedback
}
