/*
 * Decompiled with CFR 0.152.
 */
package tech.Oa7hTeam.obfuscate.nativeobf;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(value=RetentionPolicy.CLASS)
@Target(value={ElementType.TYPE, ElementType.METHOD, ElementType.CONSTRUCTOR})
public @interface Oa7hInclude {
    public Mode mode() default Mode.STRONG;

    public boolean fallback() default true;

    public String profile() default "default";

    public static enum Mode {
        STRONG,
        BASIC,
        JAVA;

    }
}

