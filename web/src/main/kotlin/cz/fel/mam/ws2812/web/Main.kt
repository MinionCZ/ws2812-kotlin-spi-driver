package cz.fel.mam.ws2812.web

import cz.fel.mam.ws2812.led.driver.data.RgbColor
import cz.fel.mam.ws2812.led.driver.spi.SpiWrapper

fun main() {
    val spiWrapper = SpiWrapper("/dev/spidev0.0")
    val colors = List(51) {
        RgbColor(0, (it + 1) * 5, 0)
    }.map { it.serializeForSpi() }
        .flatten()
        .toByteArray()

    val turnedOff = List(51) {
        RgbColor(0, 0, 0)
    }.map { it.serializeForSpi() }
        .flatten()
        .toByteArray()

    while (true) {
        spiWrapper.write(colors)
        Thread.sleep(1000)
        spiWrapper.write(turnedOff)
        Thread.sleep(1000)
    }
}
