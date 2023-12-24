package cz.fel.mam.ws2812.led.driver.data

import cz.fel.mam.ws2812.led.driver.spi.SpiBitsRepresentation


internal object ColorConstants {

    const val LAST_BIT_MASK = 0b01
    const val SPI_BYTES_PER_COLOR = 8
}


internal interface Color {
    fun serializeForSpi(): List<Int>
    fun mapColorValueToSpiPayload(payloadInRgb: Int): List<Int> {
        var colorValue = payloadInRgb
        return List(ColorConstants.SPI_BYTES_PER_COLOR) {
            val lastBitValue = colorValue and ColorConstants.LAST_BIT_MASK
            colorValue = colorValue shr 1
            SpiBitsRepresentation.fromBitValue(lastBitValue).representation
        }
    }
}



