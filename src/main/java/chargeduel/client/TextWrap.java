package chargeduel.client;

import java.awt.FontMetrics;
import java.util.ArrayList;
import java.util.List;

/**
 * 依寬度把文字切成多行。
 * 中文每個字都可以斷行；英文、數字（例如 1.3、50%）視為一整塊不切開；
 * 標點符號（，。！？）不會出現在行首。
 */
public final class TextWrap {

    private static final String NO_LINE_START = "，。！？、：；）」』～…,.!?:;)%";

    private TextWrap() {
    }

    public static List<String> wrap(String text, FontMetrics fm, int maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String token : tokens(text)) {
            if (line.length() > 0 && fm.stringWidth(line + token) > maxWidth) {
                lines.add(line.toString());
                line.setLength(0);
            }
            line.append(token);
        }
        if (line.length() > 0) {
            lines.add(line.toString());
        }
        return lines;
    }

    /** 切成「不能再分開」的小塊。 */
    private static List<String> tokens(String text) {
        List<String> tokens = new ArrayList<>();
        int i = 0;
        while (i < text.length()) {
            int start = i;
            if (isWordChar(text.charAt(i))) {
                while (i < text.length() && isWordChar(text.charAt(i))) {
                    i++;
                }
            } else {
                i++;
            }
            // 後面接著的標點符號黏在這一塊上
            while (i < text.length() && NO_LINE_START.indexOf(text.charAt(i)) >= 0) {
                i++;
            }
            tokens.add(text.substring(start, i));
        }
        return tokens;
    }

    private static boolean isWordChar(char c) {
        return (c < 128 && Character.isLetterOrDigit(c)) || c == '.' || c == '×' || c == '%';
    }
}
