package cz.fel.mam.ws2812.led.driver.spi

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.PointerType
import com.sun.jna.ptr.IntByReference
import java.io.FileDescriptor
import kotlin.reflect.KProperty1
import kotlin.reflect.jvm.isAccessible


//Todo handle visibility modifiers
class SpiWrapper(val spiDeviceName: String) {


    private val spiDeviceFd: Int

    init {
        require(spiDeviceName.isNotBlank()) {
            "SpiDeviceName cannot be blank or empty"
        }

        spiDeviceFd = C_STD_LIB.open(spiDeviceName, O_WRONLY)
        check(spiDeviceFd > 0) {
            "Error: spi fd is $spiDeviceFd"
        }
        println("Spi fd is $spiDeviceFd")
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
//        val spiFrequency: Pointer = Memory(Native.getNativeSize(Int::class.java).toLong())
        val speed = IntByReference(SPI_SPEED_IN_HERTZ)
//        spiFrequency.setInt(0, SPI_SPEED_IN_HERTZ)
        val retValue = C_STD_LIB.ioctl(fd, MEMORY_SPI_WR_MEMORY_ADDRESS, speed)
        check(retValue == 0) {
            throw IllegalStateException("Unable to set correct spi speed by ioctl. Return value was: $retValue. Errno was ${Native.getLastError()}")
        }
    }

    fun write(payload: ByteArray) {
        val retVal = C_STD_LIB.write(spiDeviceFd, payload, payload.size)
        println("Writing")
        check(retVal == payload.size) {
            "Error occurred during writing to spi value was $retVal"
        }
        println("Correctly sent $retVal")
    }


    companion object {
        private val C_STD_LIB = Native.load("c", CStdLib::class.java) as CStdLib
        private const val SPI_SPEED_IN_HERTZ = 8000000
        private const val MEMORY_SPI_WR_MEMORY_ADDRESS = 1_074_031_364
        private const val O_WRONLY = 1
    }
}


private interface CStdLib : Library {
    fun ioctl(fd: Int, request: Int, pointer: PointerType): Int
    fun open(path: String, flags: Int): Int
    fun write(fd: Int, data: ByteArray, len: Int): Int
}