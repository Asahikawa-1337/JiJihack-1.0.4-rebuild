package rebuild;

import bichi.event.system.Listener;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.alpha432.oyvey.features.commands.argument.EnumArgumentType;
import me.alpha432.oyvey.features.commands.argument.GreedyArgumentType;
import me.alpha432.oyvey.features.commands.argument.NumberArgumentType;
import me.alpha432.oyvey.features.settings.EnumConverter;
import me.alpha432.oyvey.util.music.LrcParser;
import me.alpha432.oyvey.util.render.shader.EntityShaderSource;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Deterministic local tests only: no entrypoint, game, native loading or network. */
public final class RebuildSelfTest {
    private static int checks;
    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        checks++;
        System.out.println("[PASS] " + name);
    }
    private enum Mode {
        FIRST { @Override public String toString() { return "Alpha"; } }, SECOND
    }
    private static final class Host {
        int count;
        private void receive(String event) { count += event.length(); }
    }
    public static void main(String[] args) throws Throwable {
        var numbers = NumberArgumentType.number(Double.class, NumberArgumentType.minMax(0.0, 10.0));
        check(numbers.parse(new StringReader("2.5")) == 2.5, "Double command parsing retains numeric type");
        boolean rejected = false;
        try { numbers.parse(new StringReader("11.5")); }
        catch (CommandSyntaxException expected) { rejected = true; }
        check(rejected, "Double command range validation");
        check(NumberArgumentType.number(Integer.class).parse(new StringReader("17")) == 17, "Integer command parsing");
        check(NumberArgumentType.number(Float.class).parse(new StringReader("1.25")) == 1.25f, "Float command parsing");
        check(NumberArgumentType.number(Long.class).parse(new StringReader("4000000000")) == 4000000000L, "Long command parsing");
        var greedy = new GreedyArgumentType<>(IntegerArgumentType.integer(), Integer.class);
        check(Arrays.equals(greedy.parse(new StringReader("1 2 3")), new Integer[]{1, 2, 3}), "Generic greedy parser returns Integer[]");
        var enumType = EnumArgumentType._enum(Mode.FIRST.getClass().asSubclass(Mode.class));
        check(enumType.parse(new StringReader("alpha")) == Mode.FIRST, "Enum anonymous subclass and case-insensitive parser");
        check(EnumConverter.increaseEnum(Mode.SECOND) == Mode.FIRST, "Enum cycling wraps without erasing type");
        var host = new Host();
        var listener = Listener.of(host, 7, Host.class.getDeclaredMethod("receive", String.class));
        listener.invoke("abcd");
        check(host.count == 4 && listener.priority() == 7 && listener.host() == host, "Private listener LambdaMetafactory dispatch");
        var lrc = LrcParser.parse("[00:02.50]second\n[00:01.1][00:03.123]中文");
        check(lrc.size() == 3 && lrc.getFirst().timeMs() == 1100 && lrc.getLast().timeMs() == 3123, "LRC multi-tag ordering and precision");
        check(LrcParser.findLineIndex(lrc, 2600) == 1, "LRC lyric timeline lookup");
        check(LrcParser.parse("").isEmpty() && LrcParser.parse(null).isEmpty(), "LRC empty input");
        String fixture = "/assets/lalahack/shaders/earthhack/glow.fsh";
        try (var in = RebuildSelfTest.class.getResourceAsStream(fixture)) {
            check(in != null, "Original glow shader fixture packaged");
            String shader = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            check(EntityShaderSource.optimizeOutlineSampling("glow.fsh", shader).equals(shader), "Glow shader left unchanged");
        }
        fixture = "/assets/lalahack/shaders/earthhack/circle.fsh";
        try (var in = RebuildSelfTest.class.getResourceAsStream(fixture)) {
            check(in != null, "Original circle shader fixture packaged");
            String original = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            String optimized = EntityShaderSource.optimizeOutlineSampling("circle.fsh", original);
            check(optimized.contains("uniform int sampleStep;") && optimized.contains("uniform float sampleWeight;"), "Real shader sampling uniform restoration");
            check(optimized.lines().count() >= original.lines().count(), "Shader transform retains source lines");
            check(EntityShaderSource.skipEmptyTiles(optimized).contains("if (!hasNearbyMask()) discard;"), "Mask occupancy transform retains shader entrypoint");
        }
        System.out.println("SELFTEST CHECKS=" + checks + " PASS");
    }
}
