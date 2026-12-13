/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.render.shader;

public final class EntityShaderSource {
    private EntityShaderSource() {
    }

    public static String skipEmptyTiles(String source) {
        String helper = "uniform sampler2D MaskOccupancy;\nuniform int MaskTileSize;\nbool hasNearbyMask() {\n    if (MaskTileSize <= 0) return true;\n    ivec2 size = textureSize(DiffuseSampler, 0);\n    ivec2 pixel = ivec2(texCoord * vec2(size));\n    // One extra texel covers interpolation and float rounding at the edge.\n    ivec2 lo = max(pixel - ivec2(quality + 1), ivec2(0)) / MaskTileSize;\n    ivec2 hi = min(pixel + ivec2(quality + 1), size - 1) / MaskTileSize;\n    return texelFetch(MaskOccupancy, lo, 0).r > 0.0\n        || texelFetch(MaskOccupancy, ivec2(hi.x, lo.y), 0).r > 0.0\n        || texelFetch(MaskOccupancy, ivec2(lo.x, hi.y), 0).r > 0.0\n        || texelFetch(MaskOccupancy, hi, 0).r > 0.0;\n}\n";
        String main = "void main() {";
        if (!source.contains(main)) {
            throw new IllegalArgumentException("Missing entity shader entrypoint");
        }
        return source.replace(main, helper + "\nvoid main() {\n    if (!hasNearbyMask()) discard;");
    }

    /*
     * WARNING - void declaration
     */
    public static String optimizeOutlineSampling(String path, String source) {
        if ("glow.fsh".equals(path) || !source.contains("uniform int quality;")) {
            return source;
        }
        source = source.replace("uniform int quality;", "uniform int quality;\nuniform int sampleStep;\nuniform float sampleWeight;");
        source = source.replace("for (int x = -quality; x <= quality; x++)", "for (int x = -quality; x <= quality; x += sampleStep)");
        source = source.replace("for (int y = -quality; y <= quality; y++)", "for (int y = -quality; y <= quality; y += sampleStep)");
        source = source.replace("for (int x = -quality; x < quality + 1; x++)", "for (int x = -quality; x < quality + 1; x += sampleStep)");
        source = source.replace("for (int y = -quality; y < quality + 1; y++)", "for (int y = -quality; y < quality + 1; y += sampleStep)");
        StringBuilder optimized = new StringBuilder(source.length() + 256);
        for (String string : source.split("\\R", -1)) {
            String line = string;
            int semicolon;
            String trimmed = string.trim();
            if (string.contains("vec2 offset = vec2(x, y);") && !trimmed.startsWith("//")) {
                optimized.append(string).append('\n');
                optimized.append("            if (dot(offset, offset) > float(quality * quality)) continue;\n");
                continue;
            }
            if (string.contains("alphaOutline +=") && !trimmed.startsWith("//") && (semicolon = string.indexOf(59)) >= 0) {
                line = string.substring(0, semicolon) + " * sampleWeight" + string.substring(semicolon);
                line = line + "\n                if (alphaOutline >= 1.0) { x = quality; break; }";
            }
            optimized.append(line).append('\n');
        }
        return optimized.toString();
    }
}

