package net.silentpixel.unhook.scan

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.provider.Telephony
import android.telecom.TelecomManager
import androidx.core.net.toUri
import kotlinx.serialization.Serializable

/**
 * A job on the phone that one app holds at a time. A Google app holding one weighs more in the
 * score than the same app merely installed: everything typed goes through the keyboard.
 */
@Serializable
enum class DefaultRole {
    KEYBOARD,
    BROWSER,
    LAUNCHER,
    SMS,
    PHONE,
}

/** Which app holds which default role right now. An interface so the rules can be tested. */
fun interface DefaultApps {
    /** Role to package name; a role nobody holds (or Android would not tell) is left out. */
    fun holders(): Map<DefaultRole, String>
}

/**
 * Reads the defaults from Android. None of these needs a permission: they are the same answers any
 * app gets when it asks who would open a link or which keyboard is selected.
 */
class AndroidDefaultApps(private val context: Context) : DefaultApps {

    override fun holders(): Map<DefaultRole, String> = buildMap {
        put(DefaultRole.KEYBOARD) {
            Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.DEFAULT_INPUT_METHOD,
                )
                ?.let(ComponentName::unflattenFromString)
                ?.packageName
        }
        put(DefaultRole.BROWSER) {
            // Any web address: the question is who opens a link, and nothing is opened.
            preferred(
                Intent(Intent.ACTION_VIEW, "http://example.com".toUri())
                    .addCategory(Intent.CATEGORY_BROWSABLE)
            )
        }
        put(DefaultRole.LAUNCHER) {
            preferred(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))
        }
        put(DefaultRole.SMS) { Telephony.Sms.getDefaultSmsPackage(context) }
        put(DefaultRole.PHONE) {
            context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage
        }
    }

    // Best effort per role: one refusal (a phone without telephony, a locked-down profile) must not
    // cost the scan the other answers.
    private fun MutableMap<DefaultRole, String>.put(role: DefaultRole, read: () -> String?) {
        val value =
            try {
                read()
            } catch (e: Exception) {
                null
            }
        value?.takeIf { it.isNotBlank() }?.let { put(role, it) }
    }

    /**
     * The app Android would open [intent] with. When the user has chosen no default, Android
     * answers with its own "open with" chooser, which is not an app that can handle the intent: so
     * the answer counts only when it is one of the apps that can.
     */
    private fun preferred(intent: Intent): String? {
        val packageManager = context.packageManager
        val answer =
            packageManager
                .resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
                ?.activityInfo
                ?.packageName ?: return null
        val candidates =
            packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY).map {
                it.activityInfo.packageName
            }
        return answer.takeIf { it in candidates }
    }
}
