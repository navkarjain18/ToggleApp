package com.example.demoapplication.network

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

class WsClient(
    private val serverUrl: String,
    private val listener: Listener
) {

    private var webSocket: WebSocket? = null

    fun connect() {
        val client = OkHttpClient()

        val request = Request.Builder()
            .url(serverUrl) // e.g., ws://192.168.1.25:8080
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {

            override fun onOpen(ws: WebSocket, response: Response) {
                listener.onConnected()
            }

            override fun onMessage(ws: WebSocket, text: String) {
                listener.onMessage(text)
            }

            override fun onClosing(ws: WebSocket, code: Int, reason: String) {
                listener.onClosing()
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                listener.onError(t)
            }
        })
    }

    fun send(message: String) {
        webSocket?.send(message)
    }

    fun disconnect() {
        webSocket?.close(1000, "Client closed")
    }

    interface Listener {
        fun onConnected()
        fun onMessage(message: String)
        fun onClosing()
        fun onError(error: Throwable)
    }
}
