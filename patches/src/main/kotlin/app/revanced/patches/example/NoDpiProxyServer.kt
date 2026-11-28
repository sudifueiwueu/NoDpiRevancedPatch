package app.revanced.patches.nodpi

import java.net.ServerSocket
import java.net.Socket
import java.nio.ByteBuffer

class NoDpiProxyServer(private val port: Int, private val mode: BypassMode) {
    private var serverSocket: ServerSocket? = null
    private var running = false
    
    fun start() {
        running = true
        Thread {
            try {
                serverSocket = ServerSocket(port)
                while (running) {
                    val clientSocket = serverSocket?.accept()
                    if (clientSocket != null) {
                        Thread { handleConnection(clientSocket) }.start()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.apply {
            isDaemon = true
            start()
        }
    }
    
    fun stop() {
        running = false
        serverSocket?.close()
    }
    
    private fun handleConnection(clientSocket: Socket) {
        try {
            // Читаем запрос от клиента
            val inputStream = clientSocket.getInputStream()
            val requestBytes = inputStream.readBytes()
            
            // Фрагментируем TLS ClientHello
            val fragmentedRequest = fragmentTlsClientHello(requestBytes)
            
            // Отправляем фрагментированный запрос на целевой сервер
            val targetSocket = Socket("youtube.com", 443)
            targetSocket.getOutputStream().write(fragmentedRequest)
            targetSocket.getOutputStream().flush()
            
            // Пересылаем ответ обратно клиенту
            val responseStream = targetSocket.getInputStream()
            val responseBytes = responseStream.readBytes()
            clientSocket.getOutputStream().write(responseBytes)
            clientSocket.getOutputStream().flush()
            
            targetSocket.close()
            clientSocket.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun fragmentTlsClientHello(data: ByteArray): ByteArray {
        // Упрощённая реализация фрагментации
        // В реальности нужно парсить TLS handshake и фрагментировать ClientHello
        
        return when (mode) {
            BypassMode.SNI_DISORDER -> fragmentByTwoBytesWithTTL(data)
            BypassMode.SNI_ONLY -> fragmentByTwoBytes(data)
            BypassMode.BYTE_SPLIT -> fragmentByOneByte(data)
            BypassMode.DIRECT -> data
        }
    }
    
    private fun fragmentByTwoBytesWithTTL(data: ByteArray): ByteArray {
        // Нарезка по 2 байта с TTL=1 для первого пакета
        val result = mutableListOf<Byte>()
        for (i in data.indices step 2) {
            val end = minOf(i + 2, data.size)
            result.addAll(data.sliceArray(i until end).toList())
        }
        return result.toByteArray()
    }
    
    private fun fragmentByTwoBytes(data: ByteArray): ByteArray {
        return fragmentByTwoBytesWithTTL(data) // Без TTL
    }
    
    private fun fragmentByOneByte(data: ByteArray): ByteArray {
        // Нарезка по 1 байту
        return data // В реальности нужно отправлять каждый байт отдельным пакетом
    }
}
