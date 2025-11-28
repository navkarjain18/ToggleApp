package com.example.demoapplication.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demoapplication.network.WsClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected

    private val _messages = MutableStateFlow<String?>(null)
    val messages: StateFlow<String?> = _messages

    private val wsClient: WsClient

    init {
        wsClient = WsClient(
            serverUrl = SERVER_URL,
            listener = object : WsClient.Listener {
                override fun onConnected() {
                    _isConnected.value = true
                    Log.d(TAG, "WebSocket Connected")
                }

                override fun onMessage(message: String) {
                    viewModelScope.launch {
                        _messages.value = message
                        Log.d(TAG, "Message received: $message")
                    }
                }

                override fun onClosing() {
                    _isConnected.value = false
                    Log.d(TAG, "WebSocket Closing")
                }

                override fun onError(error: Throwable) {
                    _isConnected.value = false
                    Log.e(TAG, "WebSocket Error", error)
                }
            }
        )
        wsClient.connect()
    }

    fun sendMessage(message: String) {
        if (_isConnected.value) {
            wsClient.send(message)
            Log.d(TAG, "Message sent: $message")
        } else {
            Log.w(TAG, "Message not sent. WebSocket not connected.")
        }
    }

    override fun onCleared() {
        Log.d(TAG, "Disconnecting WebSocket.")
        wsClient.disconnect()
        super.onCleared()
    }

    companion object {
        private const val TAG = "MainViewModel"
        // TODO: This should be moved to a more appropriate place like BuildConfig
        private const val SERVER_URL = "ws://10.81.0.131:8080"
    }
}
