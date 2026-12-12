package com.messenger.app.data.local

import android.content.Context
import android.os.Build
import me.leolin.shortcutbadger.ShortcutBadger

/**
 * Бейдж на иконке Caducei: 18, 99+ и т.д.
 * 1) Android 8+ стандарт — NotificationCompat.setNumber() (Pixel/OnePlus)
 * 2) ShortcutBadger fallback — Xiaomi/MIUI, Samsung TouchWiz, Huawei EMUI, Oppo/Vivo/Realme
 * Вызывается и из FCM пуша и при открытии списка чатов (очистка).
 */
object BadgeHelper {

    fun apply(context: Context, count: Int) {
        val c = count.coerceAtLeast(0)
        try {
            // Xiaomi требует также notification, но мы уже шлем пуш — тут просто ставим число на лаунчер
            ShortcutBadger.applyCount(context, c)
        } catch (_: Exception) {}

        // Android 8+ дополнительно — если есть активные уведомления, обновим их number
        // (основной бейдж ставится в MessengerFirebaseService через setNumber, тут страховка)
        try {
            if (c == 0) {
                // сброс — убираем все наши message-нотификации
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    nm?.activeNotifications?.forEach { sbn ->
                        if (sbn.notification.channelId == com.messenger.app.MessengerFirebaseService.CHANNEL_ID) {
                            nm.cancel(sbn.id)
                        }
                    }
                }
                ShortcutBadger.removeCount(context)
            }
        } catch (_: Exception) {}
    }

    fun increment(context: Context, delta: Int = 1) {
        try {
            val cur = try { ShortcutBadger.applyCount(context, delta) } catch (_: Exception) {}
        } catch (_: Exception) {}
    }
}
