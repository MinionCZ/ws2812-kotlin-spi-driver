package cz.fel.mam.ws2812.led.driver.spi

import java.io.FileNotFoundException
import java.io.FileOutputStream

internal class SpiWrapper(val spiDeviceName: String) {

    private val spiDeviceOutputStream: FileOutputStream
    init {
        require(spiDeviceName.isNotBlank()){
            "SpiDeviceName cannot be blank or empty"
        }
        spiDeviceOutputStream = try {
            FileOutputStream(spiDeviceName)
        } catch (e: FileNotFoundException){
            throw IllegalArgumentException("Device on path $spiDeviceName not found")
        }

    }


}