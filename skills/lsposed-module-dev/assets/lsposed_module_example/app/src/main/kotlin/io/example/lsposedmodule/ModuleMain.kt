package io.example.lsposedmodule

import android.app.Activity
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface.HotReloadedParam
import io.github.libxposed.api.XposedModuleInterface.HotReloadingParam
import io.github.libxposed.api.XposedModuleInterface.ModuleLoadedParam
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam

class ModuleMain : XposedModule() {

    companion object {
        private const val TAG = "LSPosedExample"
        private const val TARGET_PACKAGE = "com.android.settings"
        private const val PREF_GROUP = "module_settings"
        private const val KEY_ENABLED = "enabled"
        private const val HOOK_ID_ACTIVITY_ON_CREATE = "settings_activity_on_create"
    }

    @Volatile
    private var featureEnabled = true

    // Keep a strong reference because remote SharedPreferences implementations may store listeners weakly.
    private var prefListener: SharedPreferences.OnSharedPreferenceChangeListener? = null

    override fun onModuleLoaded(param: ModuleLoadedParam) {
        log(
            Log.INFO,
            TAG,
            "Loaded in ${param.processName} on $frameworkName $frameworkVersion (API $apiVersion)",
        )
    }

    override fun onPackageReady(param: PackageReadyParam) {
        if (param.packageName != TARGET_PACKAGE || !param.isFirstPackage) {
            if (apiVersion >= XposedInterface.API_102) {
                detach()
            }
            return
        }

        if ((frameworkProperties and PROP_CAP_REMOTE) != 0L) {
            val prefs = getRemotePreferences(PREF_GROUP)
            featureEnabled = prefs.getBoolean(KEY_ENABLED, true)
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { sp, key ->
                if (key == null || key == KEY_ENABLED) {
                    featureEnabled = sp.getBoolean(KEY_ENABLED, true)
                }
            }
            prefListener = listener
            prefs.registerOnSharedPreferenceChangeListener(listener)
        }

        try {
            val activityClass = Class.forName("android.app.Activity", false, param.classLoader)
            val onCreate = activityClass.getDeclaredMethod("onCreate", Bundle::class.java)
            val builder = hook(onCreate)
            if (apiVersion >= XposedInterface.API_102) {
                builder.setId(HOOK_ID_ACTIVITY_ON_CREATE)
            }
            builder.intercept(createActivityOnCreateHooker("gen1"))
        } catch (t: Throwable) {
            log(Log.ERROR, TAG, "Failed to install hook in ${param.packageName}", t)
        }
    }

    override fun onHotReloading(param: HotReloadingParam): Boolean {
        // Store only classloader-neutral primitives/Strings across generations.
        param.setSavedInstanceState(featureEnabled)
        return true
    }

    override fun onHotReloaded(param: HotReloadedParam) {
        (param.savedInstanceState as? Boolean)?.let { featureEnabled = it }
        for (handle in param.oldHookHandles) {
            if (handle.id == HOOK_ID_ACTIVITY_ON_CREATE) {
                handle.replaceHook(createActivityOnCreateHooker("reloaded"))
            } else {
                handle.unhook()
            }
        }
    }

    private fun createActivityOnCreateHooker(generation: String): XposedInterface.Hooker =
        XposedInterface.Hooker { chain ->
            if (featureEnabled) {
                val activity = chain.thisObject as? Activity
                log(
                    Log.INFO,
                    TAG,
                    "[$generation] Activity.onCreate: ${activity?.javaClass?.name}",
                )
            }
            chain.proceed()
        }
}
