package cz.fel.mam.ws2812.web

import cz.fel.mam.ws2812.led.driver.spi.SpiWrapper

fun main() {
    val spiWrapper = SpiWrapper("/dev/spidev1.0")

    val payload = ByteArray(12){
        (0b11101110).toByte()
    }
    spiWrapper.write(payload)
    println("Hello World!")
}