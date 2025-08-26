package com.example.rtspvhal


import android.car.Car
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.content.Context
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

class VhalController(private val context: Context) {
    companion object {
        // TODO: Replace with your real property ID
        const val PROPERTY_ID: Int = 0x12345678.toInt()
    }


    private var car: Car? = null
    private var propMgr: CarPropertyManager? = null


    private val _events = Channel<CarPropertyValue<*>>(Channel.BUFFERED)
    val events: Flow<CarPropertyValue<*>> = _events.receiveAsFlow()


    fun connect(onReady: (() -> Unit)? = null) {
        car = Car.createCar(context, /* handler= */ null, object : Car.CarServiceLifecycleListener {
            override fun onLifecycleChanged(car: Car, ready: Boolean) {
                if (ready) {
                    propMgr = car.getCarManager(Car.PROPERTY_SERVICE) as CarPropertyManager
                    propMgr?.registerCallback(callback, PROPERTY_ID, CarPropertyManager.SENSOR_RATE_ONCHANGE)
                    onReady?.invoke()
                } else {
                    propMgr?.unregisterCallback(callback, PROPERTY_ID)
                    propMgr = null
                }
            }
        })
        car?.connect()
    }


    fun disconnect() {
        propMgr?.unregisterCallback(callback, PROPERTY_ID)
        propMgr = null
        car?.disconnect()
        car = null
    }


    private val callback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(value: CarPropertyValue<*>) {
            _events.trySend(value)
        }
        override fun onErrorEvent(propId: Int, zone: Int) {
// Log or handle errors if needed
        }
    }
}