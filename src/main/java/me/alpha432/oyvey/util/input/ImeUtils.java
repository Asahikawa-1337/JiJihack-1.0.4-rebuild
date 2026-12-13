/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Library
 *  com.sun.jna.Memory
 *  com.sun.jna.Native
 *  com.sun.jna.Pointer
 */
package me.alpha432.oyvey.util.input;

import com.sun.jna.Library;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.management.HotSpotDiagnosticMXBean;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

public final class ImeUtils {
    private static final String DLL_RESOURCE = "assets/lalahack/win/TsfImeFix.dll";
    private static final int PF_AVX2_INSTRUCTIONS_AVAILABLE = 40;
    private static final int MAX_CANDIDATES = 9;
    private static final int BUFFER_CHARS = 1024;
    private static Memory sharedBuffer;
    private static TsfNative tsf;
    private static volatile boolean initialized;
    private static Pointer savedContext;
    private static boolean imeAllowed;

    private ImeUtils() {
    }

    public static boolean isAvailable() {
        return tsf != null;
    }

    public static void startImeMonitor() {
        if (tsf == null || initialized) {
            return;
        }
        try {
            initialized = tsf.TSF_Init() != 0;
        }
        catch (Throwable ignored) {
            initialized = false;
        }
    }

    public static void stopImeMonitor() {
        if (tsf == null || !initialized) {
            return;
        }
        try {
            tsf.TSF_Cleanup();
        }
        catch (Throwable throwable) {
        }
        finally {
            initialized = false;
        }
    }

    public static void setImeAllowed(boolean allowed) {
        if (!ImeUtils.isWindows() || allowed == imeAllowed) {
            return;
        }
        try {
            Pointer window = Win32API.USER32.GetForegroundWindow();
            if (window == null) {
                return;
            }
            if (allowed) {
                if (savedContext != null) {
                    Win32API.IMM32.ImmAssociateContext(window, savedContext);
                }
                imeAllowed = true;
                return;
            }
            Pointer context = Win32API.IMM32.ImmGetContext(window);
            if (context != null) {
                savedContext = context;
                Win32API.IMM32.ImmReleaseContext(window, context);
            }
            Win32API.IMM32.ImmAssociateContext(window, Pointer.NULL);
            imeAllowed = false;
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static ImeData getImeData() {
        ImeData data = new ImeData();
        Memory buffer = sharedBuffer;
        if (!initialized || tsf == null || buffer == null) {
            return data;
        }
        try {
            int length = tsf.TSF_GetComposition((Pointer)buffer, 1024);
            if (length > 0) {
                data.composition = new String(buffer.getCharArray(0L, Math.min(length, 1024)));
            }
            int count = Math.min(tsf.TSF_GetCandidateCount(), 9);
            for (int index = 0; index < count; ++index) {
                int candidateLength = tsf.TSF_GetCandidate(index, (Pointer)buffer, 1024);
                if (candidateLength <= 0) continue;
                data.candidates.add(index + 1 + ". " + new String(buffer.getCharArray(0L, Math.min(candidateLength, 1024))));
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return data;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static TsfNative loadNative() {
        try {
            byte[] payload;
            try (InputStream stream = ImeUtils.class.getClassLoader().getResourceAsStream(DLL_RESOURCE);){
                if (stream == null) {
                    TsfNative tsfNative = null;
                    return tsfNative;
                }
                payload = stream.readAllBytes();
            }
            Path directory = Path.of(System.getProperty("java.io.tmpdir"), "lalahack-native");
            Files.createDirectories(directory, new FileAttribute[0]);
            Path extracted = directory.resolve("TsfImeFix-" + ImeUtils.digest(payload) + ".dll");
            if (Files.isRegularFile(extracted, new LinkOption[0])) {
                if (Files.size(extracted) == (long)payload.length) return (TsfNative)Native.load((String)extracted.toAbsolutePath().toString(), TsfNative.class);
            }
            Path staging = Files.createTempFile(directory, "TsfImeFix-", ".tmp", new FileAttribute[0]);
            try {
                Files.write(staging, payload, new OpenOption[0]);
                Files.move(staging, extracted, StandardCopyOption.ATOMIC_MOVE);
                return (TsfNative)Native.load((String)extracted.toAbsolutePath().toString(), TsfNative.class);
            }
            catch (Throwable raced) {
                Files.deleteIfExists(staging);
                if (Files.isRegularFile(extracted, new LinkOption[0])) return (TsfNative)Native.load((String)extracted.toAbsolutePath().toString(), TsfNative.class);
                return null;
            }
        }
        catch (Throwable ignored) {
            return null;
        }
    }

    private static String digest(byte[] payload) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(payload), 0, 8);
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    private static boolean isAvx2Supported() {
        try {
            HotSpotDiagnosticMXBean bean = ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class);
            if (bean != null) {
                return Integer.parseInt(bean.getVMOption("UseAVX").getValue().trim()) >= 2;
            }
        }
        catch (Throwable bean) {
            // empty catch block
        }
        try {
            return Kernel32API.INSTANCE.IsProcessorFeaturePresent(40);
        }
        catch (Throwable ignored) {
            return false;
        }
    }

    static {
        imeAllowed = true;
        if (ImeUtils.isWindows() && ImeUtils.isAvx2Supported() && (tsf = ImeUtils.loadNative()) != null) {
            try {
                sharedBuffer = new Memory(2048L);
            }
            catch (Throwable ignored) {
                tsf = null;
            }
        }
    }

    public static interface TsfNative
    extends Library {
        public int TSF_Init();

        public void TSF_Cleanup();

        public int TSF_GetComposition(Pointer var1, int var2);

        public int TSF_GetCandidateCount();

        public int TSF_GetCandidate(int var1, Pointer var2, int var3);
    }

    public static interface Win32API
    extends Library {
        public static final Win32API IMM32 = (Win32API)Native.load((String)"imm32", Win32API.class);
        public static final Win32API USER32 = (Win32API)Native.load((String)"user32", Win32API.class);

        public Pointer GetForegroundWindow();

        public Pointer ImmGetContext(Pointer var1);

        public Pointer ImmAssociateContext(Pointer var1, Pointer var2);

        public boolean ImmReleaseContext(Pointer var1, Pointer var2);
    }

    public static final class ImeData {
        public String composition = "";
        public List<String> candidates = new ArrayList<String>();
    }

    private static interface Kernel32API
    extends Library {
        public static final Kernel32API INSTANCE = (Kernel32API)Native.load((String)"kernel32", Kernel32API.class);

        public boolean IsProcessorFeaturePresent(int var1);
    }
}

