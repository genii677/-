package com.chesshelper.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildScreen();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setAllCaps(false);
        b.setTextSize(15);
        return b;
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(22));
        root.setBackgroundColor(Color.rgb(16, 18, 22));

        TextView title = text("♟ Chess Overlay", 27, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);

        TextView intro = text(
            "Плавающая учебная панель с шахматной доской и анализом позиции.",
            16, Color.LTGRAY);
        LinearLayout.LayoutParams introParams = new LinearLayout.LayoutParams(
            -1, -2);
        introParams.topMargin = dp(12);
        root.addView(intro, introParams);

        TextView warning = text(
            "Позицию нужно выставить вручную. Приложение не считывает экран Chess.com и не подсказывает ходы в рейтинговых партиях.",
            14, Color.rgb(245, 204, 125));
        LinearLayout.LayoutParams warningParams = new LinearLayout.LayoutParams(
            -1, -2);
        warningParams.topMargin = dp(16);
        root.addView(warning, warningParams);

        Button permission = button("Разрешить отображение поверх приложений");
        LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(-1, -2);
        p1.topMargin = dp(24);
        root.addView(permission, p1);
        permission.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                !Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } else {
                updateStatus();
            }
        });

        Button start = button("Запустить плавающую панель");
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(-1, -2);
        p2.topMargin = dp(10);
        root.addView(start, p2);
        start.setOnClickListener(v -> startOverlay());

        Button stop = button("Остановить панель");
        LinearLayout.LayoutParams p3 = new LinearLayout.LayoutParams(-1, -2);
        p3.topMargin = dp(6);
        root.addView(stop, p3);
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, OverlayService.class));
            setStatus("Плавающая панель остановлена.");
        });

        status = text("", 14, Color.LTGRAY);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(18);
        root.addView(status, sp);

        TextView foot = text(
            "Нажми на плавающую ♟, чтобы открыть или свернуть учебную доску. Панель можно перетаскивать за верхнюю полоску.",
            13, Color.GRAY);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, -2);
        fp.topMargin = dp(18);
        root.addView(foot, fp);

        setContentView(root);
        updateStatus();
    }

    private void startOverlay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            !Settings.canDrawOverlays(this)) {
            setStatus("Сначала разреши отображение поверх других приложений.");
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
            startActivity(i);
            return;
        }
        Intent service = new Intent(this, OverlayService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(service);
        } else {
            startService(service);
        }
        setStatus("Плавающая кнопка запущена. Можно открыть Chess.com и пользоваться учебной панелью.");
    }

    private void updateStatus() {
        if (status == null) return;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
            Settings.canDrawOverlays(this)) {
            setStatus("Разрешение наложения выдано.");
        } else {
            setStatus("Разрешение наложения ещё не выдано.");
        }
    }

    private void setStatus(String value) {
        if (status != null) status.setText(value);
    }

    @Override protected void onResume() {
        super.onResume();
        updateStatus();
    }
}