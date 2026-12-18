package org.telegram.ui.ActionBar;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.SparseIntArray;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessagesController;

/**
 * Material You: накладывает системные динамические цвета (Android 12+, API 31)
 * поверх цветов текущей темы Telegram. Роли соответствуют токенам Material 3:
 * primary / primaryContainer / surface / surfaceContainer / onSurface.
 * Светлая и тёмная схемы выбираются по {@link Theme#isCurrentThemeDark()}.
 */
public final class MaterialYou {

    public static final String PREF_KEY = "material_you";

    private MaterialYou() {
    }

    public static boolean isSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    public static boolean isEnabled() {
        if (!isSupported()) {
            return false;
        }
        SharedPreferences prefs = MessagesController.getGlobalMainSettings();
        return prefs.getBoolean(PREF_KEY, false);
    }

    public static void setEnabled(boolean enabled) {
        MessagesController.getGlobalMainSettings().edit().putBoolean(PREF_KEY, enabled).apply();
        Theme.refreshThemeColors();
    }

    /** Вызывается из {@link Theme#refreshThemeColors(boolean, boolean)} после подстановки акцента. */
    public static void apply(SparseIntArray colors, boolean dark) {
        if (!isEnabled() || colors == null) {
            return;
        }
        final Context context = ApplicationLoader.applicationContext;
        if (context == null) {
            return;
        }
        try {
            Palette p = new Palette(context, dark);

            // Поверхности
            put(colors, Theme.key_windowBackgroundWhite, p.surface);
            put(colors, Theme.key_windowBackgroundGray, p.surfaceContainer);
            put(colors, Theme.key_dialogBackground, p.surfaceContainerHigh);
            put(colors, Theme.key_dialogBackgroundGray, p.surfaceContainer);
            put(colors, Theme.key_chats_menuBackground, p.surface);
            put(colors, Theme.key_chat_messagePanelBackground, p.surfaceContainer);
            put(colors, Theme.key_divider, p.outlineVariant);

            // Верхняя панель
            put(colors, Theme.key_actionBarDefault, p.surface);
            put(colors, Theme.key_actionBarDefaultIcon, p.onSurface);
            put(colors, Theme.key_actionBarDefaultTitle, p.onSurface);
            put(colors, Theme.key_actionBarDefaultSubtitle, p.onSurfaceVariant);
            put(colors, Theme.key_actionBarDefaultSelector, ColorUtils.setAlphaComponent(p.onSurface, 0x1f));
            put(colors, Theme.key_actionBarActionModeDefault, p.surfaceContainerHigh);

            // Текст
            put(colors, Theme.key_windowBackgroundWhiteBlackText, p.onSurface);
            put(colors, Theme.key_windowBackgroundWhiteGrayText2, p.onSurfaceVariant);
            put(colors, Theme.key_chats_name, p.onSurface);
            put(colors, Theme.key_chats_message, p.onSurfaceVariant);
            put(colors, Theme.key_chats_date, p.onSurfaceVariant);

            // Акцент
            put(colors, Theme.key_windowBackgroundWhiteBlueHeader, p.primary);
            put(colors, Theme.key_windowBackgroundWhiteBlueText, p.primary);
            put(colors, Theme.key_windowBackgroundWhiteBlueButton, p.primary);
            put(colors, Theme.key_dialogTextBlue, p.primary);
            put(colors, Theme.key_dialogTextBlue2, p.primary);
            put(colors, Theme.key_dialogButton, p.primary);
            put(colors, Theme.key_switchTrackChecked, p.primary);
            put(colors, Theme.key_featuredStickers_addButton, p.primary);
            put(colors, Theme.key_chats_actionBackground, p.primaryContainer);
            put(colors, Theme.key_chats_actionPressedBackground, p.primary);
            put(colors, Theme.key_chats_actionIcon, p.onPrimaryContainer);
            put(colors, Theme.key_chats_unreadCounter, p.primary);
            put(colors, Theme.key_chats_unreadCounterText, p.onPrimary);
            put(colors, Theme.key_chats_verifiedBackground, p.primary);

            // Пузыри сообщений
            put(colors, Theme.key_chat_inBubble, p.surfaceContainerHigh);
            put(colors, Theme.key_chat_inBubbleSelected, p.surfaceContainerHighest);
            put(colors, Theme.key_chat_outBubble, p.primaryContainer);
            put(colors, Theme.key_chat_outBubbleSelected, p.primary);
            put(colors, Theme.key_chat_inReplyLine, p.primary);
            put(colors, Theme.key_chat_outReplyLine, p.onPrimaryContainer);
            put(colors, Theme.key_chat_outTimeText, p.onPrimaryContainer);
            put(colors, Theme.key_chat_outSentCheck, p.onPrimaryContainer);
            put(colors, Theme.key_chat_outLoader, p.primary);
            put(colors, Theme.key_chat_inLoader, p.primary);
            put(colors, Theme.key_chat_messageLinkIn, p.primary);
            put(colors, Theme.key_chat_messageLinkOut, p.onPrimaryContainer);
        } catch (Throwable ignore) {
            // Ресурсы system_* недоступны на этой прошивке — остаётся обычная тема.
        }
    }

    private static void put(SparseIntArray colors, int key, int color) {
        colors.put(key, color);
    }

    private static final class Palette {
        final int primary, onPrimary, primaryContainer, onPrimaryContainer;
        final int surface, surfaceContainer, surfaceContainerHigh, surfaceContainerHighest;
        final int onSurface, onSurfaceVariant, outlineVariant;

        Palette(Context c, boolean dark) {
            if (dark) {
                primary = c.getColor(android.R.color.system_accent1_200);
                onPrimary = c.getColor(android.R.color.system_accent1_800);
                primaryContainer = c.getColor(android.R.color.system_accent1_700);
                onPrimaryContainer = c.getColor(android.R.color.system_accent1_100);
                surface = c.getColor(android.R.color.system_neutral1_900);
                surfaceContainer = tone(c.getColor(android.R.color.system_neutral1_800), surface, 0.5f);
                surfaceContainerHigh = c.getColor(android.R.color.system_neutral1_800);
                surfaceContainerHighest = c.getColor(android.R.color.system_neutral1_700);
                onSurface = c.getColor(android.R.color.system_neutral1_100);
                onSurfaceVariant = c.getColor(android.R.color.system_neutral2_200);
                outlineVariant = c.getColor(android.R.color.system_neutral2_700);
            } else {
                primary = c.getColor(android.R.color.system_accent1_600);
                onPrimary = c.getColor(android.R.color.system_accent1_0);
                primaryContainer = c.getColor(android.R.color.system_accent1_100);
                onPrimaryContainer = c.getColor(android.R.color.system_accent1_900);
                surface = c.getColor(android.R.color.system_neutral1_10);
                surfaceContainer = c.getColor(android.R.color.system_neutral1_50);
                surfaceContainerHigh = c.getColor(android.R.color.system_neutral1_100);
                surfaceContainerHighest = c.getColor(android.R.color.system_neutral1_200);
                onSurface = c.getColor(android.R.color.system_neutral1_900);
                onSurfaceVariant = c.getColor(android.R.color.system_neutral2_700);
                outlineVariant = c.getColor(android.R.color.system_neutral2_200);
            }
        }

        private static int tone(int a, int b, float ratio) {
            return ColorUtils.blendARGB(b, a, ratio);
        }
    }
}
