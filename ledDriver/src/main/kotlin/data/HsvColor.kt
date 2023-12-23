package data


class HsvColor(h: Double, s: Double, v: Double) : Color {

    val h: Double
    val s: Double
    val v: Double

    init {
        this.h = checkColorRange(h, HUE_RANGE, "Hue needs to be in range from 0 to 360, but was $h")
        this.s =
            checkColorRange(s, SATURATION_AND_VALUE_RANGE, "Saturation needs to be in range from 0 to 1, but was $s")
        this.v = checkColorRange(v, SATURATION_AND_VALUE_RANGE, "Value needs to be in range from 0 to 1, but was $v")
    }

    private fun checkColorRange(color: Double, range: ClosedFloatingPointRange<Double>, errorMessage: String): Double {
        require(color in range) {
            errorMessage
        }
        return color
    }


    fun createColorWithUpdatedValuesBy(h: Double, s: Double, v: Double, allowHueModulation: Boolean = false): HsvColor {
        val newS = checkColorRange(
            this.s + s,
            SATURATION_AND_VALUE_RANGE,
            "Sum of old saturation (${this.s}) and passed value ($s) is not in range from 0 to 1"
        )
        val newV = checkColorRange(
            this.v + v, SATURATION_AND_VALUE_RANGE,
            "Sum of old value (${this.v}) and new value ($v) is not in range from 0 to 1"
        )
        val newH = if (allowHueModulation) checkHueWhenModulationIsAllowed(h)
        else checkColorRange(this.h + h, HUE_RANGE, "Sum of hue value (${this.h}) and passedValue ($h) is lower than 0")
        return HsvColor(newH, newS, newV)
    }


    private fun checkHueWhenModulationIsAllowed(hueAddition: Double): Double {
        val newHue = this.h + hueAddition
        require(newHue >= HUE_MIN_VALUE) {
            "Sum of hue value (${this.h}) and passedValue ($hueAddition) is lower than 0"
        }
        return newHue.mod(HUE_PERIOD)
    }




    override fun serializeForSpi(): List<Int> {
        TODO("Not yet implemented")
    }


    companion object {
        private val SATURATION_AND_VALUE_RANGE = 0.0..1.0
        private const val HUE_PERIOD = 360.0
        private const val HUE_MIN_VALUE = 0.0
        private val HUE_RANGE = HUE_MIN_VALUE..HUE_PERIOD
    }

}