package cz.fel.mam.ws2812.web

import cz.fel.mam.ws2812.led.driver.data.RgbColor
import cz.fel.mam.ws2812.led.driver.spi.SpiWrapper

fun main() {
    val spiWrapper = SpiWrapper("/dev/spidev1.0")

    for(i in 0..10){
        val colors = List(51){ index ->
            RgbColor(0, 0, index)
        }
        val payload = colors.map { it.serializeForSpi().map { serData -> serData.toByte() } }.flatten().toByteArray()
        spiWrapper.write(payload)
        Thread.sleep(1000);
        val emptyColor = RgbColor(0, 0, 0)
        val emptyColorPayload = emptyColor.serializeForSpi().map { it.toByte() }.toByteArray()
        spiWrapper.write(emptyColorPayload)
        Thread.sleep(1000);
    }

    println("Hello World!")
}