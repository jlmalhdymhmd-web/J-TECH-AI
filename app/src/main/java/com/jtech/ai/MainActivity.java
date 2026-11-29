package com.jtech.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout chatLayout;
    EditText input;

    int green = Color.rgb(0, 220, 130);
    int black = Color.rgb(12, 14, 14);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setBackgroundColor(black);

        TextView title = new TextView(this);
        title.setText("J-TECH AI 🇸🇩");
        title.setTextColor(green);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        title.setPadding(15, 25, 15, 25);

        main.addView(title);

        TextView welcome = new TextView(this);
        welcome.setText("مرحباً بك في J-TECH AI\\nمساعدك الذكي السوداني");
        welcome.setTextColor(Color.WHITE);
        welcome.setTextSize(19);
        welcome.setGravity(Gravity.CENTER);
        welcome.setPadding(10, 30, 10, 30);

        main.addView(welcome);

        ScrollView scroll = new ScrollView(this);
        chatLayout = new LinearLayout(this);
        chatLayout.setOrientation(LinearLayout.VERTICAL);
        chatLayout.setPadding(12, 12, 12, 12);

        scroll.addView(chatLayout);

        main.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setPadding(10, 10, 10, 15);

        input = new EditText(this);
        input.setHint("اكتب رسالتك هنا...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        input.setSingleLine(true);

        bottom.addView(input, new LinearLayout.LayoutParams(
            0, -2, 1
        ));

        Button send = new Button(this);
        send.setText("إرسال");
        send.setTextColor(Color.BLACK);
        send.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(green)
        );

        bottom.addView(send);

        send.setOnClickListener(v -> {
            String message = input.getText().toString().trim();

            if (!message.isEmpty()) {
                addMessage("أنت: " + message, green);
                addMessage("J-TECH AI: الواجهة تعمل بنجاح 🇸🇩", Color.WHITE);
                input.setText("");
            }
        });

        main.addView(bottom);

        TextView developer = new TextView(this);
        developer.setText("تطوير: جمال علم الهدى محمد 🇸🇩");
        developer.setTextColor(green);
        developer.setGravity(Gravity.CENTER);
        developer.setPadding(5, 10, 5, 15);

        main.addView(developer);

        setContentView(main);
    }

    void addMessage(String message, int color) {
        TextView text = new TextView(this);
        text.setText(message);
        text.setTextColor(color);
        text.setTextSize(16);
        text.setPadding(12, 12, 12, 12);
        chatLayout.addView(text);
    }
}
