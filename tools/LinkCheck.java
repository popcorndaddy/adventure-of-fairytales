import org.objectweb.asm.*;
import java.util.*; import java.util.zip.*; import java.io.*;
public class LinkCheck {
    static Map<String, byte[]> cp = new HashMap<>();
    static void load(String jar) throws Exception { try (ZipFile z = new ZipFile(jar)) { for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements();) { ZipEntry en = e.nextElement(); if (en.getName().endsWith(".class") && !cp.containsKey(en.getName())) cp.put(en.getName(), z.getInputStream(en).readAllBytes()); } } }
    static Map<String, String[]> info = new HashMap<>();   // super + interfaces
    static Map<String, Set<String>> members = new HashMap<>();
    static boolean index(String c) {
        if (info.containsKey(c)) return true;
        byte[] b = cp.get(c + ".class");
        if (b == null) { try { Class.forName(c.replace('/', '.'), false, null); return true; } catch (Throwable t) { return false; } }
        Set<String> m = new HashSet<>(); List<String> sup = new ArrayList<>();
        new ClassReader(b).accept(new ClassVisitor(Opcodes.ASM9) {
            public void visit(int v, int a, String n, String s, String sp, String[] it) { if (sp != null) sup.add(sp); if (it != null) sup.addAll(Arrays.asList(it)); }
            public FieldVisitor visitField(int a, String n, String d, String s, Object v) { m.add("F" + n + d); return null; }
            public MethodVisitor visitMethod(int a, String n, String d, String s, String[] e) { m.add("M" + n + d); return null; }
        }, ClassReader.SKIP_CODE);
        info.put(c, sup.toArray(new String[0])); members.put(c, m); return true;
    }
    static boolean has(String c, String key) {
        if (c.startsWith("[")) return true;
        if (!index(c)) return false;
        if (!members.containsKey(c)) { // JDK class: check reflectively
            try {
                Class<?> k = Class.forName(c.replace('/', '.'), false, null);
                String nm = key.substring(1, key.indexOf(key.charAt(0) == 'F' ? key.substring(1).replaceAll("^[^L\\[ZBCSIJFD(]*", "").isEmpty() ? "" : "" : "("));
                if (key.charAt(0) == 'M') { String mn = key.substring(1, key.indexOf('(')); if (mn.equals("<init>")) return true; for (java.lang.reflect.Method m : k.getMethods()) if (m.getName().equals(mn)) return true; for (java.lang.reflect.Method m : k.getDeclaredMethods()) if (m.getName().equals(mn)) return true; return false; }
                return true;
            } catch (Throwable t) { return false; }
        }
        if (members.get(c).contains(key)) return true;
        for (String s : info.get(c)) if (has(s, key)) return true;
        return false;
    }
    public static void main(String[] a) throws Exception {
        for (int i = 1; i < a.length; i++) load(a[i]);
        Map<String, byte[]> mine = new HashMap<>();
        try (ZipFile z = new ZipFile(a[0])) { for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements();) { ZipEntry en = e.nextElement(); if (en.getName().endsWith(".class")) { byte[] b = z.getInputStream(en).readAllBytes(); mine.put(en.getName(), b); cp.put(en.getName(), b); } } }
        Set<String> bad = new TreeSet<>(); int n = 0;
        for (byte[] b : mine.values()) {
            new ClassReader(b).accept(new ClassVisitor(Opcodes.ASM9) {
                public MethodVisitor visitMethod(int acc, String nm, String ds, String s, String[] ex) {
                    return new MethodVisitor(Opcodes.ASM9) {
                        public void visitMethodInsn(int op, String o, String n2, String d, boolean itf) { check(o, "M" + n2 + d); }
                        public void visitFieldInsn(int op, String o, String n2, String d) { check(o, "F" + n2 + d); }
                        void check(String o, String k) { if (!has(o, k)) bad.add(o + " " + k); }
                    };
                }
            }, 0);
            n++;
        }
        System.out.println("dbg Mob members=" + (index("net/minecraft/world/entity/Mob") ? members.getOrDefault("net/minecraft/world/entity/Mob", Set.of()).size() : -1) + " cpSize=" + cp.size() + " getNavigation=" + has("net/minecraft/world/entity/Mob","MgetNavigation()Lnet/minecraft/world/entity/ai/navigation/PathNavigation;")); System.out.println("classes checked " + n + ", unresolved " + bad.size());
        for (String s : bad) System.out.println("  MISSING " + s);
    }
}
