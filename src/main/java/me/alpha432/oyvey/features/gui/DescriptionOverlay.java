/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 */
package me.alpha432.oyvey.features.gui;

import java.util.ArrayList;
import java.util.List;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.features.modules.client.ClickGuiModule;
import me.alpha432.oyvey.features.modules.client.DescModule;
import me.alpha432.oyvey.util.font.FontRenderUtil;
import me.alpha432.oyvey.util.render.RenderUtil;
import me.alpha432.oyvey.util.render.StrinovaBlur;
import net.minecraft.class_332;

public final class DescriptionOverlay {
    private static final int MAX_TEXT_WIDTH = 240;
    private static final int PADDING = 5;
    private static final int MOUSE_OFFSET_X = 12;
    private static final int MOUSE_OFFSET_Y = 8;
    private static String description;
    private static boolean enabled;

    private DescriptionOverlay() {
    }

    public static void beginFrame() {
        description = null;
        DescModule module = OyVey.moduleManager == null ? null : OyVey.moduleManager.getModuleByClass(DescModule.class);
        enabled = module != null && module.isEnabled();
    }

    public static void offer(String value) {
        if (!enabled || value == null || value.isBlank()) {
            return;
        }
        description = value.strip();
    }

    public static void render(class_332 context, int mouseX, int mouseY) {
        if (!enabled || description == null || description.isBlank()) {
            return;
        }
        int maximumWidth = Math.max(32, Math.min(240, context.method_51421() - 10));
        List<String> lines = DescriptionOverlay.wrap(description, maximumWidth);
        if (lines.isEmpty()) {
            return;
        }
        int textWidth = 0;
        for (String line : lines) {
            textWidth = Math.max(textWidth, FontRenderUtil.width(line));
        }
        int lineHeight = Math.max(9, FontRenderUtil.height());
        int boxWidth = textWidth + 10;
        int boxHeight = lines.size() * lineHeight + 10;
        int left = mouseX + 12;
        int top = mouseY + 8;
        if (left + boxWidth > context.method_51421() - 5) {
            left = mouseX - 12 - boxWidth;
        }
        left = Math.max(5, Math.min(left, context.method_51421() - boxWidth - 5));
        if (top + boxHeight > context.method_51443() - 5) {
            top = context.method_51443() - boxHeight - 5;
        }
        top = Math.max(5, top);
        ClickGuiModule settings = ClickGuiModule.getInstance();
        if (settings != null && settings.blur.getValue().booleanValue()) {
            StrinovaBlur.drawRect(context, settings.blurRadius.getValue(), left, top, boxWidth, boxHeight, 0x77000000, (float)settings.blurStrength.getValue().intValue() / 100.0f);
        } else {
            RenderUtil.rect(context, (float)left, (float)top, (float)(left + boxWidth), (float)(top + boxHeight), 0x77000000);
        }
        for (int index = 0; index < lines.size(); ++index) {
            FontRenderUtil.draw(context, lines.get(index), (double)(left + 5), (double)(top + 5 + index * lineHeight), -1, false);
        }
    }

    private static List<String> wrap(String text, int maximumWidth) {
        ArrayList<String> lines = new ArrayList<String>();
        for (String paragraph : text.replace('\r', '\n').split("\\n", -1)) {
            if (paragraph.isBlank()) {
                lines.add("");
                continue;
            }
            StringBuilder current = new StringBuilder();
            for (String word : paragraph.trim().split("\\s+")) {
                if (current.length() == 0) {
                    DescriptionOverlay.appendWord(lines, current, word, maximumWidth);
                    continue;
                }
                String candidate = String.valueOf(current) + " " + word;
                if (FontRenderUtil.width(candidate) <= maximumWidth) {
                    current.append(' ').append(word);
                    continue;
                }
                lines.add(current.toString());
                current.setLength(0);
                DescriptionOverlay.appendWord(lines, current, word, maximumWidth);
            }
            if (current.length() <= 0) continue;
            lines.add(current.toString());
        }
        return lines;
    }

    private static void appendWord(List<String> lines, StringBuilder current, String word, int maximumWidth) {
        int codePoint;
        if (FontRenderUtil.width(word) <= maximumWidth) {
            current.append(word);
            return;
        }
        StringBuilder segment = new StringBuilder();
        for (int offset = 0; offset < word.length(); offset += Character.charCount(codePoint)) {
            codePoint = word.codePointAt(offset);
            String character = new String(Character.toChars(codePoint));
            if (segment.length() > 0 && FontRenderUtil.width(String.valueOf(segment) + character) > maximumWidth) {
                lines.add(segment.toString());
                segment.setLength(0);
            }
            segment.append(character);
        }
        current.append((CharSequence)segment);
    }
}

