package cz.fel.mam.ws2812.web

import cz.fel.mam.ws2812.led.driver.spi.SpiWrapper

fun main() {
    val spiWrapper = SpiWrapper("/dev/spidev0.0")
    val bytes = listOf(
        (0b10001000).toByte(),
        (0b10001000).toByte(),
        (0b10001000).toByte(),
        (0b11101000).toByte(),
        (0b10001000).toByte(),
        (0b11101000).toByte(),
        (0b10001000).toByte(),
        (0b11101000).toByte(),
        (0b10001000).toByte(),
        (0b10001000).toByte(),
        (0b10001000).toByte(),
        (0b10001000).toByte()
    )
    val offBytes = List(4 * 3) {
        (0b10001000).toByte()
    }
    val payOff = listOf(offBytes, offBytes, offBytes, offBytes, offBytes).flatten().toByteArray()
    val pay = listOf(bytes, bytes, offBytes, bytes, bytes).flatten().toByteArray()

    while (true) {
        spiWrapper.write(pay)
        Thread.sleep(1000)
        spiWrapper.write(payOff)
        Thread.sleep(1000)
    }
}


fun getCorrectValue(value: Byte): Byte = if (value.toInt() == 0) 0b1000 else 0b1110
