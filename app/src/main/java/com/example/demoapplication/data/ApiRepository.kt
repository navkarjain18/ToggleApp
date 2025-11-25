package com.example.demoapplication.data

import com.example.demoapplication.models.AgentStatus
import com.example.demoapplication.models.JarActionResponse
import javax.inject.Inject

class ApiRepository @Inject constructor(private val apiService: ApiService) {

    suspend fun getAgentStatus(userId: String): AgentStatus {
        return apiService.getAgentStatus(userId)
    }

    suspend fun startJar(jarName: String, userId: String): JarActionResponse {
        return apiService.startJar(jarName, userId)
    }

    suspend fun stopJar(jarName: String, userId: String): JarActionResponse {
        return apiService.stopJar(jarName, userId)
    }
}