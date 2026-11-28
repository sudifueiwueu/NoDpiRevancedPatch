package app.revanced.patches.nodpi

import android.content.Context
import java.net.InetSocketAddress
import java.net.Proxy

object ProxyManager {
    private var proxy: Proxy? = null
    private var proxyServer: NoDpiProxyServer? = null
    private val proxyPort = 8881
    
    fun start(context: Context, mode: BypassMode) {
        try {
            // Запускаем локальный прокси-сервер
            proxyServer = NoDpiProxyServer(proxyPort, mode)
            proxyServer?.start()
            
            // Создаём объект Proxy для Cronet
            proxy = Proxy(Proxy.Type.HTTP, InetSocketAddress("127.0.0.1", proxyPort))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun stop(context: Context) {
        proxyServer?.stop()
        proxyServer = null
        proxy = null
    }
    
    fun getProxy(): Proxy? = proxy
}
