package cz.fel.mam.ws2812.led.driver.data

import cz.fel.mam.ws2812.led.driver.spi.SpiBitsRepresentation


internal object ColorConstants {

    const val LAST_BIT_MASK = 0b01
    const val PRE_LAST_BIT_MASK = 0b10
    const val SPI_BYTES_PER_COLOR = 4
}


internal interface Color {
    fun serializeForSpi(): List<Int>
    fun mapColorValueToSpiPayload(payloadInRgb: Int): List<Int> {
        var colorValue = payloadInRgb
        return List(ColorConstants.SPI_BYTES_PER_COLOR) {
            val preLastBitValue = (colorValue and ColorConstants.PRE_LAST_BIT_MASK) shr 1
            val preLastBitSpiValue = SpiBitsRepresentation.fromBitValue(preLastBitValue)
            val lastBitValue = colorValue and ColorConstants.LAST_BIT_MASK
            var representation = preLastBitSpiValue.representation shl 4
            representation += SpiBitsRepresentation.fromBitValue(lastBitValue).representation
            colorValue = colorValue shr 2
            representation
        }
    }
}



