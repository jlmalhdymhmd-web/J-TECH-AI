package com.jtech.ai;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import android.graphics.Typeface;

public class MainActivity extends Activity {

    int green = Color.rgb(0, 220, 130);
    int black = Color.rgb(12, 14, 14);
    int white = Color.WHITE;

    LinearLayout main, chatLayout, sidebar;
    EditText input;
    ScrollView chatScroll;
    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = getSharedPreferences("JTECH_CHATS", MODE_PRIVATE);

        showHome();
    }

    void showHome() {
        main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setBackgroundColor(black);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(12, 12, 12, 12);

        Button menu = new Button(this);
        menu.setText("☰");
        menu.setTextColor(green);
        top.addView(menu);

        TextView title = new TextView(this);
        title.setText("J-TECH AI 🇸🇩");
        title.setTextColor(green);
        title.setTextSize(23);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        top.addView(title, new LinearLayout.LayoutParams(0, -2, 1));

        Button newChat = new Button(this);
        newChat.setText("+");
        newChat.setTextColor(green);
        top.addView(newChat);

        main.addView(top);

        menu.setOnClickListener(v -> showSidebar());
        newChat.setOnClickListener(v -> newConversation());

        TextView welcome = new TextView(this);
        welcome.setText("مرحباً بك في J-TECH AI\nمساعدك الذكي السوداني");
        welcome.setTextColor(white);
        welcome.setTextSize(21);
        welcome.setGravity(Gravity.CENTER);
        welcome.setPadding(15, 30, 15, 25);
        main.addView(welcome);

        chatScroll = new ScrollView(this);
        chatLayout = new LinearLayout(this);
        chatLayout.setOrientation(LinearLayout.VERTICAL);
        chatLayout.setPadding(12, 12, 12, 12);
        chatScroll.addView(chatLayout);

        main.addView(chatScroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        loadMessages();

        setContentView(main);
    }
    void showSidebar() {
        String[] options = {
            "➕ محادثة جديدة",
            "💬 سجل المحادثات",
            "👤 الملف الشخصي",
            "⚙️ الإعدادات",
            "💎 J-TECH AI VIP"
        };

        new AlertDialog.Builder(this)
            .setTitle("J-TECH AI 🇸🇩")
            .setItems(options, (dialog, which) -> {
                switch (which) {
                    case 0:
                        newConversation();
                        break;
                    case 1:
                        showHistory();
                        break;
                    case 2:
                        showProfile();
                        break;
                    case 3:
                        showSettings();
                        break;
                    case 4:
                        showVipPage();
                        break;
                }
            })
            .show();
    }

    void newConversation() {
        chatLayout.removeAllViews();
        input.setText("");
        preferences.edit().remove("messages").apply();

        Toast.makeText(this,
            "بدأت محادثة جديدة",
            Toast.LENGTH_SHORT).show();
    }

    void addMessage(String message, int color) {
        TextView text = new TextView(this);
        text.setText(message);
        text.setTextColor(color);
        text.setTextSize(16);
        text.setPadding(15, 15, 15, 15);
        chatLayout.addView(text);

        chatScroll.post(() ->
            chatScroll.fullScroll(View.FOCUS_DOWN));

        String old = preferences.getString("messages", "");
        preferences.edit()
            .putString("messages", old + message + "\n---\n")
            .apply();
    }

    void loadMessages() {
        String saved = preferences.getString("messages", "");

        if (!saved.isEmpty()) {
            String[] messages = saved.split("\n---\n");

            for (String message : messages) {
                TextView text = new TextView(this);
                text.setText(message);
                text.setTextColor(white);
                text.setTextSize(16);
                text.setPadding(15, 15, 15, 15);
                chatLayout.addView(text);
            }
        }
    }
    void showHistory() {
        String saved = preferences.getString("messages", "");

        if (saved.isEmpty()) {
            new AlertDialog.Builder(this)
                .setTitle("سجل المحادثات")
                .setMessage("لا توجد محادثات محفوظة حتى الآن")
                .setPositiveButton("إغلاق", null)
                .show();
        } else {
            new AlertDialog.Builder(this)
                .setTitle("سجل المحادثات")
                .setMessage(saved.replace("\n---\n", "\n\n"))
                .setPositiveButton("إغلاق", null)
                .setNegativeButton("مسح السجل", (d, w) -> {
                    preferences.edit().remove("messages").apply();
                    chatLayout.removeAllViews();
                    Toast.makeText(this, "تم مسح السجل", Toast.LENGTH_SHORT).show();
                })
                .show();
        }
    }

    void showProfile() {
        new AlertDialog.Builder(this)
            .setTitle("الملف الشخصي")
            .setMessage(
                "J-TECH AI 🇸🇩\n\n" +
                "مساعدك الذكي السوداني\n" +
                "تطوير: جمال علم الهدى محمد"
            )
            .setPositiveButton("إغلاق", null)
            .show();
    }

    void showSettings() {
        String[] settings = {
            "🌙 الوضع الليلي",
            "🗑️ مسح المحادثات",
            "ℹ️ حول التطبيق"
        };

        new AlertDialog.Builder(this)
            .setTitle("الإعدادات")
            .setItems(settings, (dialog, which) -> {
                if (which == 1) {
                    new AlertDialog.Builder(this)
                        .setMessage("هل تريد مسح جميع المحادثات؟")
                        .setPositiveButton("مسح", (d, w) -> {
                            preferences.edit().clear().apply();
                            chatLayout.removeAllViews();
                        })
                        .setNegativeButton("إلغاء", null)
                        .show();
                } else if (which == 2) {
                    showProfile();
                }
            })
            .show();
    }
    void showVipPage() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 20, 20, 20);

        TextView heading = new TextView(this);
        heading.setText("💎 J-TECH AI VIP");
        heading.setTextColor(green);
        heading.setTextSize(24);
        heading.setGravity(Gravity.CENTER);
        layout.addView(heading);

        TextView description = new TextView(this);
        description.setText(
            "\n🌍 دعم لغات متعددة\n" +
            "🎤 المحادثة الصوتية\n" +
            "🎨 إنشاء الصور\n" +
            "⚡ استخدام متقدم\n"
        );
        description.setTextColor(white);
        description.setTextSize(17);
        layout.addView(description);

        addPlan(layout, "اشتراك أسبوعي", "12,000 SDG | $0.99");
        addPlan(layout, "اشتراك شهري", "80,000 SDG | $6.49");
        addPlan(layout, "اشتراك سنوي", "1,500,000 SDG | $119.99");

        EditText code = new EditText(this);
        code.setHint("أدخل كود VIP");
        code.setSingleLine(true);
        layout.addView(code);

        Button activate = new Button(this);
        activate.setText("تفعيل VIP");
        layout.addView(activate);

        activate.setOnClickListener(v -> {
            if (code.getText().toString().trim().isEmpty()) {
                Toast.makeText(this,
                    "أدخل كود التفعيل",
                    Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this,
                    "يجب ربط التفعيل بخادم آمن",
                    Toast.LENGTH_LONG).show();
            }
        });

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);

        new AlertDialog.Builder(this)
            .setView(scroll)
            .setPositiveButton("إغلاق", null)
            .show();
    }

    void addPlan(LinearLayout layout, String name, String price) {
        TextView plan = new TextView(this);
        plan.setText(name + "\n" + price);
        plan.setTextColor(white);
        plan.setTextSize(17);
        plan.setGravity(Gravity.CENTER);
        plan.setPadding(12, 18, 12, 18);
        layout.addView(plan);
    }
        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.VERTICAL);
        bottom.setPadding(8, 8, 8, 8);

        LinearLayout tools = new LinearLayout(this);
        tools.setGravity(Gravity.CENTER);

        Button voice = new Button(this);
        voice.setText("🎤 صوت");

        Button image = new Button(this);
        image.setText("🎨 صور");

        Button file = new Button(this);
        file.setText("📎 ملفات");

        tools.addView(voice);
        tools.addView(image);
        tools.addView(file);
        bottom.addView(tools);

        LinearLayout writing = new LinearLayout(this);

        input = new EditText(this);
        input.setHint("اكتب رسالتك هنا...");
        input.setTextColor(white);
        input.setHintTextColor(Color.GRAY);
        input.setSingleLine(true);
        writing.addView(input,
            new LinearLayout.LayoutParams(0, -2, 1));

        Button send = new Button(this);
        send.setText("إرسال");
        send.setTextColor(Color.BLACK);
        send.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(green));

        writing.addView(send);
        bottom.addView(writing);
        main.addView(bottom);

        send.setOnClickListener(v -> {
            String message = input.getText().toString().trim();

            if (!message.isEmpty()) {
                addMessage("أنت: " + message, green);
                addMessage(
                    "J-TECH AI: الواجهة تعمل، ويلزم ربط محرك الذكاء الاصطناعي.",
                    white);
                input.setText("");
            }
        });

        voice.setOnClickListener(v ->
            Toast.makeText(this,
                "المحادثة الصوتية تحتاج إلى ربط خدمة صوتية",
                Toast.LENGTH_LONG).show());

        image.setOnClickListener(v ->
            Toast.makeText(this,
                "إنشاء الصور يحتاج إلى ربط خدمة الصور",
                Toast.LENGTH_LONG).show());

        file.setOnClickListener(v ->
            Toast.makeText(this,
                "إرفاق الملفات قيد التجهيز",
                Toast.LENGTH_LONG).show());
{
