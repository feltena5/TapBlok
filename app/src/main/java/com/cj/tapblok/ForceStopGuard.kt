package com.cj.tapblok

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

/**
 * Android disables "Force stop", "Clear storage" and direct uninstall for active device
 * admins. TapBlok requests no admin policies; it only needs that side effect, because a
 * force-stopped app cannot restart itself.
 */
class ForceStopGuard : DeviceAdminReceiver() {

    // Android doesn't let an app refuse deactivation, only show a warning first
    override fun onDisableRequested(context: Context, intent: Intent): CharSequence? =
        if (AppMonitoringService.isRunning) context.getString(R.string.force_stop_guard_disable_warning) else null

    companion object {
        private fun component(context: Context) = ComponentName(context, ForceStopGuard::class.java)

        private fun policyManager(context: Context) =
            context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

        fun isActive(context: Context): Boolean = policyManager(context).isAdminActive(component(context))

        fun activationIntent(context: Context): Intent =
            Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, component(context))
                .putExtra(
                    DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    context.getString(R.string.force_stop_guard_description)
                )

        fun deactivate(context: Context) = policyManager(context).removeActiveAdmin(component(context))
    }
}
