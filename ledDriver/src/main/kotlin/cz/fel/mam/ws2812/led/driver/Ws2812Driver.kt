package cz.fel.mam.ws2812.led.driver

import cz.fel.mam.ws2812.led.driver.data.Color
import cz.fel.mam.ws2812.led.driver.data.RgbColor
import cz.fel.mam.ws2812.led.driver.spi.SpiWrapper

class Ws2812Driver internal constructor(deviceName: String, numberOfLeds: Int) {

    private val spiWrapper: SpiWrapper = SpiWrapper(deviceName)
    var numberOfLeds: Int = checkIfNumberOfLedsIsInRange(numberOfLeds)
        set(value) {
            field = checkIfNumberOfLedsIsInRange(value)
            stripColors = initNewStripColors()
        }

    private var stripColors: List<RgbColor> = initNewStripColors()

    init {
        spiWrapper.write(stripColors.toSpiPayload())
    }


    private fun checkIfNumberOfLedsIsInRange(numberOfLeds: Int): Int {
        require(numberOfLeds in NUMBER_OF_LEDS_RANGE) {
            "Number of LEDs must be in range $NUMBER_OF_LEDS_RANGE"
        }
        return numberOfLeds
    }
    private fun List<Color>.toSpiPayload() = this.reversed().map { it.serializeForSpi() }.flatten().toByteArray()
    private fun initNewStripColors(): List<RgbColor> = List(numberOfLeds) {
        RgbColor(0, 0, 0)
    }.also {
        spiWrapper.write(it.toSpiPayload())
    }

    companion object {
        private val NUMBER_OF_LEDS_RANGE = 0..1000
    }

}