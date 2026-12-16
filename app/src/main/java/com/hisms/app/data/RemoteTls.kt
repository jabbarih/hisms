package com.hisms.app.data

import android.content.Context
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import java.io.File
import java.math.BigInteger
import java.net.InetAddress
import java.net.ServerSocket
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.SecureRandom
import java.util.Date
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext

/**
 * HTTPS for the computer control. The certificate is made on the phone the first time,
 * is self-signed (no outside authority), and is kept only in the app's own storage.
 */
object RemoteTls {
    private const val ALIAS = "hisms"
    private val password = "hisms-local".toCharArray()

    private fun keystoreFile(context: Context) = File(context.filesDir, "remote.p12")

    private fun keyStore(context: Context): KeyStore {
        val file = keystoreFile(context)
        val ks = KeyStore.getInstance("PKCS12")
        if (file.exists()) {
            file.inputStream().use { ks.load(it, password) }
            return ks
        }
        val gen = KeyPairGenerator.getInstance("RSA")
        gen.initialize(2048)
        val pair = gen.generateKeyPair()
        val now = System.currentTimeMillis()
        val subject = X500Name("CN=Hisms local")
        val builder = JcaX509v3CertificateBuilder(
            subject,
            BigInteger.valueOf(now),
            Date(now - 86_400_000L),
            Date(now + 10L * 365 * 86_400_000L),
            subject,
            pair.public
        )
        val signer = JcaContentSignerBuilder("SHA256withRSA").build(pair.private)
        val cert = JcaX509CertificateConverter().getCertificate(builder.build(signer))
        ks.load(null, null)
        ks.setKeyEntry(ALIAS, pair.private, password, arrayOf(cert))
        file.outputStream().use { ks.store(it, password) }
        return ks
    }

    /** A TLS server socket on the given address and port. */
    fun serverSocket(context: Context, port: Int, host: String?): ServerSocket {
        val ks = keyStore(context)
        val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
        kmf.init(ks, password)
        val tls = SSLContext.getInstance("TLS")
        tls.init(kmf.keyManagers, null, SecureRandom())
        val address = host?.let { InetAddress.getByName(it) }
        return tls.serverSocketFactory.createServerSocket(port, 50, address)
    }
}
