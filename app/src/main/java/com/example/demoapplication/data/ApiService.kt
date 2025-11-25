package com.example.demoapplication.data

import com.example.demoapplication.models.AgentStatus
import com.example.demoapplication.models.JarActionResponse
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("/run/agent/status")
    suspend fun getAgentStatus(@Query("userId") userId: String): AgentStatus

    @POST("/run/jar/{jar_name}/start")
    suspend fun startJar(@Path("jar_name") jarName: String, @Query("userId") userId: String): JarActionResponse

    @POST("/run/jar/{jar_name}/stop")
    suspend fun stopJar(@Path("jar_name") jarName: String, @Query("userId") userId: String): JarActionResponse
}