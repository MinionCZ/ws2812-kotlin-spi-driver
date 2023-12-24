package cz.fel.mam.ws2812.led.driver.spi

internal enum class SpiBitsRepresentation(val representation: Int) {
    ONE(0b11111000),
    ZERO(0b11100000);

    companion object {
        fun fromBitValue(bitValue: Int): SpiBitsRepresentation = when (bitValue) {
            1 -> ONE
            0 -> ZERO
            else -> throw IllegalArgumentException("Passed value must be 0 or 1")
        }
    }
}