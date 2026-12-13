package org.telegram.ui.Components;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;

import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.PathParser;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.ActionBar.Theme;

/**
 * Нижняя панель навигации в стиле Material 3 (NavigationBar):
 * иконка в «пилюле» активной вкладки, подпись под иконкой, бейдж непрочитанных на вкладке «Чаты».
 * Цвета берутся из текущей темы, поэтому панель автоматически подстраивается под Material You,
 * когда тема получает динамические цвета.
 */
public class BottomNavBar extends View implements NotificationCenter.NotificationCenterDelegate {

    public interface Delegate {
        void onTabClick(int tab);
    }

    public static final int TAB_CHATS = 0;
    public static final int TAB_CONTACTS = 1;
    public static final int TAB_CALLS = 2;
    public static final int TAB_SETTINGS = 3;
    public static final int TAB_COUNT = 4;

    private static final int BAR_HEIGHT_DP = 80;

    // Иконки Material Icons (Apache 2.0), сетка 24x24
    private static final String[] ICON_PATHS = {
            "M20,2H4C2.9,2 2,2.9 2,4v18l4,-4h14c1.1,0 2,-0.9 2,-2V4C22,2.9 21.1,2 20,2z",
            "M12,12c2.21,0 4,-1.79 4,-4s-1.79,-4 -4,-4 -4,1.79 -4,4 1.79,4 4,4zM12,14c-2.67,0 -8,1.34 -8,4v2h16v-2c0,-2.66 -5.33,-4 -8,-4z",
            "M6.62,10.79c1.44,2.83 3.76,5.14 6.59,6.59l2.2,-2.2c0.27,-0.27 0.67,-0.36 1.02,-0.24 1.12,0.37 2.33,0.57 3.57,0.57 0.55,0 1,0.45 1,1V20c0,0.55 -0.45,1 -1,1 -9.39,0 -17,-7.61 -17,-17 0,-0.55 0.45,-1 1,-1h3.5c0.55,0 1,0.45 1,1 0,1.25 0.2,2.45 0.57,3.57 0.11,0.35 0.03,0.74 -0.25,1.02l-2.2,2.2z",
            "M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94 0,-0.32 -0.02,-0.64 -0.07,-0.94l2.03,-1.58c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32c-0.12,-0.22 -0.37,-0.29 -0.59,-0.22l-2.39,0.96c-0.5,-0.38 -1.03,-0.7 -1.62,-0.94L14.4,2.81c-0.04,-0.24 -0.24,-0.41 -0.48,-0.41h-3.84c-0.24,0 -0.43,0.17 -0.47,0.41L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33c-0.22,-0.08 -0.47,0 -0.59,0.22L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48l2.03,1.58C4.84,11.36 4.8,11.69 4.8,12s0.02,0.64 0.07,0.94l-2.03,1.58c-0.18,0.14 -0.23,0.41 -0.12,0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.47,-0.41l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32c0.12,-0.22 0.07,-0.47 -0.12,-0.61l-2.01,-1.58zM12,15.6c-1.98,0 -3.6,-1.62 -3.6,-3.6s1.62,-3.6 3.6,-3.6 3.6,1.62 3.6,3.6 -1.62,3.6 -3.6,3.6z"
    };

    private final Path[] icons = new Path[TAB_COUNT];
    private final Path scratchPath = new Path();
    private final Matrix matrix = new Matrix();
    private final float[] progress = new float[TAB_COUNT];
    private final float[] animStart = new float[TAB_COUNT];
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint badgeTextPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private int selectedTab = TAB_CHATS;
    private int pressedTab = -1;
    private int unreadCount;
    private int account = -1;
    private Delegate delegate;
    private ValueAnimator animator;

    public BottomNavBar(Context context) {
        super(context);
        for (int i = 0; i < TAB_COUNT; i++) {
            icons[i] = PathParser.createPathFromPathData(ICON_PATHS[i]);
        }
        progress[selectedTab] = 1f;
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        badgeTextPaint.setTextAlign(Paint.Align.CENTER);
        badgeTextPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        setTag("yougram_bottom_nav"); // ненулевой tag: DrawerLayoutContainer не применяет к панели отступы окна
    }

    public static int getBarHeight() {
        return AndroidUtilities.dp(BAR_HEIGHT_DP);
    }

    public void setDelegate(Delegate delegate) {
        this.delegate = delegate;
    }

    public int getSelectedTab() {
        return selectedTab;
    }

    public void setSelectedTab(int tab, boolean animated) {
        if (tab < 0 || tab >= TAB_COUNT || tab == selectedTab) {
            return;
        }
        selectedTab = tab;
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        if (!animated || getVisibility() != VISIBLE) {
            for (int i = 0; i < TAB_COUNT; i++) {
                progress[i] = i == tab ? 1f : 0f;
            }
            invalidate();
            return;
        }
        System.arraycopy(progress, 0, animStart, 0, TAB_COUNT);
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(250);
        animator.setInterpolator(CubicBezierInterpolator.DEFAULT);
        animator.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            for (int i = 0; i < TAB_COUNT; i++) {
                float target = i == selectedTab ? 1f : 0f;
                progress[i] = animStart[i] + (target - animStart[i]) * f;
            }
            invalidate();
        });
        animator.start();
    }

    private void refreshUnread() {
        if (account < 0) {
            return;
        }
        int count = MessagesStorage.getInstance(account).getMainUnreadCount();
        if (count != unreadCount) {
            unreadCount = count;
            invalidate();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        account = UserConfig.selectedAccount;
        NotificationCenter.getInstance(account).addObserver(this, NotificationCenter.dialogsUnreadCounterChanged);
        NotificationCenter.getInstance(account).addObserver(this, NotificationCenter.dialogsNeedReload);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.didSetNewTheme);
        refreshUnread();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (account >= 0) {
            NotificationCenter.getInstance(account).removeObserver(this, NotificationCenter.dialogsUnreadCounterChanged);
            NotificationCenter.getInstance(account).removeObserver(this, NotificationCenter.dialogsNeedReload);
        }
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.didSetNewTheme);
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.didSetNewTheme) {
            invalidate();
        } else {
            refreshUnread();
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), getBarHeight());
    }

    private String getTitle(int tab) {
        switch (tab) {
            case TAB_CONTACTS:
                return LocaleController.getString("Contacts", R.string.Contacts);
            case TAB_CALLS:
                return LocaleController.getString("Calls", R.string.Calls);
            case TAB_SETTINGS:
                return LocaleController.getString("Settings", R.string.Settings);
            default:
                return LocaleController.getString("Chats", R.string.Chats);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final int w = getMeasuredWidth();
        final int surface = Theme.getColor(Theme.key_windowBackgroundWhite);
        final int accent = Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader);
        final int inactive = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText);
        final int activeText = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);

        canvas.drawColor(surface);
        fillPaint.setColor(ColorUtils.setAlphaComponent(Theme.getColor(Theme.key_divider), 110));
        canvas.drawRect(0, 0, w, Math.max(1, AndroidUtilities.dp(0.5f)), fillPaint);

        final float tabWidth = w / (float) TAB_COUNT;
        final float pillMaxW = AndroidUtilities.dp(64);
        final float pillH = AndroidUtilities.dp(32);
        final float pillTop = AndroidUtilities.dp(12);
        final float iconSize = AndroidUtilities.dp(24);
        final float scale = iconSize / 24f;

        textPaint.setTextSize(AndroidUtilities.dp(12));

        for (int i = 0; i < TAB_COUNT; i++) {
            final float cx = tabWidth * (i + 0.5f);
            final float p = progress[i];

            // индикатор-«пилюля»: растёт от центра при выборе вкладки
            float indicatorWidth = pillMaxW * p;
            int indicatorAlpha = (int) (46 * p);
            if (pressedTab == i && p < 1f) {
                indicatorWidth = Math.max(indicatorWidth, pillMaxW * 0.9f);
                indicatorAlpha = Math.max(indicatorAlpha, 24);
            }
            if (indicatorAlpha > 0 && indicatorWidth > 0) {
                fillPaint.setColor(ColorUtils.setAlphaComponent(accent, indicatorAlpha));
                rect.set(cx - indicatorWidth / 2f, pillTop, cx + indicatorWidth / 2f, pillTop + pillH);
                canvas.drawRoundRect(rect, pillH / 2f, pillH / 2f, fillPaint);
            }

            // иконка
            fillPaint.setColor(ColorUtils.blendARGB(inactive, accent, p));
            matrix.reset();
            matrix.setScale(scale, scale);
            matrix.postTranslate(cx - iconSize / 2f, pillTop + pillH / 2f - iconSize / 2f);
            scratchPath.reset();
            icons[i].transform(matrix, scratchPath);
            canvas.drawPath(scratchPath, fillPaint);

            // подпись
            textPaint.setColor(ColorUtils.blendARGB(inactive, activeText, p));
            CharSequence title = TextUtils.ellipsize(getTitle(i), textPaint, tabWidth - AndroidUtilities.dp(8), TextUtils.TruncateAt.END);
            canvas.drawText(title, 0, title.length(), cx, pillTop + pillH + AndroidUtilities.dp(16), textPaint);

            // бейдж непрочитанных на «Чатах»
            if (i == TAB_CHATS && unreadCount > 0) {
                String text = unreadCount > 99 ? "99+" : String.valueOf(unreadCount);
                badgeTextPaint.setTextSize(AndroidUtilities.dp(11));
                badgeTextPaint.setColor(Theme.getColor(Theme.key_chats_unreadCounterText));
                float badgeH = AndroidUtilities.dp(18);
                float badgeW = Math.max(badgeH, badgeTextPaint.measureText(text) + AndroidUtilities.dp(10));
                float left = cx + AndroidUtilities.dp(3);
                float top = pillTop - AndroidUtilities.dp(2);
                rect.set(left, top, left + badgeW, top + badgeH);
                fillPaint.setColor(Theme.getColor(Theme.key_chats_unreadCounter));
                canvas.drawRoundRect(rect, badgeH / 2f, badgeH / 2f, fillPaint);
                canvas.drawText(text, rect.centerX(), rect.centerY() + AndroidUtilities.dp(4), badgeTextPaint);
            }
        }
    }

    private int tabAt(float x) {
        int w = getMeasuredWidth();
        if (w <= 0) {
            return -1;
        }
        int tab = (int) (x / (w / (float) TAB_COUNT));
        return tab < 0 || tab >= TAB_COUNT ? -1 : tab;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int tab = tabAt(event.getX());
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                pressedTab = tab;
                invalidate();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (tab != pressedTab && pressedTab != -1) {
                    pressedTab = -1;
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_UP:
                int clicked = pressedTab;
                pressedTab = -1;
                invalidate();
                if (clicked >= 0 && clicked == tab && delegate != null) {
                    delegate.onTabClick(clicked);
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                pressedTab = -1;
                invalidate();
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }
}
