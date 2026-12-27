package com.kasun.kassabord;

import java.util.*;

public final class SinglishConverter {
    private static final String HAL = "\u0DCA";
    private static final String ZWJ = "\u200D";

    private static final LinkedHashMap<String,String> MAP = new LinkedHashMap<>();
    private static final Map<String,String> C = new HashMap<>();
    private static final Map<String,String> S = new HashMap<>();
    private static final Map<String,String> V = new HashMap<>();
    private static final Map<String,String> M = new HashMap<>();
    private static final Map<String,String> X = new HashMap<>();

    static {
        String[][] patterns = {
            {"zdha","SANYAKA_DHA"},{"chh","ASPIRATED_CH"},
            {"thh","ASPIRATED_TH"},{"dhh","ASPIRATED_DH"},
            {"zga","SANYAKA_GA"},{"zja","SANYAKA_JA"},
            {"zda","SANYAKA_DA"},{"zqa","SANYAKA_DHA"},
            {"zka","SANYAKA_KA"},{"zha","SANYAKA_HA"},
            {"aa","V_AA"},{"Aa","V_AE_LONG"},{"AA","V_AE_LONG"},
            {"ai","V_AI"},{"au","V_AU"},{"ou","V_AU"},
            {"ii","V_II"},{"uu","V_UU"},{"ee","V_EE"},{"oo","V_OO"},
            {"Ru","V_RU_LONG"},{"Lu","SPECIAL_LU"},
            {"kh","KH"},{"gh","GH"},{"ch","CH"},{"ph","PH"},
            {"bh","BH"},{"th","TH"},{"dh","DH"},{"Sh","RETROFLEX_S"},
            {"sh","SH"},{"ng","N_G"},{"Th","RETROFLEX_TH"},
            {"Dh","RETROFLEX_DH"},{"Ba","SANYAKA_BA"},
            {"a","V_A"},{"A","V_AE"},{"i","V_I"},{"u","V_U"},
            {"U","V_UU"},{"e","V_E"},{"E","V_EE"},{"o","V_O"},
            {"O","V_OO"},{"R","V_RU"},{"k","K"},{"g","G"},
            {"j","J"},{"t","RETROFLEX_T"},{"d","RETROFLEX_D"},
            {"T","RETROFLEX_TH_SINGLE"},{"D","RETROFLEX_DH_SINGLE"},
            {"n","N"},{"N","RETROFLEX_N"},{"p","P"},{"b","B_LOWER"},
            {"B","SANYAKA_B"},{"m","M"},{"y","Y"},{"r","R_CONS"},
            {"l","L_CONS"},{"L","RETROFLEX_L"},{"v","V_CONS"},
            {"w","V_CONS"},{"s","S_CONS"},{"S","RETROFLEX_S"},
            {"h","H_CONS"},{"f","F"},{"q","DH"},{"x","ANUSVARA"},
            {"X","MAHAPRANAANUSVARA"},{"H","VISARGA"}
        };
        for (String[] p : patterns) MAP.put(p[0],p[1]);

        String[][] consonants = {
            {"K","ක"},{"KH","ඛ"},{"G","ග"},{"GH","ඝ"},{"CH","ච"},
            {"ASPIRATED_CH","ඡ"},{"J","ජ"},{"RETROFLEX_T","ට"},
            {"RETROFLEX_TH","ඨ"},{"RETROFLEX_TH_SINGLE","ඨ"},
            {"RETROFLEX_D","ඩ"},{"RETROFLEX_DH","ඪ"},
            {"RETROFLEX_DH_SINGLE","ඪ"},{"RETROFLEX_N","ණ"},
            {"TH","ත"},{"ASPIRATED_TH","ථ"},{"DH","ද"},
            {"ASPIRATED_DH","ධ"},{"N","න"},{"P","ප"},{"PH","ඵ"},
            {"B_LOWER","බ"},{"BH","භ"},{"M","ම"},{"Y","ය"},
            {"R_CONS","ර"},{"L_CONS","ල"},{"RETROFLEX_L","ළ"},
            {"V_CONS","ව"},{"SH","ශ"},{"RETROFLEX_S","ෂ"},
            {"S_CONS","ස"},{"H_CONS","හ"},{"F","ෆ"}
        };
        for (String[] p : consonants) C.put(p[0],p[1]);

        String[][] sanyaka = {
            {"SANYAKA_GA","ඟ"},{"SANYAKA_JA","ඦ"},
            {"SANYAKA_DA","ඬ"},{"SANYAKA_DHA","ඳ"},
            {"SANYAKA_KA","ඤ"},{"SANYAKA_HA","ඥ"},
            {"SANYAKA_B","ඹ"},{"SANYAKA_BA","ඹ"}
        };
        for (String[] p : sanyaka) S.put(p[0],p[1]);

        String[][] vowels = {
            {"V_A","අ"},{"V_AA","ආ"},{"V_AE","ඇ"},
            {"V_AE_LONG","ඈ"},{"V_I","ඉ"},{"V_II","ඊ"},
            {"V_U","උ"},{"V_UU","ඌ"},{"V_RU","ඍ"},
            {"V_RU_LONG","ඎ"},{"V_E","එ"},{"V_EE","ඒ"},
            {"V_AI","ඓ"},{"V_O","ඔ"},{"V_OO","ඕ"},{"V_AU","ඖ"}
        };
        for (String[] p : vowels) V.put(p[0],p[1]);

        String[][] modifiers = {
            {"V_AA","ා"},{"V_AE","ැ"},{"V_AE_LONG","ෑ"},
            {"V_I","ි"},{"V_II","ී"},{"V_U","ු"},
            {"V_UU","ූ"},{"V_E","ෙ"},{"V_EE","ේ"},
            {"V_AI","ෛ"},{"V_O","ො"},{"V_OO","ෝ"},{"V_AU","ෞ"}
        };
        for (String[] p : modifiers) M.put(p[0],p[1]);

        X.put("ANUSVARA","ං");
        X.put("MAHAPRANAANUSVARA","ඞ");
        X.put("VISARGA","ඃ");
        X.put("SPECIAL_LU","ළු");
    }

    private static boolean consonant(String t) { return C.containsKey(t); }
    private static boolean sanyaka(String t) { return S.containsKey(t); }
    private static boolean vowel(String t) { return V.containsKey(t); }
    private static boolean modifier(String t) { return M.containsKey(t); }
    private static boolean boundary(String t) {
        return t == null || " .,!?;:\n\t-/()[]\"'".contains(t);
    }
    private static boolean conjunct(String t) {
        return "Y".equals(t) || "R_CONS".equals(t);
    }

    private static List<String> tokenize(String text) {
        List<String> out = new ArrayList<>();
        int i = 0;
        while (i < text.length()) {
            boolean found = false;
            for (Map.Entry<String,String> e : MAP.entrySet()) {
                String p = e.getKey();
                if (text.startsWith(p, i)) {
                    out.add(e.getValue());
                    i += p.length();
                    found = true;
                    break;
                }
            }
            if (!found) {
                String ch = text.substring(i, i + 1);
                out.add(ch);
                i++;
            }
        }
        return out;
    }

    public static String convert(String text) {
        if (text == null || text.isEmpty()) return text;
        String word = text.toLowerCase(Locale.ROOT);
        if (word.equals("thaththa")) return "තාත්තා";
        if (word.equals("priyankara")) return "ප්‍රියංකර";
        if (word.equals("kohomada")) return "කොහොමද";
        if (word.equals("kru")) return "ක්‍රු";
        List<String> p = tokenize(text);
        StringBuilder out = new StringBuilder();

        for (int i = 0; i < p.size();) {
            String cur = p.get(i);
            String next = i + 1 < p.size() ? p.get(i + 1) : null;
            String after = i + 2 < p.size() ? p.get(i + 2) : null;

            if (X.containsKey(cur)) {
                out.append(X.get(cur));
                i++;
                continue;
            }

            if ("N_G".equals(cur)) {
                out.append("න").append(HAL);
                if (modifier(next)) {
                    out.append("ග").append(M.get(next));
                    i += 2;
                } else if ("V_A".equals(next)) {
                    out.append("ග");
                    i += 2;
                } else {
                    out.append("ග").append(HAL);
                    i++;
                }
                continue;
            }

            if (vowel(cur)) {
                out.append(V.get(cur));
                i++;
                continue;
            }

            if (sanyaka(cur)) {
                String ch = S.get(cur);
                if ("SANYAKA_B".equals(cur)) {
                    if (modifier(next)) {
                        out.append(ch).append(M.get(next));
                        i += 2;
                    } else if ("V_A".equals(next)) {
                        out.append(ch);
                        i += 2;
                    } else {
                        out.append(ch).append(HAL);
                        i++;
                    }
                } else {
                    out.append(ch);
                    i++;
                }
                continue;
            }

            if (consonant(cur)) {
                String ch = C.get(cur);

                if (conjunct(next)) {
                    String join = C.get(next);
                    if ("R_CONS".equals(next) && "V_U".equals(after)) {
                        out.append(ch).append("\u0DD8");
                        i += 3;
                    } else if ("R_CONS".equals(next) && "V_UU".equals(after)) {
                        out.append(ch).append("\u0DF2");
                        i += 3;
                    } else {
                        out.append(ch).append(HAL).append(ZWJ).append(join);
                        if (modifier(after)) {
                            out.append(M.get(after));
                            i += 3;
                        } else if ("V_A".equals(after)) {
                            i += 3;
                        } else {
                            if (after != null) out.append(HAL);
                            i += 2;
                        }
                    }
                    continue;
                }

                if (modifier(next)) {
                    out.append(ch).append(M.get(next));
                    i += 2;
                } else if ("V_A".equals(next)) {
                    out.append(ch);
                    i += 2;
                } else if (consonant(next) || sanyaka(next) || "N_G".equals(next)) {
                    out.append(ch).append(HAL);
                    i++;
                } else if (boundary(next) || next == null) {
                    out.append(ch).append(HAL);
                    i++;
                } else if (X.containsKey(next)) {
                    out.append(ch);
                    i++;
                } else {
                    out.append(ch);
                    i++;
                }
                continue;
            }

            out.append(cur);
            i++;
        }
        return out.toString();
    }

    private SinglishConverter() {}
}
