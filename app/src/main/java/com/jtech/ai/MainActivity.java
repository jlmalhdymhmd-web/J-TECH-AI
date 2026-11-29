package com.jtech.ai;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONException;
import java.util.ArrayList;

public class MainActivity extends Activity {

    private final int BLACK = Color.rgb(12, 14, 16);
    private final int GREEN = Color.rgb(0, 220, 130);
    private final int WHITE = Color.WHITE;
    private final int GRAY = Color.rgb(160, 165, 170);

    private LinearLayout main;
    private LinearLayout messages;
    private EditText input;
    private ScrollView chatScroll;

    private ArrayList<String> history = new ArrayList<>();
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("JTECH_DATA", MODE_PRIVATE);
        loadHistory();
        showHome();
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(12, 10, 12, 10);
        return t;
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(BLACK);
        b.setTextSize(13);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(GREEN)
        );
        return b;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private void showHome() {

        main = vertical();
        main.setBackgroundColor(BLACK);

        // الشريط العلوي
        LinearLayout header = horizontal();
        header.setPadding(5, 8, 5, 8);

        Button menu = button("☰");
        Button newChat = button("+ جديد");

        TextView title = text("J-TECH AI 🇸🇩", 21, GREEN);
        title.setGravity(Gravity.CENTER);

        header.addView(menu);
        header.addView(title,
            new LinearLayout.LayoutParams(0, -2, 1));
        header.addView(newChat);

        main.addView(header);

        // منطقة المحادثة
        chatScroll = new ScrollView(this);

        messages = vertical();
        messages.setPadding(10, 15, 10, 15);

        chatScroll.addView(messages);

        main.addView(chatScroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        if (history.isEmpty()) {
            TextView welcome = text(
                "مرحباً بك في J-TECH AI 🇸🇩\n\n"
                + "مساعدك الذكي الجديد.\n"
                + "اسألني أي سؤال وسأساعدك.",
                19, WHITE
            );
            welcome.setGravity(Gravity.CENTER);
            messages.addView(welcome);
        } else {
            for (String item : history) {
                addMessageView(item);
            }
        }

        // أزرار الأدوات
        LinearLayout bottom = vertical();
        bottom.setPadding(8, 5, 8, 8);

        LinearLayout tools = horizontal();
        tools.setGravity(Gravity.CENTER);

        Button voice = button("🎤 صوت");
        Button image = button("🎨 صور");
        Button file = button("📎 ملفات");

        tools.addView(voice,
            new LinearLayout.LayoutParams(0, -2, 1));
        tools.addView(image,
            new LinearLayout.LayoutParams(0, -2, 1));
        tools.addView(file,
            new LinearLayout.LayoutParams(0, -2, 1));

        bottom.addView(tools);

        // صندوق الكتابة
        LinearLayout writing = horizontal();

        input = new EditText(this);
        input.setHint("اكتب رسالتك هنا...");
        input.setTextColor(WHITE);
        input.setHintTextColor(GRAY);
        input.setSingleLine(false);
        input.setMinHeight(50);
        input.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(GREEN)
        );

        Button send = button("إرسال");

        writing.addView(input,
            new LinearLayout.LayoutParams(0, -2, 1));
        writing.addView(send);

        bottom.addView(writing);
        main.addView(bottom);

        setContentView(main);

        // وظائف الأزرار
        menu.setOnClickListener(v -> showSidebar());

        newChat.setOnClickListener(v -> newConversation());

        send.setOnClickListener(v -> sendMessage());

        input.setOnEditorActionListener((v, actionId, event) -> {
            sendMessage();
            return true;
        });

        voice.setOnClickListener(v ->
            showNotice("ميزة الصوت تحتاج ربط خدمة التعرف على الكلام.")
        );

        image.setOnClickListener(v ->
            showNotice("إنشاء الصور يحتاج ربط خدمة توليد الصور.")
        );

        file.setOnClickListener(v -> chooseFile());
    }

    // إرسال الرسائل
    private void sendMessage() {

        String message = input.getText().toString().trim();

        if (message.isEmpty()) return;

        history.add("أنت: " + message);

        addMessageView("أنت: " + message);

        input.setText("");
        saveHistory();

        // رد تجريبي إلى حين ربط الذكاء الاصطناعي
        String reply =
            "مرحباً بك في J-TECH AI 🇸🇩\n"
            + "واجهة المحادثة تعمل بنجاح.\n"
            + "للحصول على إجابات ذكية حقيقية يجب ربط API.";

        history.add("J-TECH AI: " + reply);
        addMessageView("J-TECH AI: " + reply);

        saveHistory();

        chatScroll.post(() ->
            chatScroll.fullScroll(View.FOCUS_DOWN)
        );

        ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(input.getWindowToken(), 0);
    }

    // عرض الرسائل
    private void addMessageView(String value) {

        TextView message = text(value, 16, WHITE);
        message.setBackgroundColor(Color.rgb(30, 34, 38));
        message.setPadding(15, 13, 15, 13);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);

        params.setMargins(0, 7, 0, 7);

        messages.addView(message, params);
    }

    // حفظ المحادثات
    private void saveHistory() {

        JSONArray array = new JSONArray();

        for (String item : history) {
            array.put(item);
        }

        prefs.edit().putString("messages", array.toString()).apply();
    }

    // تحميل المحادثات
    private void loadHistory() {

        String saved = prefs.getString("messages", "[]");

        try {
            JSONArray array = new JSONArray(saved);

            for (int i = 0; i < array.length(); i++) {
                history.add(array.getString(i));
            }

        } catch (JSONException e) {
            history.clear();
        }
    }

    // محادثة جديدة
    private void newConversation() {

        history.clear();
        saveHistory();
        showHome();

        showNotice("تم فتح محادثة جديدة.");
    }

    // القائمة الجانبية
    private void showSidebar() {

        String[] options = {
            "محادثة جديدة",
            "سجل المحادثات",
            "إنشاء الصور",
            "الملف الشخصي",
            "إعدادات التطبيق",
            "VIP والاشتراك",
            "حول التطبيق"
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
                        showNotice("إنشاء الصور يحتاج ربط API.");
                        break;

                    case 3:
                        showProfile();
                        break;

                    case 4:
                        showSettings();
                        break;

                    case 5:
                        showVipPage();
                        break;

                    case 6:
                        showAbout();
                        break;
                }
            })
            .show();
    }

    // سجل المحادثات
    private void showHistory() {

        StringBuilder result = new StringBuilder();

        for (String item : history) {
            result.append(item).append("\n\n");
        }

        if (result.length() == 0) {
            result.append("لا توجد محادثات محفوظة.");
        }

        new AlertDialog.Builder(this)
            .setTitle("سجل المحادثات")
            .setMessage(result.toString())
            .setPositiveButton("إغلاق", null)
            .setNeutralButton("مسح السجل", (d, w) -> {

                new AlertDialog.Builder(this)
                    .setMessage("هل تريد مسح جميع المحادثات؟")
                    .setPositiveButton("نعم", (a, b) -> {
                        history.clear();
                        saveHistory();
                        showHome();
                    })
                    .setNegativeButton("إلغاء", null)
                    .show();
            })
            .show();
    }

    // الملف الشخصي
    private void showProfile() {

        LinearLayout layout = vertical();
        layout.setPadding(20, 15, 20, 15);
        layout.setBackgroundColor(BLACK);

        TextView profile = text(
            "👤 الملف الشخصي\n\n"
            + "J-TECH AI\n"
            + "الحساب: مستخدم\n"
            + "الاشتراك: مجاني\n"
            + "الدولة: السودان 🇸🇩",
            18, WHITE
        );

        layout.addView(profile);

        new AlertDialog.Builder(this)
            .setTitle("الملف الشخصي")
            .setView(layout)
            .setPositiveButton("إغلاق", null)
            .show();
    }

    // الإعدادات
    private void showSettings() {

        String[] settings = {
            "الوضع الداكن",
            "حفظ المحادثات",
            "معلومات التطبيق",
            "مسح المحادثات"
        };

        new AlertDialog.Builder(this)
            .setTitle("الإعدادات")
            .setItems(settings, (d, which) -> {

                if (which == 0) {
                    showNotice("التطبيق يستخدم الوضع الداكن.");
                }

                if (which == 1) {
                    showNotice("حفظ المحادثات مفعّل.");
                }

                if (which == 2) {
                    showAbout();
                }

                if (which == 3) {
                    history.clear();
                    saveHistory();
                    showHome();
                }
            })
            .show();
    }

    // صفحة VIP
    private void showVipPage() {

        LinearLayout layout = vertical();
        layout.setPadding(15, 10, 15, 10);
        layout.setBackgroundColor(BLACK);

        TextView heading = text(
            "⭐ J-TECH AI VIP\n\n"
            + "استمتع بمزايا الاشتراك المميز.",
            19, GREEN
        );

        layout.addView(heading);

        addPlan(layout, "أسبوعي", "12,000 SDG | $0.99");
        addPlan(layout, "شهري", "80,000 SDG | $6.49");
        addPlan(layout, "سنوي", "1,500,000 SDG | $119.99");

        new AlertDialog.Builder(this)
            .setTitle("الاشتراكات المميزة")
            .setView(layout)
            .setPositiveButton("إغلاق", null)
            .show();
    }

    private void addPlan(
        LinearLayout layout,
        String name,
        String price
    ) {

        TextView plan = text(
            "⭐ اشتراك " + name + "\nالسعر: " + price,
            17, WHITE
        );

        layout.addView(plan);

        Button activate = button("تفعيل " + name);

        layout.addView(activate);

        activate.setOnClickListener(v ->
            showNotice("تفعيل VIP يحتاج نظام دفع وخادم تحقق آمن.")
        );
    }

    // اختيار ملف
    private void chooseFile() {

        try {

            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("*/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);

            startActivityForResult(intent, 100);

        } catch (Exception e) {
            showNotice("تعذر فتح الملفات.");
        }
    }

    @Override
    protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data
    ) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK
            && data != null) {

            showNotice("تم اختيار الملف بنجاح.");
        }
    }

    // معلومات التطبيق
    private void showAbout() {

        new AlertDialog.Builder(this)
            .setTitle("حول J-TECH AI")
            .setMessage(
                "J-TECH AI 🇸🇩\n\n"
                + "مساعد ذكي بواجهة سودانية.\n\n"
                + "تطوير التطبيق:\n"
                + "جمال علم الهدى محمد 🇸🇩"
            )
            .setPositiveButton("إغلاق", null)
            .show();
    }

    private void showNotice(String message) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show();
    }
}
