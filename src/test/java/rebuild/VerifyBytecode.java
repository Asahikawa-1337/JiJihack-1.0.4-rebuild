package rebuild;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipFile;

/** Load without class initialization: does not start the mod or load its native libraries. */
public final class VerifyBytecode {
    public static void main(String[] args) throws Exception {
        List<URL> urls = new ArrayList<>();
        urls.add(new File(args[0]).toURI().toURL());
        for (int i = 1; i < args.length; i++) {
            for (String item : args[i].split(File.pathSeparator)) {
                File f = new File(item);
                if (f.exists()) urls.add(f.toURI().toURL());
            }
        }
        List<String> names = new ArrayList<>();
        try (ZipFile zip = new ZipFile(args[0])) {
            for (var entry : Collections.list(zip.entries())) {
                String n = entry.getName();
                if (n.endsWith(".class")) names.add(n.substring(0, n.length()-6).replace('/', '.'));
            }
        }
        int good = 0, bad = 0;
        try (var loader = new URLClassLoader(urls.toArray(URL[]::new), VerifyBytecode.class.getClassLoader())) {
            for (String name : names) {
                try {
                    Class<?> c = Class.forName(name, false, loader);
                    c.getDeclaredFields();
                    c.getDeclaredMethods();
                    c.getDeclaredConstructors();
                    good++;
                } catch (Throwable t) {
                    bad++;
                    System.out.println("[FAIL] " + name + " -> " + t);
                }
            }
        }
        System.out.println("BYTECODE TOTAL=" + names.size() + " OK=" + good + " FAIL=" + bad);
        if (bad != 0) throw new AssertionError("Bytecode linkage failures: " + bad);
    }
}