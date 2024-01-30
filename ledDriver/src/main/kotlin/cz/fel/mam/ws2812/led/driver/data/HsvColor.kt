package cz.fel.mam.ws2812.led.driver.data

import kotlin.math.abs


class HsvColor(h: Double, s: Double, v: Double) : Color {

    val h: Double
    val s: Double
    val v: Double

    init {
        this.h = h.checkIfValueIsInRange(HUE_RANGE, "Hue is out of range from 0 to 360, but was $h")
        this.s = s.checkIfValueIsInRange(
            SATURATION_AND_VALUE_RANGE,
            "Saturation needs to be in range from 0 to 1, but was $s"
        )
        this.v =
            v.checkIfValueIsInRange(SATURATION_AND_VALUE_RANGE, "Value needs to be in range from 0 to 1, but was $v")
    }

    private fun Double.checkIfValueIsInRange(range: ClosedRange<Double>, errorMessage: String): Double {
        require(this in range) {
            errorMessage
        }
        return this
    }

    /**
     * Creates new instance of Hsv color with updated attributes. New attributes are checked if they are in correct hsv range
     */
    fun createColorWithUpdatedValuesBy(h: Double, s: Double, v: Double, allowHueModulation: Boolean = false): HsvColor {
        val newS = this.s.plus(s).checkIfValueIsInRange(
            SATURATION_AND_VALUE_RANGE,
            "Sum of old saturation (${this.s}) and passed value ($s) is not in range from 0 to 1"
        )
        val newV = this.v.plus(v).checkIfValueIsInRange(
            SATURATION_AND_VALUE_RANGE, "Sum of old value (${this.v}) and new value ($v) is not in range from 0 to 1"
        )
        val newH = if (allowHueModulation) {
            this.h.plus(h).mod(HUE_PERIOD)
        } else {
            this.h.plus(h).checkIfValueIsInRange(
                HUE_RANGE,
                "Sum of hue value (${this.h}) and passedValue ($h) is out of range from 0 to 360"
            )
        }
        return HsvColor(newH, newS, newV)
    }


    /**
     * Creates new instance of Hsv color with updated attributes. New attributes are automatically capped to fit into nearest
     * hsv boundary. This is usefull when you expect that you operations can have some minor rounding problems
     */
    fun createColorWithChangedCappedValuesBy(
        h: Double,
        s: Double,
        v: Double,
        allowHueModulation: Boolean = false
    ): HsvColor {
        val newS = this.s.plus(s).capToBoundaries(SATURATION_AND_VALUE_RANGE)
        val newV = this.v.plus(v).capToBoundaries(SATURATION_AND_VALUE_RANGE)
        val newH = if (allowHueModulation) {
            (this.h + h).mod(HUE_PERIOD)
        } else {
            this.h.plus(h).capToBoundaries(HUE_RANGE)
        }
        return HsvColor(newH, newS, newV)
    }


    private fun Double.capToBoundaries(boundaries: ClosedRange<Double>): Double = when {
        this in boundaries -> this
        this < boundaries.start -> boundaries.start
        else -> boundaries.endInclusive
    }

    fun toRgbColor(): RgbColor {
        val c = v * s
        val x = c * (1 - abs((h / 60.0).mod(2.0) - 1))
        val m = v - c
        val (redCoef, greenCoef, blueCoef) = calculateRgbCoefficients(c, x)
        val r = ((redCoef + m) * RgbColor.MAX_RGB_VALUE).toInt()
        val g = ((greenCoef + m) * RgbColor.MAX_RGB_VALUE).toInt()
        val b = ((blueCoef + m) * RgbColor.MAX_RGB_VALUE).toInt()
        return RgbColor(r, g, b)
    }


    fun calculateDifferenceBetweenColors(other: HsvColor): ColorDifference {
        val saturation = (this.s - other.s) * -1.0
        val value = (this.v - other.v) * -1.0
        val hue = (this.h - other.h) * -1.0
        val inverseHue = this.h + HUE_PERIOD - other.h
        return if (abs(inverseHue) < abs(hue)) {
            ColorDifference(hueDifference = inverseHue, saturationDifference = saturation, valueDifference = value)
        } else {
            ColorDifference(hueDifference = hue, saturationDifference = saturation, valueDifference = value)
        }
    }


    private fun calculateRgbCoefficients(c: Double, x: Double): Triple<Double, Double, Double> =
        when (h) {
            in 0.0..<60.0 -> Triple(c, x, 0.0)
            in 60.0..<120.0 -> Triple(x, c, 0.0)
            in 120.0..<180.0 -> Triple(0.0, c, x)
            in 180.0..<240.0 -> Triple(0.0, x, c)
            in 240.0..300.0 -> Triple(x, 0.0, c)
            in 300.0..<360.0 -> Triple(c, 0.0, x)
            else -> error("Unreachable state was reached inside calculateRgbCoefficients")
        }


    override fun serializeForSpi(): List<Byte> = toRgbColor().serializeForSpi()
    override fun toString(): String {
        return "HsvColor(h=$h, s=$s, v=$v)"
    }


    data class ColorDifference(val hueDifference: Double, val saturationDifference: Double, val valueDifference: Double)


    companion object {
        val SATURATION_AND_VALUE_RANGE = 0.0..1.0
        private const val HUE_PERIOD = 360.0
        val HUE_RANGE = 0.0..359.999
    }


}