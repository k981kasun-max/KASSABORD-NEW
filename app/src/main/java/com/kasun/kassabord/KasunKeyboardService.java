package com.kasun.kassabord;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.Gravity;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;

public class KasunKeyboardService extends InputMethodService {

    private LinearLayout keyboard;
    private int mode = 0;
    private boolean shifted = false;
    private String phoneticBuffer = "";

    private final String[][] english = {
        {"q","w","e","r","t","y","u","i","o","p"},
        {"a","s","d","f","g","h","j","k","l"},
        {"⇧","z","x","c","v","b","n","m","⌫"},
        {"?123",",","SPACE",".","↵"}
    };

    private final String[][] sinhala = {
        {"්","අ","ආ","ඇ","ඈ","ඉ","ඊ","උ","ඌ","එ"},
        {"ක","ග","ච","ජ","ට","ඩ","ත","ද","න"},
        {"ප","බ","ම","ය","ර","ල","ව","ස","⌫"},
        {"?123","ABC","SPACE",".","↵"}
    };

    private final String[][] numbers = {
        {"1","2","3","4","5","6","7","8","9","0"},
        {"@","#","$","%","&","-","+","(",")","/"},
        {"*","\"","'",":",";","!","?","⌫"},
        {"ABC",",","SPACE",".","↵"}
    };

    @Override
    public View onCreateInputView() {
        buildKeyboard();
        return keyboard;
    }


    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    private void buildKeyboard() {
        if (keyboard == null) {
            keyboard = new LinearLayout(this);
        } else {
            keyboard.removeAllViews();
        }
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(dp(4), dp(5), dp(4), dp(5));
        keyboard.setBackgroundColor(Color.rgb(8,8,8));

        LinearLayout modes = new LinearLayout(this);
        modes.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        Button lang = makeButton("🌐 " + new String[]{"EN","සිං","සිංලිෂ්","123"}[mode] + " ▾", true);
        modes.addView(lang, new LinearLayout.LayoutParams(dp(125), dp(38)));
        lang.setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, lang);
            String[] labels = {"🇬🇧 English", "🇱🇰 සිංහල", "🔤 සිංලිෂ්", "🔢 Numbers"};
            for (int i = 0; i < labels.length; i++) menu.getMenu().add(0, i, i, labels[i]);
            menu.setOnMenuItemClickListener(item -> {
                finishPhonetic();
                mode = item.getItemId();
                shifted = false;
                buildKeyboard();
                return true;
            });
            menu.show();
        });
        keyboard.addView(modes);

        String[][] rows = mode == 0 ? english :
                          mode == 1 ? sinhala :
                          mode == 2 ? english : numbers;

        for (String[] row : rows) {
            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER);
            line.setOrientation(LinearLayout.HORIZONTAL);

            for (String key : row) {
                if ((mode == 0 || mode == 2) && shifted && key.matches("[a-z]")) key = key.toUpperCase();
                final String pressedKey = key;
                Button b = makeButton(key.equals("SPACE") ? "KASSABORD" : key, false);
                LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(0, dp(47), 1f);
                p.setMargins(dp(2), dp(3), dp(2), dp(3));
                line.addView(b, p);
                b.setOnClickListener(v -> pressKey(pressedKey));
            }
            keyboard.addView(line);
        }
    }

    private Button makeButton(String text, boolean selected) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(Color.rgb(255,200,75));
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, text.length() > 3 ? 10 : 17);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setPadding(0,0,0,0);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(selected ? Color.rgb(100,15,20) : Color.rgb(28,28,28));
        bg.setCornerRadius(dp(7));
        bg.setStroke(dp(1), Color.rgb(229,9,20));
        b.setBackground(bg);
        return b;
    }

    private void finishPhonetic() {
        if (mode == 2 && !phoneticBuffer.isEmpty()) {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.commitText(convertWord(phoneticBuffer), 1);
            phoneticBuffer = "";
        }
    }

    private String convertWord(String word) {
        return SinglishConverter.convert(word);
    }

    private void pressKey(String key) {
        InputConnection ic = getCurrentInputConnection();


        if (key.equals("ABC")) {
            finishPhonetic();
            mode = 0;
            buildKeyboard();
            return;
        }

        if (key.equals("?123")) {
            finishPhonetic();
            mode = 3;
            buildKeyboard();
            return;
        }

        if (key.equals("⇧")) { shifted = !shifted; buildKeyboard(); return; }
        if (ic == null) return;
        if (key.equals("SPACE")) {
            if (mode == 2 && !phoneticBuffer.isEmpty()) {
                ic.commitText(convertWord(phoneticBuffer) + " ", 1);
                phoneticBuffer = "";
            } else {
                ic.commitText(" ", 1);
            }
            return;
        }

        if (key.equals("⌫")) {
            if (mode == 2 && !phoneticBuffer.isEmpty()) {
                phoneticBuffer = phoneticBuffer.substring(0, phoneticBuffer.length() - 1);
                ic.setComposingText(
                    phoneticBuffer.isEmpty() ? "" : convertWord(phoneticBuffer), 1);
            } else {
                ic.deleteSurroundingText(1, 0);
            }
            return;
        }

        if (key.equals("↵")) {
            finishPhonetic();
            ic.commitText("\n", 1);
            return;
        }


        if (mode == 2 && key.matches("[a-zA-Z]")) {
            phoneticBuffer += key;
            ic.setComposingText(convertWord(phoneticBuffer), 1);
            if (shifted) { shifted = false; buildKeyboard(); }
            return;
        }

        if (mode == 2 && key.length() == 1) {
            finishPhonetic();
        }

        ic.commitText(key, 1);
        if (mode == 0 && shifted && key.matches("[A-Z]")) {
            shifted = false;
            buildKeyboard();
        }
    }
}
