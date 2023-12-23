package cz.fel.mam.ws2812.web

import cz.fel.mam.ws2812.led.driver.spi.SpiWrapper

fun main() {
    val spiWrapper = SpiWrapper("/dev/spidev1.0")
//    val spiWrapper = SpiWrapper("/dev/null")

    for(i in 0..10){
        val payload = ByteArray(24*51){
            (0b11111110).toByte()
        }
        spiWrapper.write(payload)
        Thread.sleep(1000);
        val payload2 = ByteArray(24*51){
            (0b10000000).toByte()
        }
        spiWrapper.write(payload2)
        Thread.sleep(1000);
    }

    println("Hello World!")
}