/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.render;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import me.alpha432.oyvey.OyVey;

public final class IrisLanguageCompat {
    private static Access access;
    private static Object previousPack;
    private static Object previousLanguages;
    private static String selectedLocale;
    private static boolean failed;

    private IrisLanguageCompat() {
    }

    public static String selectedLocale(Object languages) {
        if (failed) {
            return null;
        }
        try {
            Object pack;
            if (access == null) {
                access = new Access();
            }
            if ((pack = ((Optional)IrisLanguageCompat.access.currentPack.invoke(null, new Object[0])).orElse(null)) != previousPack) {
                previousPack = pack;
                previousLanguages = null;
                selectedLocale = null;
                if (pack != null) {
                    previousLanguages = IrisLanguageCompat.access.languageMap.invoke(pack, new Object[0]);
                    Object options = IrisLanguageCompat.access.packOptions.invoke(pack, new Object[0]);
                    Object optionSet = IrisLanguageCompat.access.optionSet.invoke(options, new Object[0]);
                    if (!((Map)IrisLanguageCompat.access.stringOptions.invoke(optionSet, new Object[0])).containsKey("LALA_LANGUAGE_MODE")) {
                        return null;
                    }
                    Object values = IrisLanguageCompat.access.optionValues.invoke(options, new Object[0]);
                    String mode = (String)IrisLanguageCompat.access.stringValue.invoke(values, "LALA_LANGUAGE_MODE");
                    selectedLocale = switch (mode == null ? "0" : mode) {
                        case "1" -> "zh_cn";
                        case "2" -> "en_us";
                        default -> null;
                    };
                }
            }
            return languages == previousLanguages ? selectedLocale : null;
        }
        catch (ReflectiveOperationException | RuntimeException exception) {
            failed = true;
            OyVey.LOGGER.warn("Could not read Iris LanguageMode; using game language", (Throwable)exception);
            return null;
        }
    }

    private static final class Access {
        private final Method currentPack = Class.forName("net.irisshaders.iris.Iris").getMethod("getCurrentPack", new Class[0]);
        private final Class<?> packClass = Class.forName("net.irisshaders.iris.shaderpack.ShaderPack");
        private final Method languageMap = this.packClass.getMethod("getLanguageMap", new Class[0]);
        private final Method packOptions = this.packClass.getMethod("getShaderPackOptions", new Class[0]);
        private final Method optionValues = Class.forName("net.irisshaders.iris.shaderpack.option.ShaderPackOptions").getMethod("getOptionValues", new Class[0]);
        private final Method optionSet = Class.forName("net.irisshaders.iris.shaderpack.option.ShaderPackOptions").getMethod("getOptionSet", new Class[0]);
        private final Method stringOptions = Class.forName("net.irisshaders.iris.shaderpack.option.OptionSet").getMethod("getStringOptions", new Class[0]);
        private final Method stringValue = Class.forName("net.irisshaders.iris.shaderpack.option.values.OptionValues").getMethod("getStringValueOrDefault", String.class);

        private Access() throws ReflectiveOperationException {
        }
    }
}

