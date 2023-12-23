package data

class RgbColor(r: Int, g: Int, b: Int) : Color {
    val r: Int
    val g: Int
    val b: Int

    init {
        this.r = validateRgbParameter(r, "Value passed as red parameter must be in range 0..255")
        this.g = validateRgbParameter(g, "Value passed as green parameter must be in range 0..255")
        this.b = validateRgbParameter(b, "Value passed as blue parameter must be in range 0..255")
    }

    private fun validateRgbParameter(colorValue: Int, message: String): Int {
        require(colorValue in RGB_VALUE_RANGE) {
            throw IllegalArgumentException(message)
        }
        return colorValue
    }

    fun createColorWithUpdatedValuesBy(r: Int, g: Int, b: Int): RgbColor {
        val newR =
            validateRgbParameter(this.r + r, "Sum of current red (${this.r}) and new value ($r) is out of range 0..255")
        val newG = validateRgbParameter(
            this.g + g,
            "Sum of current green (${this.g}) and new value ($g) is out of range 0..255"
        )
        val newB = validateRgbParameter(
            this.b + b,
            "Sum of current blue (${this.b}) and new value ($b) is out of range 0..255"
        )
        return RgbColor(newR, newG, newB)
    }



    override fun serializeForSpi(): List<Int> = listOf(
        mapColorValueToSpiPayload(r),
        mapColorValueToSpiPayload(g),
        mapColorValueToSpiPayload(b)
    ).flatten()


    companion object {
        const val MAX_RGB_VALUE = 255
        val RGB_VALUE_RANGE = 0..MAX_RGB_VALUE

    }

}