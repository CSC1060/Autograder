import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * The toolkit every assignment's Tests.java uses.
 *
 * A Tests.java file looks like this:
 *
 *   public class Tests {
 *       public static void run(Grader g) {
 *           g.test("add(2, 3) returns 5", 2, () -> {
 *               g.assertEquals(5, g.callAny("Calculator", "add", 2, 3));
 *           });
 *       }
 *   }
 *
 * Tests reach student code through reflection (newInstance, call, callStatic,
 * callAny, runMain). That way a missing or misnamed method fails only the tests
 * that need it instead of stopping the whole submission from compiling.
 * Tests may refer directly to files the teacher provides (interfaces, Maze.java,
 * PictureLibrary.java), because those are always compiled first.
 */
public class Grader {

    /** A test body. It may throw anything; a thrown exception fails the test. */
    public interface Body {
        void run() throws Throwable;
    }

    /** Thrown by the assert methods. Its message is what the student sees. */
    public static class Failure extends RuntimeException {
        public Failure(String message) { super(message); }
    }

    /** One registered test and, after it runs, its result. */
    public static class TestCase {
        public final String name;
        public final double points;
        public final boolean hidden;
        public final Body body;
        public boolean passed;
        public double earned;
        public String message = "";
        public String output = "";
        public String status = "not_run"; // passed, partial, failed, error, timeout, not_run

        TestCase(String name, double points, boolean hidden, Body body) {
            this.name = name;
            this.points = points;
            this.hidden = hidden;
            this.body = body;
        }
    }

    final List<TestCase> tests = new ArrayList<>();
    final ClassLoader loader;
    final Path sourceDir;
    final Path outDir;
    final List<String> studentFiles;

    /** Partial credit set by the running test (0..1), or -1 if not set. */
    double partial = -1;

    /** Everything student code prints during the current test. */
    ByteArrayOutputStream captured = new ByteArrayOutputStream();

    static final int OUTPUT_LIMIT = 8000;

    /** Above zero while runMain or captureOutput is collecting output. */
    int captureDepth = 0;

    Grader(ClassLoader loader, Path sourceDir, Path outDir, List<String> studentFiles) {
        this.loader = loader;
        this.sourceDir = sourceDir;
        this.outDir = outDir;
        this.studentFiles = studentFiles;
    }

    // ------------------------------------------------------------------
    // Registering tests
    // ------------------------------------------------------------------

    /** A visible test: students see its name, result and failure message. */
    public void test(String name, double points, Body body) {
        tests.add(new TestCase(name, points, false, body));
    }

    /**
     * A hidden test: students see its name and whether it passed, but not the
     * failure message or output. (The test source is still public on GitHub.)
     */
    public void hiddenTest(String name, double points, Body body) {
        tests.add(new TestCase(name, points, true, body));
    }

    /**
     * Give partial credit for the running test, from 0.0 to 1.0. If the test
     * finishes without failing, the student earns this fraction of its points.
     */
    public void partialCredit(double fraction) {
        partial = Math.max(0, Math.min(1, fraction));
    }

    // ------------------------------------------------------------------
    // Assertions
    // ------------------------------------------------------------------

    public void fail(String message) {
        throw new Failure(message);
    }

    public void assertTrue(boolean condition, String message) {
        if (!condition) throw new Failure(message);
    }

    public void assertFalse(boolean condition, String message) {
        if (condition) throw new Failure(message);
    }

    public void assertEquals(Object expected, Object actual) {
        assertEquals(expected, actual, null);
    }

    /** Numbers compare by value, so assertEquals(5, 5L) and assertEquals(2.0, 2) pass. */
    public void assertEquals(Object expected, Object actual, String message) {
        if (valuesEqual(expected, actual)) return;
        String detail = "Expected " + show(expected) + " but got " + show(actual);
        throw new Failure(message == null ? detail : message + "\n" + detail);
    }

    public void assertClose(double expected, Object actual, double tolerance) {
        assertClose(expected, actual, tolerance, null);
    }

    public void assertClose(double expected, Object actual, double tolerance, String message) {
        if (!(actual instanceof Number)) {
            fail((message == null ? "" : message + "\n") + "Expected a number close to "
                    + expected + " but got " + show(actual));
        }
        double a = ((Number) actual).doubleValue();
        if (Math.abs(a - expected) > tolerance) {
            String detail = "Expected " + expected + " (within " + tolerance + ") but got " + a;
            throw new Failure(message == null ? detail : message + "\n" + detail);
        }
    }

    /** Compares printed output, ignoring trailing spaces and Windows/Mac line endings. */
    public void assertOutputEquals(String expected, String actual) {
        assertOutputEquals(expected, actual, null);
    }

    public void assertOutputEquals(String expected, String actual, String message) {
        String e = normalizeOutput(expected);
        String a = normalizeOutput(actual);
        if (e.equals(a)) return;
        String detail = "Expected output:\n" + e + "\n\nYour output:\n" + a;
        throw new Failure(message == null ? detail : message + "\n" + detail);
    }

    public void assertOutputContains(String expectedPiece, String actual) {
        assertOutputContains(expectedPiece, actual, null);
    }

    public void assertOutputContains(String expectedPiece, String actual, String message) {
        if (actual == null || !normalizeOutput(actual).contains(normalizeOutput(expectedPiece))) {
            throw new Failure((message == null ? "" : message + "\n")
                    + "Expected the output to contain:\n" + expectedPiece
                    + "\n\nYour output:\n" + normalizeOutput(actual));
        }
    }

    /**
     * Checks that line number lineNumber (1-based) of the output matches exactly,
     * ignoring trailing spaces. Gives a message that names the line.
     */
    public void assertLine(int lineNumber, String expected, String output) {
        List<String> ls = lines(output);
        if (lineNumber > ls.size()) {
            fail("Line " + lineNumber + " should be:\n" + expected + "\n\nbut your program only printed "
                    + ls.size() + " line" + (ls.size() == 1 ? "" : "s") + ".");
        }
        String got = ls.get(lineNumber - 1);
        if (!got.equals(rstrip(expected))) {
            fail("Line " + lineNumber + " should be:\n" + expected + "\n\nYour line " + lineNumber + ":\n" + got);
        }
    }

    /** Passes if body throws the given exception type (or a subclass). */
    public void assertThrows(Class<? extends Throwable> type, Body body, String message) {
        try {
            body.run();
        } catch (Throwable t) {
            Throwable real = unwrap(t);
            if (type.isInstance(real)) return;
            throw new Failure((message == null ? "" : message + "\n") + "Expected "
                    + type.getSimpleName() + " but got " + real.getClass().getSimpleName());
        }
        throw new Failure((message == null ? "" : message + "\n") + "Expected "
                + type.getSimpleName() + " to be thrown, but nothing was thrown");
    }

    // ------------------------------------------------------------------
    // Reaching student code
    // ------------------------------------------------------------------

    /** Loads a student class by name. Fails the test if it does not exist. */
    public Class<?> cls(String className) {
        try {
            return Class.forName(className, true, loader);
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            throw new Failure("Could not find a class named " + className
                    + ". Check the spelling and capitalization of your class name.");
        } catch (ExceptionInInitializerError e) {
            throw new StudentException(e.getCause());
        }
    }

    public boolean hasClass(String className) {
        try {
            Class.forName(className, false, loader);
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    /** Returns the first of these class names that exists, or fails naming all of them. */
    public String firstClass(String... names) {
        for (String n : names) if (hasClass(n)) return n;
        fail("Could not find a class named " + String.join(" or ", names) + ".");
        return null;
    }

    /** Creates an object: newInstance("Dog", "Rex", 3) runs new Dog("Rex", 3). */
    public Object newInstance(String className, Object... args) {
        Class<?> c = cls(className);
        for (Constructor<?> ctor : c.getDeclaredConstructors()) {
            if (matches(ctor.getParameterTypes(), args)) {
                PrintStream oldOut = System.out;
                PrintStream tee = new PrintStream(new TeeStream(captured, null), true, StandardCharsets.UTF_8);
                try {
                    ctor.setAccessible(true);
                    if (captureDepth == 0) System.setOut(tee);
                    return ctor.newInstance(convertArgs(ctor.getParameterTypes(), args));
                } catch (InvocationTargetException e) {
                    throw new StudentException(e.getCause());
                } catch (ReflectiveOperationException e) {
                    throw new Failure("Could not create a " + className + ": " + e);
                } finally {
                    tee.flush();
                    System.setOut(oldOut);
                }
            }
        }
        throw new Failure("Could not find a constructor " + className + "("
                + describeArgTypes(args) + "). Check your constructor's parameters.");
    }

    /** Calls an instance method: call(dog, "getName") runs dog.getName(). */
    public Object call(Object target, String methodName, Object... args) {
        if (target == null) throw new Failure("Tried to call " + methodName + " on null");
        return invoke(target.getClass(), target, methodName, false, args);
    }

    /** Calls a static method: callStatic("MathUtil", "max", 3, 7). */
    public Object callStatic(String className, String methodName, Object... args) {
        return invoke(cls(className), null, methodName, true, args);
    }

    /**
     * Calls a method whether the student made it static or not. If it isn't
     * static, a new object is made with the no-argument constructor first.
     */
    public Object callAny(String className, String methodName, Object... args) {
        Class<?> c = cls(className);
        for (Method m : c.getDeclaredMethods()) {
            if (m.getName().equals(methodName) && Modifier.isStatic(m.getModifiers())
                    && matches(m.getParameterTypes(), args)) {
                return invoke(c, null, methodName, true, args);
            }
        }
        for (Method m : c.getDeclaredMethods()) {
            if (m.getName().equals(methodName) && !Modifier.isStatic(m.getModifiers())
                    && matches(m.getParameterTypes(), args)) {
                return invoke(c, newInstance(className), methodName, false, args);
            }
        }
        // Neither matched: let invoke produce the clearest message.
        return invoke(c, null, methodName, true, args);
    }

    /** Calls the first of several method names that exists (for accepted misspellings). */
    public Object callFirst(Object target, String[] methodNames, Object... args) {
        for (String n : methodNames) {
            if (hasMethodNamed(target.getClass(), n)) return call(target, n, args);
        }
        fail("Could not find a method named " + String.join(" or ", methodNames));
        return null;
    }

    public boolean hasMethodNamed(Class<?> c, String name) {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) if (m.getName().equals(name)) return true;
        }
        return false;
    }

    public boolean hasMethod(String className, String methodName, Class<?>... paramTypes) {
        try {
            cls(className).getDeclaredMethod(methodName, paramTypes);
            return true;
        } catch (Throwable e) {
            return false;
        }
    }

    /** Finds a declared method or fails with a clear message. */
    public Method method(String className, String methodName, Class<?>... paramTypes) {
        try {
            return cls(className).getDeclaredMethod(methodName, paramTypes);
        } catch (NoSuchMethodException e) {
            throw new Failure("Could not find " + methodName + "(" + typeList(paramTypes)
                    + ") in " + className);
        }
    }

    /** Checks a method's return type, e.g. requireReturnType("Calc","add",int.class,int.class,int.class). */
    public void requireReturnType(String className, String methodName, Class<?> returnType,
                                  Class<?>... paramTypes) {
        Method m = method(className, methodName, paramTypes);
        if (!m.getReturnType().equals(returnType)) {
            fail(methodName + " should return " + returnType.getSimpleName() + " but returns "
                    + m.getReturnType().getSimpleName());
        }
    }

    /** Checks that every instance field of a class is private (AP CSA encapsulation). */
    public void requirePrivateFields(String className) {
        for (Field f : cls(className).getDeclaredFields()) {
            int mod = f.getModifiers();
            if (Modifier.isStatic(mod) || f.isSynthetic()) continue;
            if (!Modifier.isPrivate(mod)) fail("The field " + f.getName() + " in " + className
                    + " should be private");
        }
    }

    /** The instance (non-static) fields a class declares itself. */
    public List<Field> instanceFields(String className) {
        List<Field> out = new ArrayList<>();
        for (Field f : cls(className).getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) out.add(f);
        }
        return out;
    }

    /** Checks the class declares a final instance field of the given type. */
    public void requireFinalField(String className, Class<?> type, String what) {
        for (Field f : instanceFields(className)) {
            if (f.getType().equals(type) && Modifier.isFinal(f.getModifiers())) return;
        }
        fail(className + " should declare " + what + " as a final " + type.getSimpleName()
                + " instance variable.");
    }

    /** Checks that child directly extends parent. */
    public void requireExtends(String child, String parent) {
        Class<?> c = cls(child);
        Class<?> p = cls(parent);
        if (c.getSuperclass() != p) {
            fail(child + " should extend " + parent + " (it extends "
                    + c.getSuperclass().getSimpleName() + ").");
        }
    }

    /** Checks that a class implements an interface. */
    public void requireImplements(String className, String iface) {
        Class<?> c = cls(className);
        Class<?> i = cls(iface);
        if (!i.isAssignableFrom(c)) fail(className + " should implement " + iface + ".");
    }

    /** Reads a field directly, even a private one. */
    public Object getField(Object target, String fieldName) {
        Class<?> c = target.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            } catch (IllegalAccessException e) {
                throw new Failure("Could not read field " + fieldName);
            }
        }
        throw new Failure("Could not find a field named " + fieldName);
    }

    /** Reads a static field of a class (student or provided). */
    public Object getStatic(String className, String fieldName) {
        try {
            Field f = cls(className).getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(null);
        } catch (ReflectiveOperationException e) {
            throw new Failure("Could not read " + className + "." + fieldName);
        }
    }

    /**
     * Runs a class's main method and returns what it printed.
     * Anything in input is fed to System.in, so Scanner-based programs work:
     * runMain("Greeter", "Ada\n") answers the first nextLine() with "Ada".
     */
    public String runMain(String className, String input, String... args) {
        Class<?> c = cls(className);
        Method main;
        try {
            main = c.getMethod("main", String[].class);
        } catch (NoSuchMethodException e) {
            throw new Failure(className + " needs a public static void main(String[] args) method");
        }
        InputStream oldIn = System.in;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        PrintStream oldOut = System.out;
        PrintStream tee = new PrintStream(new TeeStream(buf, captured), true, StandardCharsets.UTF_8);
        try {
            System.setIn(new ByteArrayInputStream(
                    (input == null ? "" : input).getBytes(StandardCharsets.UTF_8)));
            System.setOut(tee);
            captureDepth++;
            main.invoke(null, (Object) args);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof java.util.NoSuchElementException) {
                throw new Failure("Your program asked for more input than the test gave it.\n"
                        + "Output so far:\n" + buf.toString(StandardCharsets.UTF_8));
            }
            throw new StudentException(cause);
        } catch (IllegalAccessException e) {
            throw new Failure("main must be public");
        } finally {
            captureDepth--;
            tee.flush();
            System.setOut(oldOut);
            System.setIn(oldIn);
        }
        return buf.toString(StandardCharsets.UTF_8);
    }

    /** Captures everything printed while body runs (for void methods that print). */
    public String captureOutput(Body body) throws Throwable {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        PrintStream oldOut = System.out;
        PrintStream tee = new PrintStream(new TeeStream(buf, captured), true, StandardCharsets.UTF_8);
        System.setOut(tee);
        captureDepth++;
        try {
            body.run();
        } finally {
            captureDepth--;
            tee.flush();
            System.setOut(oldOut);
        }
        return buf.toString(StandardCharsets.UTF_8);
    }

    /** Output split into lines, with trailing spaces removed. */
    public List<String> lines(String output) {
        String n = normalizeOutput(output);
        if (n.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(n.split("\n", -1)));
    }

    /** The source code of a student file, for style checks like "uses a for loop". */
    public String source(String fileName) {
        try {
            return Files.readString(sourceDir.resolve(fileName), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new Failure("Could not find the file " + fileName);
        }
    }

    /** The source of whichever of these files the student turned in. */
    public String sourceOfFirst(String... fileNames) {
        for (String f : fileNames) {
            if (studentFiles.contains(f)) return source(f);
        }
        fail("Could not find " + String.join(" or ", fileNames));
        return null;
    }

    /** The student's source with comments and string literals removed. */
    public String codeOnly(String fileName) {
        return stripCommentsAndStrings(source(fileName));
    }

    /** Just the comments in a student file. */
    public String commentsOnly(String fileName) {
        return extractComments(source(fileName));
    }

    /** True if the code (ignoring comments and strings) contains a for, while or do loop. */
    public boolean usesLoop(String code) {
        String c = stripCommentsAndStrings(code);
        return c.matches("(?s).*\\b(for|while)\\s*\\(.*") || c.matches("(?s).*\\bdo\\s*\\{.*");
    }

    /** Absolute path to a data file the teacher provided (e.g. animalList.txt). */
    public String dataPath(String fileName) {
        return sourceDir.resolve(fileName).toAbsolutePath().toString();
    }

    /** A writable path for files a test needs to create. */
    public String scratchPath(String fileName) {
        try {
            Path dir = outDir.resolve("scratch");
            Files.createDirectories(dir);
            return dir.resolve(fileName).toAbsolutePath().toString();
        } catch (Exception e) {
            throw new Failure("Could not create a scratch file");
        }
    }

    // ------------------------------------------------------------------
    // Internals
    // ------------------------------------------------------------------

    /** Wraps an exception thrown by student code so the report can explain it. */
    public static class StudentException extends RuntimeException {
        public StudentException(Throwable cause) { super(cause); }
    }

    private Object invoke(Class<?> c, Object target, String name, boolean wantStatic, Object[] args) {
        List<Method> candidates = new ArrayList<>();
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            candidates.addAll(Arrays.asList(k.getDeclaredMethods()));
        }
        boolean sawName = false;
        for (Method m : candidates) {
            if (!m.getName().equals(name)) continue;
            sawName = true;
            if (Modifier.isStatic(m.getModifiers()) != wantStatic) continue;
            if (!matches(m.getParameterTypes(), args)) continue;
            PrintStream oldOut = System.out;
            PrintStream tee = new PrintStream(new TeeStream(captured, null), true, StandardCharsets.UTF_8);
            try {
                m.setAccessible(true);
                if (captureDepth == 0) System.setOut(tee);
                return m.invoke(target, convertArgs(m.getParameterTypes(), args));
            } catch (InvocationTargetException e) {
                throw new StudentException(e.getCause());
            } catch (IllegalAccessException e) {
                throw new Failure("Could not call " + name + ": " + e.getMessage());
            } finally {
                tee.flush();
                System.setOut(oldOut);
            }
        }
        String kind = wantStatic ? "static method " : "method ";
        if (sawName) {
            throw new Failure("Found " + name + " in " + c.getSimpleName() + ", but not as a "
                    + kind + name + "(" + describeArgTypes(args) + "). Check its parameters"
                    + (wantStatic ? " and that it is static." : " and that it is not static."));
        }
        throw new Failure("Could not find a method " + name + "(" + describeArgTypes(args)
                + ") in " + c.getSimpleName() + ". Check the spelling and capitalization.");
    }

    private static boolean matches(Class<?>[] params, Object[] args) {
        if (args == null) args = new Object[0];
        if (params.length != args.length) return false;
        for (int i = 0; i < params.length; i++) {
            if (!fits(params[i], args[i])) return false;
        }
        return true;
    }

    private static boolean fits(Class<?> p, Object arg) {
        if (arg == null) return !p.isPrimitive();
        Class<?> a = arg.getClass();
        if (!p.isPrimitive()) return p.isAssignableFrom(a);
        // Allow Java's widening conversions, e.g. an int argument for a double parameter.
        if (p == int.class) return a == Integer.class || a == Short.class || a == Byte.class
                || a == Character.class;
        if (p == long.class) return a == Long.class || a == Integer.class || a == Short.class
                || a == Byte.class || a == Character.class;
        if (p == double.class) return a == Double.class || a == Float.class || a == Long.class
                || a == Integer.class || a == Short.class || a == Byte.class;
        if (p == float.class) return a == Float.class || a == Long.class || a == Integer.class
                || a == Short.class || a == Byte.class;
        if (p == boolean.class) return a == Boolean.class;
        if (p == char.class) return a == Character.class;
        if (p == short.class) return a == Short.class || a == Byte.class;
        if (p == byte.class) return a == Byte.class;
        return false;
    }

    private static Object[] convertArgs(Class<?>[] params, Object[] args) {
        if (args == null) return new Object[0];
        Object[] out = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            Object a = args[i];
            Class<?> p = params[i];
            if (a instanceof Number && p.isPrimitive()) {
                Number n = (Number) a;
                if (p == double.class) a = n.doubleValue();
                else if (p == float.class) a = n.floatValue();
                else if (p == long.class) a = n.longValue();
                else if (p == int.class) a = n.intValue();
                else if (p == short.class) a = n.shortValue();
            } else if (a instanceof Character && (p == int.class || p == long.class)) {
                a = (p == int.class) ? (Object) (int) (Character) a : (Object) (long) (Character) a;
            }
            out[i] = a;
        }
        return out;
    }

    static boolean valuesEqual(Object e, Object a) {
        if (e instanceof Number && a instanceof Number) {
            Number en = (Number) e, an = (Number) a;
            boolean decimal = e instanceof Double || e instanceof Float
                    || a instanceof Double || a instanceof Float;
            if (decimal) return Math.abs(en.doubleValue() - an.doubleValue()) < 1e-9;
            return en.longValue() == an.longValue();
        }
        if (e != null && a != null && e.getClass().isArray() && a.getClass().isArray()) {
            return Arrays.deepEquals(new Object[]{e}, new Object[]{a});
        }
        return Objects.equals(e, a);
    }

    static String show(Object o) {
        if (o == null) return "null";
        if (o instanceof String) return "\"" + o + "\"";
        if (o instanceof Character) return "'" + o + "'";
        if (o.getClass().isArray()) {
            String s = Arrays.deepToString(new Object[]{o});
            return s.substring(1, s.length() - 1);
        }
        return String.valueOf(o);
    }

    private static String describeArgTypes(Object[] args) {
        if (args == null || args.length == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < args.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(args[i] == null ? "null" : primitiveName(args[i].getClass()));
        }
        return sb.toString();
    }

    private static String typeList(Class<?>[] types) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < types.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(types[i].getSimpleName());
        }
        return sb.toString();
    }

    private static String primitiveName(Class<?> c) {
        if (c == Integer.class) return "int";
        if (c == Double.class) return "double";
        if (c == Boolean.class) return "boolean";
        if (c == Character.class) return "char";
        if (c == Long.class) return "long";
        if (c == Float.class) return "float";
        return c.getSimpleName();
    }

    static String rstrip(String s) {
        return s.replaceAll("\\s+$", "");
    }

    static String normalizeOutput(String s) {
        if (s == null) return "";
        String[] lines = s.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        StringBuilder sb = new StringBuilder();
        for (String line : lines) sb.append(rstrip(line)).append('\n');
        return sb.toString().replaceAll("\\n+$", "");
    }

    static Throwable unwrap(Throwable t) {
        while ((t instanceof StudentException || t instanceof InvocationTargetException)
                && t.getCause() != null) {
            t = t.getCause();
        }
        return t;
    }

    static String stripCommentsAndStrings(String src) {
        StringBuilder out = new StringBuilder();
        int i = 0, n = src.length();
        while (i < n) {
            char ch = src.charAt(i);
            if (ch == '/' && i + 1 < n && src.charAt(i + 1) == '/') {
                while (i < n && src.charAt(i) != '\n') i++;
            } else if (ch == '/' && i + 1 < n && src.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n && !(src.charAt(i) == '*' && src.charAt(i + 1) == '/')) i++;
                i += 2;
            } else if (ch == '"' || ch == '\'') {
                char q = ch;
                out.append(q).append(q);
                i++;
                while (i < n && src.charAt(i) != q) {
                    if (src.charAt(i) == '\\') i++;
                    i++;
                }
                i++;
            } else {
                out.append(ch);
                i++;
            }
        }
        return out.toString();
    }

    static String extractComments(String src) {
        StringBuilder out = new StringBuilder();
        int i = 0, n = src.length();
        while (i < n) {
            char ch = src.charAt(i);
            if (ch == '/' && i + 1 < n && src.charAt(i + 1) == '/') {
                int start = i + 2;
                while (i < n && src.charAt(i) != '\n') i++;
                out.append(src, start, i).append('\n');
            } else if (ch == '/' && i + 1 < n && src.charAt(i + 1) == '*') {
                int start = i + 2;
                i += 2;
                while (i + 1 < n && !(src.charAt(i) == '*' && src.charAt(i + 1) == '/')) i++;
                out.append(src, start, Math.min(i, n)).append('\n');
                i += 2;
            } else if (ch == '"' || ch == '\'') {
                char q = ch;
                i++;
                while (i < n && src.charAt(i) != q) {
                    if (src.charAt(i) == '\\') i++;
                    i++;
                }
                i++;
            } else {
                i++;
            }
        }
        return out.toString();
    }

    String takeOutput() {
        String s = captured.toString(StandardCharsets.UTF_8);
        captured = new ByteArrayOutputStream();
        if (s.length() > OUTPUT_LIMIT) s = s.substring(0, OUTPUT_LIMIT) + "\n…(output cut off)";
        return s;
    }

    /** Writes to two streams at once, with a size cap so runaway printing can't eat memory. */
    static class TeeStream extends java.io.OutputStream {
        final ByteArrayOutputStream a, b;
        int written = 0;
        TeeStream(ByteArrayOutputStream a, ByteArrayOutputStream b) { this.a = a; this.b = b; }
        @Override public void write(int x) {
            if (written++ > 200_000) return;
            a.write(x);
            if (b != null) b.write(x);
        }
    }
}
