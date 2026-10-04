package com.tom.toshibaremote.protocol

import java.io.ByteArrayOutputStream
import java.io.InputStream

/** Minimal protobuf wire codec: varint + length-delimited fields. */
object Proto {
    fun varint(value: Long): ByteArray {
        var v = value
        val out = ByteArrayOutputStream()
        while (v and -128L != 0L) {
            out.write(((v and 0x7F) or 0x80).toInt())
            v = v ushr 7
        }
        out.write(v.toInt())
        return out.toByteArray()
    }

    fun fieldVarint(field: Int, value: Long) = varint((field.toLong() shl 3)) + varint(value)
    fun fieldBytes(field: Int, value: ByteArray) = varint((field.toLong() shl 3) or 2) + varint(value.size.toLong()) + value
    fun fieldString(field: Int, value: String) = fieldBytes(field, value.toByteArray(Charsets.UTF_8))
    fun fieldMessage(field: Int, value: ByteArray) = fieldBytes(field, value)
    fun frame(payload: ByteArray) = varint(payload.size.toLong()) + payload

    fun readFrame(input: InputStream): ByteArray {
        val size = readVarint(input).toInt()
        require(size in 0..1_048_576) { "Invalid message size: $size" }
        val data = ByteArray(size)
        var offset = 0
        while (offset < size) {
            val count = input.read(data, offset, size - offset)
            if (count <= 0) error("TV closed the connection")
            offset += count
        }
        return data
    }

    fun readVarint(input: InputStream): Long {
        var value = 0L
        var shift = 0
        while (shift <= 63) {
            val b = input.read()
            if (b < 0) error("TV closed the connection")
            value = value or ((b and 0x7F).toLong() shl shift)
            if (b and 0x80 == 0) return value
            shift += 7
        }
        error("Malformed varint")
    }

    data class Field(val number: Int, val wire: Int, val varint: Long? = null, val bytes: ByteArray? = null)

    fun fields(message: ByteArray): List<Field> {
        val result = mutableListOf<Field>()
        var pos = 0
        fun localVarint(): Long {
            var value = 0L
            var shift = 0
            while (pos < message.size && shift <= 63) {
                val b = message[pos++].toInt() and 0xFF
                value = value or ((b and 0x7F).toLong() shl shift)
                if (b and 0x80 == 0) return value
                shift += 7
            }
            error("Malformed protobuf")
        }
        while (pos < message.size) {
            val tag = localVarint()
            val num = (tag ushr 3).toInt()
            val wire = (tag and 7).toInt()
            when (wire) {
                0 -> result += Field(num, wire, varint = localVarint())
                2 -> {
                    val len = localVarint().toInt()
                    require(len >= 0 && pos + len <= message.size)
                    result += Field(num, wire, bytes = message.copyOfRange(pos, pos + len))
                    pos += len
                }
                1 -> { pos += 8; require(pos <= message.size) }
                5 -> { pos += 4; require(pos <= message.size) }
                else -> error("Unsupported protobuf wire type: $wire")
            }
        }
        return result
    }

    fun hasField(message: ByteArray, number: Int) = fields(message).any { it.number == number }
    fun bytes(message: ByteArray, number: Int) = fields(message).firstOrNull { it.number == number }?.bytes
    fun number(message: ByteArray, number: Int) = fields(message).firstOrNull { it.number == number }?.varint
}
