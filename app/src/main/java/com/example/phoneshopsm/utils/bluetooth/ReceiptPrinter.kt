package com.example.phoneshopsm.utils.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import java.io.IOException
import java.io.OutputStream
import java.util.*

/**
 * Utility for handling Bluetooth Thermal Printer integration.
 */
class ReceiptPrinter(private val context: Context) {

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothManager.adapter
    }

    private var socket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null
    private val uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB") // Standard Serial Port Service ID

    @SuppressLint("MissingPermission")
    fun getPairedDevices(): List<BluetoothDevice> {
        return bluetoothAdapter?.bondedDevices?.toList() ?: emptyList()
    }

    @SuppressLint("MissingPermission")
    fun connect(deviceAddress: String): Boolean {
        return try {
            val device = bluetoothAdapter?.getRemoteDevice(deviceAddress)
            socket = device?.createRfcommSocketToServiceRecord(uuid)
            socket?.connect()
            outputStream = socket?.outputStream
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    fun disconnect() {
        try {
            outputStream?.close()
            socket?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun printText(text: String) {
        try {
            outputStream?.write(text.toByteArray(Charsets.UTF_8))
            outputStream?.flush()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    // ESC/POS Commands
    fun printNewLine() = printText("\n")
    
    fun setBold(on: Boolean) {
        val cmd = if (on) byteArrayOf(0x1B, 0x45, 0x01) else byteArrayOf(0x1B, 0x45, 0x00)
        outputStream?.write(cmd)
    }

    fun setAlignCenter() {
        outputStream?.write(byteArrayOf(0x1B, 0x61, 0x01))
    }

    fun setAlignLeft() {
        outputStream?.write(byteArrayOf(0x1B, 0x61, 0x00))
    }

    fun setFontSize(size: Int) {
        // 0: Small, 1: Normal, 2: Large
        val cmd = when(size) {
            0 -> byteArrayOf(0x1D, 0x21, 0x00)
            2 -> byteArrayOf(0x1D, 0x21, 0x11)
            else -> byteArrayOf(0x1D, 0x21, 0x00)
        }
        outputStream?.write(cmd)
    }
}
