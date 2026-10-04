package com.tom.toshibaremote.protocol

import com.tom.toshibaremote.data.CertManager
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.X509TrustManager

class TlsFactory(private val certs: CertManager) {
    fun connect(host: String, port: Int): SSLSocket {
        certs.ensureLoaded()
        val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
        kmf.init(certs.keyStore, certs.keyPassword())
        val trustManager = object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) = Unit
            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) = Unit
            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
        }
        val context = SSLContext.getInstance("TLS")
        context.init(kmf.keyManagers, arrayOf(trustManager), SecureRandom())
        return (context.socketFactory.createSocket(host, port) as SSLSocket).apply {
            soTimeout = 12_000
            useClientMode = true
            startHandshake()
        }
    }
}
