package org.telegram.ui;

import android.content.Context;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;

import org.telegram.ui.ActionBar.MaterialYou;

/**
 * Экран настроек YouGram на компонентах Material 3 (material-components-android).
 * Цвета берутся из системной палитры Material You (Android 12+).
 */
public class YouGramSettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        DynamicColors.applyToActivityIfAvailable(this);
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);
        root.setBackgroundColor(resolve(com.google.android.material.R.attr.colorSurface));

        MaterialToolbar toolbar = new MaterialToolbar(this);
        toolbar.setTitle("YouGram");
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(v -> finish());
        root.addView(toolbar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(8), dp(16), dp(24));

        content.addView(sectionTitle("Оформление"));
        content.addView(switchRow("Material You в Telegram",
                "Перекрашивает чаты и панели в цвета системной палитры. Экспериментально.",
                MaterialYou.isSupported(), MaterialYou.isEnabled(), MaterialYou::setEnabled));

        content.addView(sectionTitle("О приложении"));
        MaterialButton about = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        about.setText("О YouGram");
        about.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle("YouGram")
                .setMessage("Неофициальный клиент Telegram с открытым исходным кодом (GPLv2), основан на Telegram-FOSS.")
                .setPositiveButton("Закрыть", null)
                .show());
        content.addView(about, buttonParams());

        MaterialButton credits = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        credits.setText("Благодарности");
        credits.setOnClickListener(v -> showCredits());
        content.addView(credits, buttonParams());

        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private void showCredits() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24), dp(24), dp(24), dp(32));
        TextView title = new TextView(this);
        title.setText("Благодарности");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setTextColor(resolve(com.google.android.material.R.attr.colorOnSurface));
        box.addView(title);
        TextView body = new TextView(this);
        body.setText("Telegram и Telegram-FOSS — исходный код клиента.\nexteraGram — идеи и вдохновение.\nMaterial Components for Android — компоненты интерфейса.");
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        body.setTextColor(resolve(com.google.android.material.R.attr.colorOnSurfaceVariant));
        body.setLineSpacing(0, 1.2f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        box.addView(body, lp);
        dialog.setContentView(box);
        dialog.show();
    }

    private interface Toggle {
        void onChange(boolean checked);
    }

    private View switchRow(String title, String subtitle, boolean supported, boolean checked, Toggle toggle) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        t.setTextColor(resolve(com.google.android.material.R.attr.colorOnSurface));
        TextView s = new TextView(this);
        s.setText(supported ? subtitle : "Требуется Android 12 или новее.");
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        s.setTextColor(resolve(com.google.android.material.R.attr.colorOnSurfaceVariant));
        texts.addView(t);
        texts.addView(s);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        MaterialSwitch sw = new MaterialSwitch(this);
        sw.setChecked(checked);
        sw.setEnabled(supported);
        sw.setOnCheckedChangeListener((b, isChecked) -> toggle.onChange(isChecked));
        row.addView(sw);
        return row;
    }

    private View sectionTitle(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        t.setAllCaps(false);
        t.setTextColor(resolve(com.google.android.material.R.attr.colorPrimary));
        t.setPadding(0, dp(24), 0, dp(8));
        return t;
    }

    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        return lp;
    }

    private int resolve(int attr) {
        TypedValue tv = new TypedValue();
        getTheme().resolveAttribute(attr, tv, true);
        return tv.data;
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }
}
