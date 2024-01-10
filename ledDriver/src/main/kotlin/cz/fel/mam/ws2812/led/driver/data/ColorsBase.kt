package cz.fel.mam.ws2812.led.driver.data

import cz.fel.mam.ws2812.led.driver.spi.SpiBitsRepresentation


internal object ColorConstants {

    const val LAST_BIT_MASK = 0b01
    const val SPI_BYTES_PER_COLOR = 4
}


internal interface Color {
    fun serializeForSpi(): List<Byte>
    fun mapColorValueToSpiPayload(payloadInRgb: Int): List<Byte> {
        var colorValue = payloadInRgb
        return List(ColorConstants.SPI_BYTES_PER_COLOR) {
            val lastBitValue = colorValue.getLowestBitSpiRepresentation()
            colorValue = colorValue.shr(1)
            val preLastBitValue = colorValue.getLowestBitSpiRepresentation()
            colorValue = colorValue.shr(1)
            combineSpiBitsRepresentationsIntoByte(preLastBitValue, lastBitValue)
        }.reversed()
    }
}

private fun Int.getLowestBitSpiRepresentation(): SpiBitsRepresentation =
    SpiBitsRepresentation.fromBitValue(this and ColorConstants.LAST_BIT_MASK)

private fun combineSpiBitsRepresentationsIntoByte(
    preLastBitRepresentation: SpiBitsRepresentation,
    lastBitRepresentation: SpiBitsRepresentation
) = preLastBitRepresentation
    .representation.shl(4)
    .plus(lastBitRepresentation.representation)
    .toByte()


