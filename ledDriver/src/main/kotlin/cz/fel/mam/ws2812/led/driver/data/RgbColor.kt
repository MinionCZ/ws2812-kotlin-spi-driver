package cz.fel.mam.ws2812.led.driver.data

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


    override fun serializeForSpi(): List<Byte> = listOf(
        mapColorValueToSpiPayload(g),
        mapColorValueToSpiPayload(r),
        mapColorValueToSpiPayload(b)
    ).flatten()

    fun toHsvColor(): HsvColor {
        val redCoef = calcualteColorCoeficient(r)
        val greenCoef = calcualteColorCoeficient(g)
        val blueCoef = calcualteColorCoeficient(b)
        val maxCoef = maxOf(redCoef, greenCoef, blueCoef)
        val minCoef = minOf(redCoef, greenCoef, blueCoef)
        val delta = maxCoef - minCoef
        val hue = calculateHue(redCoef, greenCoef, blueCoef, maxCoef, minCoef)
        val saturation = calculateSaturation(maxCoef, delta)
        return HsvColor(hue, saturation, maxCoef)
    }

    private fun calcualteColorCoeficient(value: Int): Double = value.toDouble() / MAX_RGB_VALUE.toDouble()

    private fun calculateHue(
        redCoef: Double,
        greenCoef: Double,
        blueCoef: Double,
        maxCoef: Double,
        minCoef: Double
    ): Double {
        val delta = maxCoef - minCoef
        val hue = when {
            delta == 0.0 -> 0.0
            maxCoef == redCoef -> greenCoef.minus(blueCoef).div(delta).mod(6.0)
            maxCoef == greenCoef -> blueCoef.minus(redCoef).div(delta).plus(2)
            maxCoef == blueCoef -> redCoef.minus(greenCoef).div(delta).plus(4)
            else -> error("Unreachable status reached in calculateHue")
        }
        return hue * 60.0
    }

    private fun calculateSaturation(maxCoef: Double, delta: Double): Double =
        if (maxCoef == 0.0) {
            0.0
        } else {
            delta / maxCoef
        }

    override fun toString(): String {
        return "RgbColor(r=$r, g=$g, b=$b)"
    }


    companion object {
        const val MAX_RGB_VALUE = 255
        val RGB_VALUE_RANGE = 0..MAX_RGB_VALUE
    }

}