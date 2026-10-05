package com.tom.toshibaremote.data

import android.content.Context
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo
import org.bouncycastle.cert.X509v3CertificateBuilder
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import java.io.File
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.Date

/** Persistent mTLS identity used by Android TV Remote v2. */
class CertManager(
    context: Context,
    profile: String = "toshiba"
) {
    private val isCellcom = profile.equals("cellcom", ignoreCase = true)
    private val storeFile = File(
        context.filesDir,
        if (isCellcom) "tom_cellcom_client.p12" else "tom_toshiba_client.p12"
    )
    private val alias = if (isCellcom) "tom-cellcom-remote" else "tom-toshiba-remote"
    private val password = "tom-local-remote".toCharArray()

    lateinit var keyStore: KeyStore
        private set
    lateinit var certificate: X509Certificate
        private set
    lateinit var privateKey: PrivateKey
        private set

    @Synchronized
    fun ensureLoaded() {
        if (::keyStore.isInitialized) return
        if (storeFile.exists() && load()) return
        generate()
    }

    private fun load(): Boolean = runCatching {
        val ks = KeyStore.getInstance("PKCS12")
        storeFile.inputStream().use { ks.load(it, password) }
        keyStore = ks
        certificate = ks.getCertificate(alias) as X509Certificate
        privateKey = ks.getKey(alias, password) as PrivateKey
    }.isSuccess

    private fun generate() {
        val generator = KeyPairGenerator.getInstance("RSA")
        generator.initialize(2048, SecureRandom())
        val pair = generator.generateKeyPair()
        val subject = X500Name(
            if (isCellcom) "CN=TomCellcomRemote" else "CN=TomToshibaRemote"
        )
        val now = System.currentTimeMillis()
        val builder = X509v3CertificateBuilder(
            subject,
            BigInteger(64, SecureRandom()),
            Date(now - 60_000L),
            Date(now + 10L * 365 * 24 * 60 * 60 * 1000),
            subject,
            SubjectPublicKeyInfo.getInstance(pair.public.encoded)
        )
        val cert = JcaX509CertificateConverter().getCertificate(
            builder.build(JcaContentSignerBuilder("SHA256withRSA").build(pair.private))
        )
        val ks = KeyStore.getInstance("PKCS12")
        ks.load(null, null)
        ks.setKeyEntry(alias, pair.private, password, arrayOf(cert))
        storeFile.outputStream().use { ks.store(it, password) }
        keyStore = ks
        certificate = cert
        privateKey = pair.private
    }

    fun keyPassword(): CharArray = password.copyOf()
}
