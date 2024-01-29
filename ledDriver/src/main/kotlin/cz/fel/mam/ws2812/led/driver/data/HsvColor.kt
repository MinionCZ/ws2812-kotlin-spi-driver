package cz.fel.mam.ws2812.led.driver.data

import kotlin.math.abs


class HsvColor(h: Double, s: Double, v: Double) : Color {

    val h: Double
    val s: Double
    val v: Double

    init {
        this.h = checkHueRange(h, "Hue is out of range from 0 to 360, but was $h")
        this.s =
            checkSaturationAndValueColorRange(s, "Saturation needs to be in range from 0 to 1, but was $s")
        this.v = checkSaturationAndValueColorRange(v, "Value needs to be in range from 0 to 1, but was $v")
    }

    private fun checkSaturationAndValueColorRange(color: Double, errorMessage: String): Double {
        require(color in SATURATION_AND_VALUE_RANGE) {
            errorMessage
        }
        return color
    }

    private fun checkHueRange(hue: Double, errorMessage: String): Double {
        require(hue in HUE_RANGE) {
            errorMessage
        }
        return hue
    }

    fun createColorWithUpdatedValuesBy(h: Double, s: Double, v: Double, allowHueModulation: Boolean = false): HsvColor {
        val newS = checkSaturationAndValueColorRange(
            this.s + s,
            "Sum of old saturation (${this.s}) and passed value ($s) is not in range from 0 to 1"
        )
        val newV = checkSaturationAndValueColorRange(
            this.v + v, "Sum of old value (${this.v}) and new value ($v) is not in range from 0 to 1"
        )
        val newH = if (allowHueModulation) checkHueWhenModulationIsAllowed(h)
        else checkHueRange(
            this.h + h,
            "Sum of hue value (${this.h}) and passedValue ($h) is out of range from 0 to 360"
        )
        return HsvColor(newH, newS, newV)
    }


    private fun checkHueWhenModulationIsAllowed(hueAddition: Double): Double {
        val newHue = this.h + hueAddition
        require(newHue >= HUE_MIN_VALUE) {
            "Sum of hue value (${this.h}) and passedValue ($hueAddition) is lower than 0"
        }
        return newHue.mod(HUE_PERIOD)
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


    fun calculateDifferenceBetweenColors(other: HsvColor): HsvColor {
        val saturation = this.s - other.s
        val value = this.v - other.v
        val hue = this.h - other.h
        val inverseHue = this.h + HUE_PERIOD - other.h
        return if (abs(inverseHue) < abs(hue)) {
            HsvColor(h = inverseHue, s = saturation, v = value)
        } else {
            HsvColor(h = hue, s = saturation, v = value)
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


    companion object {
        private val SATURATION_AND_VALUE_RANGE = 0.0..1.0
        private const val HUE_PERIOD = 360.0
        private const val HUE_MIN_VALUE = 0.0
        private val HUE_RANGE = HUE_MIN_VALUE..<HUE_PERIOD
    }

}