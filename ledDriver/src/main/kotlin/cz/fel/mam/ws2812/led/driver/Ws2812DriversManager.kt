package cz.fel.mam.ws2812.led.driver

object Ws2812DriversManager {

    private val SPIDEV_DEVICE_PATH_REGEX = Regex.fromLiteral("^\\/dev\\/spidev[0-3]\\.[0-3]\$")


    private val driverInstances: MutableMap<String, Ws2812Driver> = mutableMapOf()


    fun createDriverInstance(deviceName: String, numberOfLeds: Int): Ws2812Driver {
        deviceName.checkDeviceNameStructure()
        check(!driverInstances.containsKey(deviceName)){
            "Instance of driver for device $deviceName already exists, use function getDriverInstance() to get instance"
        }
        val driver = Ws2812Driver(deviceName, numberOfLeds)
        driverInstances[deviceName] = driver
        return driver

    }


    fun getDriverInstance(deviceName: String): Ws2812Driver {
        deviceName.checkDeviceNameStructure()
        return driverInstances.getOrElse(deviceName) {
            throw IllegalStateException("Driver was not found by device name (${deviceName}), you must first create driver instance")
        }
    }


    private fun String.checkDeviceNameStructure() {
        require(SPIDEV_DEVICE_PATH_REGEX.matches(this)) {
            "Device name must be specified to match this regex ${SPIDEV_DEVICE_PATH_REGEX.toPattern()}"
        }
    }
}