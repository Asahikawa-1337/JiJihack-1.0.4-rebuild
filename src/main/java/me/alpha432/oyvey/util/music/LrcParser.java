/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.music;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import me.alpha432.oyvey.util.music.LrcLine;

public final class LrcParser {
    private static final Pattern TAG = Pattern.compile("\\[(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?]");

    private LrcParser() {
    }

    public static List<LrcLine> parse(String lrc) {
        String[] lines;
        if (lrc == null || lrc.isBlank()) {
            return List.of();
        }
        ArrayList<LrcLine> out = new ArrayList<LrcLine>();
        for (String raw : lines = lrc.split("\\r?\\n")) {
            String text;
            String line;
            if (raw == null || (line = raw.trim()).isEmpty()) continue;
            Matcher m = TAG.matcher(line);
            int lastEnd = 0;
            ArrayList<Long> times = new ArrayList<Long>();
            while (m.find()) {
                lastEnd = m.end();
                int mm = Integer.parseInt(m.group(1));
                int ss = Integer.parseInt(m.group(2));
                String msStr = m.group(3);
                int ms = 0;
                if (msStr != null && !msStr.isEmpty()) {
                    ms = msStr.length() == 1 ? Integer.parseInt(msStr) * 100 : (msStr.length() == 2 ? Integer.parseInt(msStr) * 10 : Integer.parseInt(msStr.substring(0, 3)));
                }
                times.add((long)mm * 60000L + (long)ss * 1000L + (long)ms);
            }
            if (times.isEmpty()) continue;
            String string = text = lastEnd < line.length() ? line.substring(lastEnd).trim() : "";
            if (text.isEmpty()) {
                text = " ";
            }
            for (Long t : times) {
                out.add(new LrcLine(t, text));
            }
        }
        out.sort(Comparator.comparingLong(LrcLine::timeMs));
        return out;
    }

    public static int findLineIndex(List<LrcLine> lines, long timeMs) {
        if (lines == null || lines.isEmpty()) {
            return -1;
        }
        int lo = 0;
        int hi = lines.size() - 1;
        int ans = -1;
        while (lo <= hi) {
            int mid = lo + hi >>> 1;
            long t = lines.get(mid).timeMs();
            if (t <= timeMs) {
                ans = mid;
                lo = mid + 1;
                continue;
            }
            hi = mid - 1;
        }
        return ans;
    }
}

