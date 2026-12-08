import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Runs one submission. The web page calls:
 *
 *   Harness <harnessDir> <sourceDir> <outDir> <timeoutMs> <testsFile>
 *           <studentFile>... [--provided <providedFile>...]
 *
 * Provided files are .java files the teacher supplies (interfaces, Maze.java,
 * PictureLibrary.java). They are compiled with the student's files and the
 * tests can use them directly.
 *
 * 1. Compiles the student's files (plus provided files). Reports compiler errors.
 * 2. Compiles the assignment's Tests.java against them.
 * 3. Runs each registered test with a time limit.
 * 4. Writes outDir/results.json after every test, so a crash or System.exit()
 *    in student code still leaves the results gathered so far.
 */
public class Harness {

    static Path resultsFile;
    static String compileOutput = "";
    static String status = "running";
    static String statusMessage = "";
    static boolean finished = false;
    static Grader grader;

    public static void main(String[] args) throws Exception {
        String harnessDir = args[0];
        Path sourceDir = Paths.get(args[1]);
        Path outDir = Paths.get(args[2]);
        long timeoutMs = Long.parseLong(args[3]);
        String testsFile = args[4];
        List<String> studentFiles = new ArrayList<>();
        List<String> providedFiles = new ArrayList<>();
        boolean inProvided = false;
        for (String a : Arrays.asList(args).subList(5, args.length)) {
            if (a.equals("--provided")) { inProvided = true; continue; }
            (inProvided ? providedFiles : studentFiles).add(a);
        }

        Path classesDir = outDir.resolve("classes");
        Files.createDirectories(classesDir);
        resultsFile = outDir.resolve("results.json");
        write();

        try {
            // Step 1: the student's code plus the teacher's provided files.
            List<String> studentArgs = new ArrayList<>(Arrays.asList(
                    "-d", classesDir.toString(),
                    "-cp", harnessDir,
                    "-encoding", "UTF-8",
                    "-nowarn", "-Xlint:none", "-Xmaxerrs", "25"));
            for (String f : studentFiles) studentArgs.add(sourceDir.resolve(f).toString());
            for (String f : providedFiles) studentArgs.add(sourceDir.resolve(f).toString());
            Compiled c1 = compile(studentArgs);
            if (!c1.ok) {
                status = "compile_error";
                statusMessage = "Your code didn't compile, so no tests could run. "
                        + "Fix the errors below and submit again.";
                compileOutput = c1.output;
                listTestsWithoutRunning(harnessDir, sourceDir, outDir, testsFile, studentFiles,
                        providedFiles, "Not run because your code didn't compile.");
                finish();
                return;
            }

            // Step 2: the assignment's tests, compiled against everything above.
            List<String> testArgs = new ArrayList<>(Arrays.asList(
                    "-d", classesDir.toString(),
                    "-cp", harnessDir + File.pathSeparator + classesDir,
                    "-encoding", "UTF-8", "-nowarn", "-Xlint:none",
                    sourceDir.resolve(testsFile).toString()));
            Compiled c2 = compile(testArgs);
            if (!c2.ok) {
                status = "test_compile_error";
                statusMessage = "Your code compiled, but the tests couldn't connect to it. "
                        + "Make sure your class and method names match the assignment exactly.";
                compileOutput = c2.output;
                listTestsWithoutRunning(harnessDir, sourceDir, outDir, testsFile, studentFiles,
                        providedFiles, "Not run because the tests couldn't connect to your code.");
                finish();
                return;
            }

            // Step 3: load everything and collect the tests.
            URLClassLoader loader = new URLClassLoader(
                    new URL[]{classesDir.toUri().toURL()}, Harness.class.getClassLoader());
            Thread.currentThread().setContextClassLoader(loader);
            grader = new Grader(loader, sourceDir, outDir, studentFiles);
            String testsClass = testsFile.replaceAll("\\.java$", "");
            Class<?> tc = Class.forName(testsClass, true, loader);
            Method run = tc.getMethod("run", Grader.class);
            run.invoke(null, grader);
            write();

            // Step 4: run them one at a time.
            for (int i = 0; i < grader.tests.size(); i++) {
                Grader.TestCase t = grader.tests.get(i);
                boolean timedOut = runOne(t, timeoutMs);
                write();
                if (timedOut) {
                    for (int j = i + 1; j < grader.tests.size(); j++) {
                        Grader.TestCase rest = grader.tests.get(j);
                        rest.status = "not_run";
                        rest.message = "Skipped because an earlier test ran out of time.";
                    }
                    status = "timeout";
                    statusMessage = "A test ran longer than " + (timeoutMs / 1000.0)
                            + " seconds, which usually means an infinite loop. "
                            + "Reload the page before you submit again.";
                    finish();
                    return;
                }
            }
            status = "ok";
            finish();
        } catch (Throwable t) {
            status = "internal_error";
            StringWriter sw = new StringWriter();
            Grader.unwrap(t).printStackTrace(new PrintWriter(sw));
            statusMessage = "The autograder itself hit a problem. Tell your teacher.";
            compileOutput = sw.toString();
            finish();
        }
    }

    /**
     * When student code doesn't compile, still show the list of tests and the
     * total points. Tests.java is compiled with only the teacher's provided files.
     */
    static void listTestsWithoutRunning(String harnessDir, Path sourceDir, Path outDir,
                                        String testsFile, List<String> studentFiles,
                                        List<String> providedFiles, String reason) {
        try {
            Path dir = outDir.resolve("tests-only");
            Files.createDirectories(dir);
            List<String> a = new ArrayList<>(Arrays.asList(
                    "-d", dir.toString(), "-cp", harnessDir, "-encoding", "UTF-8",
                    "-nowarn", "-Xlint:none", "-implicit:class", "-sourcepath", sourceDir.toString(),
                    sourceDir.resolve(testsFile).toString()));
            Compiled c = compile(a);
            if (!c.ok) {
                // Tests may refer to student classes directly; fall back to provided files only.
                a = new ArrayList<>(Arrays.asList(
                        "-d", dir.toString(), "-cp", harnessDir, "-encoding", "UTF-8",
                        "-nowarn", "-Xlint:none", sourceDir.resolve(testsFile).toString()));
                for (String f : providedFiles) a.add(sourceDir.resolve(f).toString());
                c = compile(a);
                if (!c.ok) return;
            }
            URLClassLoader loader = new URLClassLoader(
                    new URL[]{dir.toUri().toURL()}, Harness.class.getClassLoader());
            grader = new Grader(loader, sourceDir, outDir, studentFiles);
            Class<?> tc = Class.forName(testsFile.replaceAll("\\.java$", ""), false, loader);
            tc.getMethod("run", Grader.class).invoke(null, grader);
            for (Grader.TestCase t : grader.tests) {
                t.status = "not_run";
                t.message = reason;
            }
        } catch (Throwable ignored) {
            grader = null;
        }
    }

    /** Runs one test on its own thread. Returns true if it ran out of time. */
    static boolean runOne(Grader.TestCase t, long timeoutMs) throws InterruptedException {
        final Throwable[] thrown = new Throwable[1];
        grader.partial = -1;
        grader.takeOutput();
        // A large stack so deep (but correct) recursion doesn't overflow.
        Thread th = new Thread(null, () -> {
            try {
                t.body.run();
            } catch (Throwable e) {
                thrown[0] = e;
            }
        }, "test", 256L * 1024 * 1024);
        th.setDaemon(true);
        th.start();
        th.join(timeoutMs);
        t.output = grader.takeOutput();

        if (th.isAlive()) {
            t.status = "timeout";
            t.passed = false;
            t.earned = 0;
            t.message = "This test didn't finish within " + (timeoutMs / 1000.0)
                    + " seconds. Look for a loop that never ends or recursion without a base case.";
            return true;
        }

        Throwable e = thrown[0];
        if (e == null) {
            t.passed = grader.partial < 0 || grader.partial >= 1;
            t.earned = grader.partial < 0 ? t.points : t.points * grader.partial;
            t.status = t.passed ? "passed" : (t.earned > 0 ? "partial" : "failed");
            if (!t.passed && t.message.isEmpty()) t.message = "Partial credit.";
            return false;
        }

        t.passed = false;
        t.earned = 0;
        if (e instanceof Grader.Failure) {
            t.status = "failed";
            t.message = e.getMessage();
            if (grader.partial > 0) {
                // A test can award part of its points and still explain what's missing.
                t.earned = t.points * grader.partial;
                t.status = "partial";
            }
        } else if (e instanceof AssertionError) {
            t.status = "failed";
            t.message = String.valueOf(e.getMessage());
        } else if (e instanceof Grader.StudentException) {
            t.status = "error";
            t.message = explain(Grader.unwrap(e));
        } else if (e instanceof ClassCastException) {
            t.status = "failed";
            t.message = "Your method returned the wrong type of value. (" + e.getMessage() + ")";
        } else {
            t.status = "error";
            t.message = explain(Grader.unwrap(e));
        }
        return false;
    }

    /** Turns an exception from student code into a message a student can act on. */
    static String explain(Throwable e) {
        String name = e.getClass().getSimpleName();
        StringBuilder sb = new StringBuilder("Your code threw a " + name);
        if (e.getMessage() != null && !(e instanceof StackOverflowError)) {
            sb.append(": ").append(e.getMessage());
        }
        for (StackTraceElement el : e.getStackTrace()) {
            String file = el.getFileName();
            if (file != null && grader != null && grader.studentFiles.contains(file)) {
                sb.append("\n  at ").append(file).append(", line ").append(el.getLineNumber())
                        .append(" (in ").append(el.getMethodName()).append(")");
                break;
            }
        }
        String hint = hintFor(e);
        if (hint != null) sb.append("\n").append(hint);
        return sb.toString();
    }

    static String hintFor(Throwable e) {
        if (e instanceof NullPointerException)
            return "Something was null when your code used it. Check that every object is created with new.";
        if (e instanceof ArrayIndexOutOfBoundsException || e instanceof StringIndexOutOfBoundsException
                || e instanceof IndexOutOfBoundsException)
            return "An index went past the end (or before the start). Check your loop bounds: the last index is length - 1.";
        if (e instanceof ArithmeticException)
            return "This is often a division by zero.";
        if (e instanceof StackOverflowError)
            return "Your recursion never stopped. Check the base case.";
        if (e instanceof java.util.InputMismatchException)
            return "Your program read the wrong type of input (for example nextInt() on a word).";
        if (e instanceof java.util.NoSuchElementException)
            return "Your code tried to read past the end of its input.";
        if (e instanceof OutOfMemoryError)
            return "Your code used too much memory, often from a loop that keeps adding to a list.";
        return null;
    }

    static class Compiled {
        boolean ok;
        String output;
    }

    static Compiled compile(List<String> args) throws Exception {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        int rc;
        javax.tools.JavaCompiler jc = javax.tools.ToolProvider.getSystemJavaCompiler();
        if (jc != null) {
            java.io.ByteArrayOutputStream buf = new java.io.ByteArrayOutputStream();
            rc = jc.run(null, buf, buf, args.toArray(new String[0]));
            pw.print(buf.toString(StandardCharsets.UTF_8));
        } else {
            Class<?> main = Class.forName("com.sun.tools.javac.Main");
            Method m = main.getMethod("compile", String[].class, PrintWriter.class);
            rc = (Integer) m.invoke(null, args.toArray(new String[0]), pw);
        }
        pw.flush();
        Compiled c = new Compiled();
        c.ok = rc == 0;
        c.output = sw.toString();
        return c;
    }

    static void finish() throws Exception {
        finished = true;
        write();
    }

    static synchronized void write() throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"status\": ").append(q(status)).append(",\n");
        sb.append("  \"statusMessage\": ").append(q(statusMessage)).append(",\n");
        sb.append("  \"finished\": ").append(finished).append(",\n");
        sb.append("  \"compileOutput\": ").append(q(compileOutput)).append(",\n");
        double score = 0, max = 0;
        sb.append("  \"tests\": [");
        if (grader != null) {
            for (int i = 0; i < grader.tests.size(); i++) {
                Grader.TestCase t = grader.tests.get(i);
                score += t.earned;
                max += t.points;
                sb.append(i == 0 ? "\n" : ",\n");
                sb.append("    {\"name\": ").append(q(t.name))
                        .append(", \"points\": ").append(num(t.points))
                        .append(", \"earned\": ").append(num(t.earned))
                        .append(", \"status\": ").append(q(t.status))
                        .append(", \"hidden\": ").append(t.hidden)
                        .append(", \"message\": ").append(q(t.hidden ? "" : t.message))
                        .append(", \"output\": ").append(q(t.hidden ? "" : t.output))
                        .append("}");
            }
        }
        sb.append("\n  ],\n");
        sb.append("  \"score\": ").append(num(score)).append(",\n");
        sb.append("  \"maxScore\": ").append(num(max)).append("\n");
        sb.append("}\n");
        Files.write(resultsFile, sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    static String num(double d) {
        double r = Math.round(d * 100) / 100.0;
        return (r == Math.rint(r)) ? String.valueOf((long) r) : String.valueOf(r);
    }

    static String q(String s) {
        if (s == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.append('"').toString();
    }
}
