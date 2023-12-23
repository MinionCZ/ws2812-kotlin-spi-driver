package cz.fel.mam.ws2812.led.driver.spi

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import java.io.FileNotFoundException
import java.io.FileOutputStream
import com.sun.jna.Pointer
import java.io.FileDescriptor
import kotlin.reflect.KProperty1
import kotlin.reflect.jvm.isAccessible


//Todo handle visibility modifiers
class SpiWrapper(val spiDeviceName: String) {


    private val spiDeviceFd: Int
    private val spiDeviceOutputStream: FileOutputStream

    init {
        require(spiDeviceName.isNotBlank()) {
            "SpiDeviceName cannot be blank or empty"
        }
        spiDeviceOutputStream = try {
            FileOutputStream(spiDeviceName)
        } catch (e: FileNotFoundException) {
            throw IllegalArgumentException("Device on path $spiDeviceName not found")
        }
        spiDeviceFd = extractUnixFdFromFd(spiDeviceOutputStream.fd)
        initSpi(spiDeviceFd)
    }


    @Suppress("UNCHECKED_CAST")
    private fun extractUnixFdFromFd(fd: FileDescriptor): Int {
        val fdClass = fd::class
        val fdProperty = fdClass.members.first { it.name == "fd" } as KProperty1<Any, *>
        fdProperty.isAccessible = true
        return fdProperty.get(fd) as Int
    }

    private fun initSpi(fd: Int) {
        val spiFrequency: Pointer = Memory(Native.getNativeSize(Int::class.java).toLong())
        spiFrequency.setInt(0, SPI_SPEED_IN_HERTZ)
        check(C_STD_LIB.ioctl(fd, MEMORY_SPI_WR_MEMORY_ADDRESS, spiFrequency) == 0){
            throw IllegalStateException("Unable to set correct spi speed by ioctl")
        }
    }

    fun write(payload: ByteArray) {
        spiDeviceOutputStream.write(payload)
    }


    companion object {
        private val C_STD_LIB = Native.load("c", CStdLib::class.java) as CStdLib
        private const val SPI_SPEED_IN_HERTZ = 8_000_000
        private const val MEMORY_SPI_WR_MEMORY_ADDRESS = 1_074_031_364L
    }
}


private interface CStdLib : Library {
    fun ioctl(fd: Int, request: Long, pointer: Pointer): Int
    fun open(path: String, flags: Int): Int
    fun write(): Int
}