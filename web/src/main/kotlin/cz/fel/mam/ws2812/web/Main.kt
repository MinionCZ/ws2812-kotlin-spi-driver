package cz.fel.mam.ws2812.web

import cz.fel.mam.ws2812.led.driver.Ws2812DriversManager
import cz.fel.mam.ws2812.led.driver.data.RgbColor

fun main() {
    val spiWrapper = Ws2812DriversManager.createDriverInstance("/dev/spidev0.0", 51)
    val colors = List(51) {
        RgbColor(0, (it + 1) * 5, 0)
    }

    val turnedOff = List(51) {
        RgbColor(0, 0, (it + 1) * 5)
    }

    while (true) {
        spiWrapper.updateStripColors(colors)
        Thread.sleep(1000)
        spiWrapper.updateStripColors(turnedOff)
        Thread.sleep(1000)
    }
}
