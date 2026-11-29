package com.nexogram.demo;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;

public class MainActivity extends Activity {
    private static final String PREFS = "nexogram_demo";
    private static final int BG = Color.rgb(15, 19, 29);
    private static final int PANEL = Color.rgb(27, 34, 49);
    private static final int PANEL_ALT = Color.rgb(37, 45, 62);
    private static final int ACCENT = Color.rgb(125, 108, 255);
    private static final int TEXT = Color.rgb(244, 246, 255);
    private static final int MUTED = Color.rgb(164, 173, 195);

    private String nickname;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        nickname = prefs().getString("nickname", "");
        if (nickname.trim().isEmpty()) {
            showNicknameSetup();
        } else {
            render("chats");
        }
    }

    private android.content.SharedPreferences prefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout row() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private Button action(String value, Runnable callback) {
        Button button = new Button(this);
        button.setText(value);
        button.setTextColor(TEXT);
        button.setAllCaps(false);
        button.setTextSize(15);
        button.setBackground(shape(ACCENT, 14));
        button.setPadding(dp(12), dp(5), dp(12), dp(5));
        button.setOnClickListener(v -> callback.run());
        return button;
    }

    private LinearLayout card() {
        LinearLayout view = column();
        view.setBackground(shape(PANEL, 18));
        view.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(12);
        view.setLayoutParams(params);
        return view;
    }

    private void showNicknameSetup() {
        LinearLayout page = column();
        page.setGravity(Gravity.CENTER_VERTICAL);
        page.setPadding(dp(24), dp(28), dp(24), dp(28));
        page.setBackgroundColor(BG);

        TextView title = label("NexoGram", 32, TEXT, true);
        page.addView(title);
        TextView subtitle = label("Твой локальный мессенджер", 17, MUTED, false);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(-1, -2);
        subtitleParams.topMargin = dp(8);
        page.addView(subtitle, subtitleParams);

        LinearLayout info = card();
        info.setBackground(shape(PANEL, 16));
        TextView note = label("Офлайн-демо: придумай ник и попробуй локальные чаты, подарки и Nexo Premium. Данные останутся на этом телефоне.", 15, MUTED, false);
        info.addView(note);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(-1, -2);
        infoParams.topMargin = dp(28);
        page.addView(info, infoParams);

        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Например, Dima");
        if (!nickname.isEmpty()) input.setText(nickname);
        input.setHintTextColor(MUTED);
        input.setTextColor(TEXT);
        input.setTextSize(17);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setPadding(dp(16), dp(13), dp(16), dp(13));
        input.setBackground(shape(PANEL_ALT, 14));
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(-1, -2);
        inputParams.topMargin = dp(22);
        page.addView(input, inputParams);

        TextView error = label("", 14, Color.rgb(255, 130, 145), false);
        LinearLayout.LayoutParams errorParams = new LinearLayout.LayoutParams(-1, -2);
        errorParams.topMargin = dp(6);
        page.addView(error, errorParams);

        Button start = action("Начать", () -> {
            String value = input.getText().toString().trim();
            if (value.length() < 2 || value.length() > 24) {
                error.setText("Ник должен быть от 2 до 24 символов.");
                return;
            }
            nickname = value;
            prefs().edit().putString("nickname", nickname).apply();
            render("chats");
        });
        LinearLayout.LayoutParams startParams = new LinearLayout.LayoutParams(-1, dp(54));
        startParams.topMargin = dp(16);
        page.addView(start, startParams);
        setContentView(page);
    }

    private void render(String pageName) {
        LinearLayout frame = column();
        frame.setBackgroundColor(BG);
        frame.setPadding(dp(18), dp(16), dp(18), dp(8));

        LinearLayout header = row();
        TextView brand = label("NexoGram", 24, TEXT, true);
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        TextView badge = label("ДЕМО", 11, TEXT, true);
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(10), dp(6), dp(10), dp(6));
        badge.setBackground(shape(ACCENT, 30));
        header.addView(badge);
        frame.addView(header);

        TextView status = label("Локально · " + nickname, 13, MUTED, false);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = dp(4);
        statusParams.bottomMargin = dp(12);
        frame.addView(status, statusParams);

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = column();
        scroll.setFillViewport(true);
        scroll.addView(content);
        frame.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        if ("chats".equals(pageName)) {
            showChats(content);
        } else if ("gifts".equals(pageName)) {
            showGifts(content);
        } else if ("profile".equals(pageName)) {
            showProfile(content);
        }
        addNav(frame, pageName);
        setContentView(frame);
    }

    private void showChats(LinearLayout content) {
        content.addView(label("Переписки", 23, TEXT, true));
        LinearLayout note = card();
        note.setOnClickListener(v -> showSavedChat());
        note.addView(label("⭐  Избранное", 17, TEXT, true));
        TextView preview = label("Локальные заметки · только для тебя", 14, MUTED, false);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(6);
        note.addView(preview, p);
        content.addView(note);

        LinearLayout bot = card();
        bot.addView(label("🤖  NexoBot", 17, TEXT, true));
        TextView message = label("Привет, " + nickname + "! Здесь можно попробовать демо-функции.", 14, MUTED, false);
        LinearLayout.LayoutParams botMessageParams = new LinearLayout.LayoutParams(-1, -2);
        botMessageParams.topMargin = dp(6);
        bot.addView(message, botMessageParams);
        content.addView(bot);

        TextView disclaimer = label("Это самостоятельное офлайн-демо. Telegram-аккаунты и сообщения здесь не подключены.", 13, MUTED, false);
        content.addView(disclaimer);
    }

    private JSONArray notes() {
        try {
            return new JSONArray(prefs().getString("notes", "[]"));
        } catch (Exception ignored) {
            return new JSONArray();
        }
    }

    private void saveNote(String value) {
        JSONArray list = notes();
        list.put(value);
        prefs().edit().putString("notes", list.toString()).apply();
    }

    private void showSavedChat() {
        LinearLayout frame = column();
        frame.setPadding(dp(16), dp(12), dp(16), dp(12));
        frame.setBackgroundColor(BG);
        LinearLayout header = row();
        Button back = action("‹", () -> render("chats"));
        header.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout titleBox = column();
        TextView title = label("Избранное", 19, TEXT, true);
        titleBox.addView(title);
        TextView subtitle = label("Личные заметки на этом устройстве", 12, MUTED, false);
        titleBox.addView(subtitle);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, -2, 1);
        titleParams.leftMargin = dp(10);
        header.addView(titleBox, titleParams);
        frame.addView(header);

        ScrollView scroll = new ScrollView(this);
        LinearLayout messages = column();
        messages.setPadding(0, dp(16), 0, dp(12));
        JSONArray list = notes();
        for (int i = 0; i < list.length(); i++) {
            LinearLayout bubble = column();
            bubble.setBackground(shape(PANEL, 14));
            bubble.setPadding(dp(14), dp(10), dp(14), dp(10));
            TextView note = label(list.optString(i), 15, TEXT, false);
            bubble.addView(note);
            LinearLayout.LayoutParams bubbleParams = new LinearLayout.LayoutParams(-1, -2);
            bubbleParams.bottomMargin = dp(8);
            messages.addView(bubble, bubbleParams);
        }
        if (list.length() == 0) {
            messages.addView(label("Пока пусто. Напиши заметку себе.", 14, MUTED, false));
        }
        scroll.addView(messages);
        frame.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout compose = row();
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Заметка...");
        input.setHintTextColor(MUTED);
        input.setTextColor(TEXT);
        input.setPadding(dp(14), dp(10), dp(14), dp(10));
        input.setBackground(shape(PANEL_ALT, 24));
        compose.addView(input, new LinearLayout.LayoutParams(0, dp(48), 1));
        Button send = action("➤", () -> {
            String value = input.getText().toString().trim();
            if (!value.isEmpty()) {
                saveNote(value);
                showSavedChat();
            }
        });
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(dp(52), dp(48));
        sendParams.leftMargin = dp(8);
        compose.addView(send, sendParams);
        frame.addView(compose);
        setContentView(frame);
    }

    private void showGifts(LinearLayout content) {
        content.addView(label("Подарки", 23, TEXT, true));
        TextView hint = label("Добавь себе демо-подарки — они сохраняются только в этом приложении.", 14, MUTED, false);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-1, -2);
        hintParams.topMargin = dp(6);
        hintParams.bottomMargin = dp(14);
        content.addView(hint, hintParams);
        giftCard(content, "🌹", "Роза", "gift_rose");
        giftCard(content, "⭐", "Звезда", "gift_star");
        giftCard(content, "🏆", "Трофей", "gift_trophy");
        LinearLayout inventory = card();
        inventory.addView(label("Твоя коллекция", 17, TEXT, true));
        TextView counts = label("Розы: " + prefs().getInt("gift_rose", 0)
                + "   Звёзды: " + prefs().getInt("gift_star", 0)
                + "   Трофеи: " + prefs().getInt("gift_trophy", 0), 14, MUTED, false);
        LinearLayout.LayoutParams countsParams = new LinearLayout.LayoutParams(-1, -2);
        countsParams.topMargin = dp(8);
        inventory.addView(counts, countsParams);
        content.addView(inventory);
    }

    private void giftCard(LinearLayout content, String emoji, String title, String key) {
        LinearLayout gift = row();
        gift.setBackground(shape(PANEL, 16));
        gift.setPadding(dp(14), dp(10), dp(10), dp(10));
        LinearLayout.LayoutParams giftParams = new LinearLayout.LayoutParams(-1, -2);
        giftParams.bottomMargin = dp(10);
        gift.setLayoutParams(giftParams);
        LinearLayout description = column();
        description.addView(label(emoji + "  " + title, 16, TEXT, true));
        description.addView(label("У тебя: " + prefs().getInt(key, 0), 13, MUTED, false));
        gift.addView(description, new LinearLayout.LayoutParams(0, -2, 1));
        gift.addView(action("Подарить себе", () -> {
            prefs().edit().putInt(key, prefs().getInt(key, 0) + 1).apply();
            render("gifts");
        }));
        content.addView(gift);
    }

    private void showProfile(LinearLayout content) {
        content.addView(label("Профиль", 23, TEXT, true));
        LinearLayout account = card();
        account.addView(label("👤  " + nickname, 19, TEXT, true));
        TextView local = label("Локальный профиль", 13, MUTED, false);
        LinearLayout.LayoutParams localParams = new LinearLayout.LayoutParams(-1, -2);
        localParams.topMargin = dp(5);
        account.addView(local, localParams);
        Button rename = action("Изменить ник", this::showNicknameSetup);
        LinearLayout.LayoutParams renameParams = new LinearLayout.LayoutParams(-1, dp(48));
        renameParams.topMargin = dp(14);
        account.addView(rename, renameParams);
        content.addView(account);

        boolean premium = prefs().getBoolean("premium_demo", false);
        LinearLayout premiumCard = card();
        premiumCard.addView(label(premium ? "✦  Nexo Premium · демо включён" : "✦  Nexo Premium", 18, TEXT, true));
        TextView premiumHint = label("Только оформление и статус внутри этой локальной демо-версии.", 13, MUTED, false);
        LinearLayout.LayoutParams premiumHintParams = new LinearLayout.LayoutParams(-1, -2);
        premiumHintParams.topMargin = dp(7);
        premiumCard.addView(premiumHint, premiumHintParams);
        Button premiumButton = action(premium ? "Отключить демо-Premium" : "Выдать себе демо-Premium", () -> {
            prefs().edit().putBoolean("premium_demo", !prefs().getBoolean("premium_demo", false)).apply();
            render("profile");
        });
        LinearLayout.LayoutParams premiumButtonParams = new LinearLayout.LayoutParams(-1, dp(50));
        premiumButtonParams.topMargin = dp(14);
        premiumCard.addView(premiumButton, premiumButtonParams);
        content.addView(premiumCard);

        LinearLayout disclaimer = card();
        disclaimer.addView(label("Без сервера и покупок", 16, TEXT, true));
        TextView details = label("Ник, заметки, подарки и демо-Premium хранятся только на телефоне. Это не подключает аккаунт Telegram и не выдаёт настоящий Telegram Premium.", 13, MUTED, false);
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(-1, -2);
        detailsParams.topMargin = dp(7);
        disclaimer.addView(details, detailsParams);
        content.addView(disclaimer);
    }

    private void addNav(LinearLayout frame, String current) {
        LinearLayout nav = row();
        nav.setBackground(shape(PANEL, 18));
        nav.setPadding(dp(5), dp(5), dp(5), dp(5));
        String[] labels = {"Чаты", "Подарки", "Профиль"};
        String[] pages = {"chats", "gifts", "profile"};
        for (int i = 0; i < labels.length; i++) {
            final String page = pages[i];
            Button button = new Button(this);
            button.setText(labels[i]);
            button.setAllCaps(false);
            button.setTextSize(13);
            button.setTextColor(current.equals(page) ? TEXT : MUTED);
            button.setBackground(current.equals(page) ? shape(ACCENT, 13) : shape(PANEL, 13));
            button.setOnClickListener(v -> render(page));
            nav.addView(button, new LinearLayout.LayoutParams(0, dp(48), 1));
        }
        LinearLayout.LayoutParams navParams = new LinearLayout.LayoutParams(-1, -2);
        navParams.topMargin = dp(10);
        frame.addView(nav, navParams);
    }

    @Override
    public void onBackPressed() {
        render("chats");
    }
}
