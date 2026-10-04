package com.tom.toshibaremote.protocol

import com.tom.toshibaremote.data.CertManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.security.interfaces.RSAPublicKey
import javax.net.ssl.SSLSocket

class PairingClient(
    private val certs: CertManager,
    private val tls: TlsFactory,
    private val clientName: String = "Tom's Toshiba Remote"
) {
    enum class State { IDLE, CONNECTING, WAITING_FOR_PIN, PAIRED, ERROR }

    data class Session(val socket: SSLSocket, val serverCertificate: X509Certificate)

    suspend fun begin(host: String): Session = withContext(Dispatchers.IO) {
        val socket = tls.connect(host, 6467)
        val serverCert = socket.session.peerCertificates.first() as X509Certificate

        send(socket.outputStream, outer(field = 10, payload = pairingRequest()))
        val ack = Proto.readFrame(socket.inputStream)
        require(Proto.hasField(ack, 11)) { "TV did not acknowledge pairing request" }

        send(socket.outputStream, outer(field = 20, payload = options()))
        val serverOptions = Proto.readFrame(socket.inputStream)
        require(Proto.hasField(serverOptions, 20)) { "TV did not return pairing options" }

        send(socket.outputStream, outer(field = 30, payload = configuration()))
        val configAck = Proto.readFrame(socket.inputStream)
        require(Proto.hasField(configAck, 31)) { "TV did not accept pairing configuration" }

        Session(socket, serverCert)
    }

    suspend fun finish(session: Session, pin: String) = withContext(Dispatchers.IO) {
        val clean = pin.trim().uppercase()
        require(clean.length == 6 && clean.all { it in "0123456789ABCDEF" }) {
            "Pairing code must be 6 hexadecimal characters"
        }
        certs.ensureLoaded()
        val digest = pairingDigest(certs.certificate, session.serverCertificate, clean)
        require((digest[0].toInt() and 0xFF) == clean.substring(0, 2).toInt(16)) {
            "The pairing code does not match this TV"
        }
        send(session.socket.outputStream, outer(field = 40, payload = Proto.fieldBytes(1, digest)))
        val secretAck = Proto.readFrame(session.socket.inputStream)
        require(Proto.hasField(secretAck, 41)) { "TV rejected the pairing code" }
        session.socket.close()
    }

    private fun outer(field: Int, payload: ByteArray): ByteArray =
        Proto.fieldVarint(1, 2) + Proto.fieldVarint(2, 200) + Proto.fieldMessage(field, payload)

    private fun pairingRequest() =
        Proto.fieldString(1, "atvremote") + Proto.fieldString(2, clientName)

    private fun encoding() = Proto.fieldVarint(1, 3) + Proto.fieldVarint(2, 6)

    private fun options() =
        Proto.fieldMessage(1, encoding()) + Proto.fieldVarint(3, 1)

    private fun configuration() =
        Proto.fieldMessage(1, encoding()) + Proto.fieldVarint(2, 1)

    private fun send(out: OutputStream, payload: ByteArray) {
        out.write(Proto.frame(payload))
        out.flush()
    }

    private fun pairingDigest(client: X509Certificate, server: X509Certificate, pin: String): ByteArray {
        val clientKey = client.publicKey as RSAPublicKey
        val serverKey = server.publicKey as RSAPublicKey
        val md = MessageDigest.getInstance("SHA-256")
        md.update(unsigned(clientKey.modulus.toByteArray()))
        md.update(unsigned(clientKey.publicExponent.toByteArray(), forceLeadingZeroNibble = true))
        md.update(unsigned(serverKey.modulus.toByteArray()))
        md.update(unsigned(serverKey.publicExponent.toByteArray(), forceLeadingZeroNibble = true))
        md.update(hex(pin.substring(2)))
        return md.digest()
    }

    private fun unsigned(bytes: ByteArray, forceLeadingZeroNibble: Boolean = false): ByteArray {
        val trimmed = if (bytes.size > 1 && bytes[0] == 0.toByte()) bytes.copyOfRange(1, bytes.size) else bytes
        if (!forceLeadingZeroNibble) return trimmed
        // Reference protocol encodes the public exponent as even-length uppercase hex (e.g. 010001).
        val hex = trimmed.joinToString("") { "%02X".format(it) }
        val normalized = if (hex.length % 2 == 0) hex else "0$hex"
        return hex(normalized)
    }

    private fun hex(value: String): ByteArray = ByteArray(value.length / 2) { i ->
        value.substring(i * 2, i * 2 + 2).toInt(16).toByte()
    }
}
