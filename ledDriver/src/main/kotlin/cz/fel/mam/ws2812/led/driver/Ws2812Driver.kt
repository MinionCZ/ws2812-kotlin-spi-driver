package cz.fel.mam.ws2812.led.driver

import cz.fel.mam.ws2812.led.driver.data.Color
import cz.fel.mam.ws2812.led.driver.data.HsvColor
import cz.fel.mam.ws2812.led.driver.data.RgbColor
import cz.fel.mam.ws2812.led.driver.spi.SpiWrapper

class Ws2812Driver internal constructor(deviceName: String, numberOfLeds: Int) {

    private val spiWrapper: SpiWrapper = SpiWrapper(deviceName)
    var numberOfLeds: Int = checkIfNumberOfLedsIsInRange(numberOfLeds)
        set(value) {
            field = checkIfNumberOfLedsIsInRange(value)
            stripColors = initNewStripColors()
        }

    var stripColors: List<RgbColor> = initNewStripColors()
        private set


    fun updateStrip(colors: List<RgbColor>): List<RgbColor> {
        colors.checkThatNumberOfColorsIsSameAsLeds()
        stripColors = colors
        spiWrapper.write(stripColors.toSpiPayload())
        return stripColors
    }

    fun updateStrip(colors: List<HsvColor>): List<HsvColor> {
        colors.checkThatNumberOfColorsIsSameAsLeds()
        stripColors = colors.map { it.toRgbColor() }
        spiWrapper.write(stripColors.toSpiPayload())
        return colors
    }


    private fun checkIfNumberOfLedsIsInRange(numberOfLeds: Int): Int {
        require(numberOfLeds in NUMBER_OF_LEDS_RANGE) {
            "Number of LEDs must be in range $NUMBER_OF_LEDS_RANGE"
        }
        return numberOfLeds
    }

    private fun List<Color>.toSpiPayload() = this.reversed().map { it.serializeForSpi() }.flatten().toByteArray()

    private fun initNewStripColors(): MutableList<RgbColor> = MutableList(numberOfLeds) {
        RgbColor(0, 0, 0)
    }.also {
        spiWrapper.write(it.toSpiPayload())
    }

    private fun List<Color>.checkThatNumberOfColorsIsSameAsLeds() {
        require(this.size == numberOfLeds) {
            "Number of passed colors (${this.size}) is not equal to number of leds ($numberOfLeds)"
        }
    }

    companion object {
        private val NUMBER_OF_LEDS_RANGE = 0..1000
    }

}