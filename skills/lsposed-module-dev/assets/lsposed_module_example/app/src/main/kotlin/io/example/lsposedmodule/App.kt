package io.example.lsposedmodule

import android.app.Application
import io.github.libxposed.service.XposedService
import io.github.libxposed.service.XposedServiceHelper
import java.util.concurrent.CopyOnWriteArraySet

class App : Application(), XposedServiceHelper.OnServiceListener {

    companion object {
        const val PREF_GROUP = "module_settings"
        const val KEY_ENABLED = "enabled"

        @Volatile
        var currentService: XposedService? = null
            private set

        private val listeners = CopyOnWriteArraySet<ServiceListener>()

        fun addServiceListener(listener: ServiceListener) {
            listeners.add(listener)
            listener.onServiceChanged(currentService)
        }

        fun removeServiceListener(listener: ServiceListener) {
            listeners.remove(listener)
        }
    }

    fun interface ServiceListener {
        fun onServiceChanged(service: XposedService?)
    }

    override fun onCreate() {
        super.onCreate()
        // XposedProvider is Direct Boot aware; avoid accessing credential-protected storage here.
        XposedServiceHelper.registerListener(this)
    }

    override fun onServiceBind(service: XposedService) {
        currentService = service
        listeners.forEach { it.onServiceChanged(service) }
    }

    override fun onServiceDied(service: XposedService) {
        if (currentService === service) {
            currentService = null
            listeners.forEach { it.onServiceChanged(null) }
        }
    }
}
