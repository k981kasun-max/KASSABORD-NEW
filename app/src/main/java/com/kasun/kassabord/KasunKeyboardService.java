package com.kasun.kassabord;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.Gravity;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import java.util.HashMap;
import java.util.Map;

public class KasunKeyboardService extends InputMethodService {

    private LinearLayout keyboard;
    private int mode = 0;
    private String phoneticBuffer = "";
    private final Map<String,String> words = new HashMap<>();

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
        loadWords();
        buildKeyboard();
        return keyboard;
    }

    private void loadWords() {
        words.put("amma", "අම්මා");
        words.put("thaththa", "තාත්තා");
        words.put("appa", "අප්පා");
        words.put("mama", "මම");
        words.put("api", "අපි");
        words.put("oya", "ඔයා");
        words.put("oyata", "ඔයාට");
        words.put("mata", "මට");
        words.put("hari", "හරි");
        words.put("kohomada", "කොහොමද");
        words.put("lassanai", "ලස්සනයි");
        words.put("gedara", "ගෙදර");
        words.put("yanawa", "යනවා");
        words.put("enawa", "එනවා");
        words.put("karanna", "කරන්න");
        words.put("puluwan", "පුළුවන්");
        words.put("ayubowan", "ආයුබෝවන්");
        words.put("istuthi", "ස්තුතියි");
        words.put("suba", "සුබ");
        words.put("priyankara", "ප්‍රියංකර");
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    private void buildKeyboard() {
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(dp(4), dp(5), dp(4), dp(5));
        keyboard.setBackgroundColor(Color.rgb(8,8,8));

        LinearLayout modes = new LinearLayout(this);
        modes.setGravity(Gravity.CENTER);
        String[] names = {"EN", "සිං", "සිංලිෂ්", "123"};
        for (int i = 0; i < names.length; i++) {
            final int selected = i;
            Button b = makeButton(names[i], i == mode);
            modes.addView(b, new LinearLayout.LayoutParams(0, dp(36), 1f));
            b.setOnClickListener(v -> {
                finishPhonetic();
                mode = selected;
                buildKeyboard();
            });
        }
        keyboard.addView(modes);

        String[][] rows = mode == 0 ? english :
                          mode == 1 ? sinhala :
                          mode == 2 ? english : numbers;

        for (String[] row : rows) {
            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER);
            line.setOrientation(LinearLayout.HORIZONTAL);

            for (String key : row) {
                Button b = makeButton(key.equals("SPACE") ? "KASSABORD" : key, false);
                LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(0, dp(47), 1f);
                p.setMargins(dp(2), dp(3), dp(2), dp(3));
                line.addView(b, p);
                b.setOnClickListener(v -> pressKey(key));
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
        String result = words.get(word.toLowerCase());
        return result != null ? result : word;
    }

    private void pressKey(String key) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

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

        if (key.equals("⇧")) return;

        if (mode == 2 && key.matches("[a-zA-Z]")) {
            phoneticBuffer += key.toLowerCase();
            ic.setComposingText(convertWord(phoneticBuffer), 1);
            return;
        }

        if (mode == 2 && key.length() == 1) {
            finishPhonetic();
        }

        ic.commitText(key, 1);
    }
}
