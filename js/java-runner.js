// Runs Java in the browser with CheerpJ (https://cheerpj.com), a full OpenJDK
// compiled to WebAssembly. Nothing is sent to a server to compile or run:
// javac and the student's program both run inside the student's own tab.
//
// Flow for each submission:
//   1. Student files, the teacher's provided files, and the assignment's
//      Tests.java are placed in /str/<id>/ (CheerpJ's in-memory folder).
//   2. grader/Harness.java (compiled once, kept in /files/) compiles them,
//      runs the tests, and writes /files/runs/<id>/results.json.
//   3. This file reads that JSON back and hands it to the page.

const JavaRunner = (() => {
  let bootPromise = null;
  let harnessDir = null;
  const textCache = new Map();

  async function fetchText(path) {
    if (textCache.has(path)) return textCache.get(path);
    const res = await fetch(path, { cache: "no-cache" });
    if (!res.ok) throw new Error(`Couldn't load ${path} (HTTP ${res.status})`);
    const text = await res.text();
    textCache.set(path, text);
    return text;
  }

  // Short, stable fingerprint of the harness source, so a changed harness gets
  // recompiled but an unchanged one is reused from the browser's storage.
  function fingerprint(text) {
    let h = 2166136261;
    for (let i = 0; i < text.length; i++) {
      h ^= text.charCodeAt(i);
      h = Math.imul(h, 16777619);
    }
    return (h >>> 0).toString(36);
  }

  async function fileExists(path) {
    try {
      const blob = await cjFileBlob(path);
      return !!blob && blob.size > 0;
    } catch (e) {
      return false;
    }
  }

  async function readJson(path) {
    const blob = await cjFileBlob(path);
    return JSON.parse(await blob.text());
  }

  /** Starts Java and compiles the grader. Safe to call many times. */
  function boot(javaVersion, onStatus) {
    if (bootPromise) return bootPromise;
    bootPromise = (async () => {
      if (typeof cheerpjInit !== "function") {
        throw new Error(
          "The Java runtime didn't load. Your network may be blocking cjrtnc.leaningtech.com."
        );
      }
      onStatus && onStatus("Starting Java");
      await cheerpjInit({ version: javaVersion });

      const [graderSrc, harnessSrc] = await Promise.all([
        fetchText("grader/Grader.java"),
        fetchText("grader/Harness.java"),
      ]);
      harnessDir = `/files/harness-${fingerprint(graderSrc + harnessSrc)}-j${javaVersion}`;

      if (!(await fileExists(`${harnessDir}/Harness.class`))) {
        onStatus && onStatus("Preparing the grader (first visit only)");
        cheerpOSAddStringFile("/str/harness/Grader.java", graderSrc);
        cheerpOSAddStringFile("/str/harness/Harness.java", harnessSrc);
        const rc = await cheerpjRunMain(
          "com.sun.tools.javac.Main",
          "",
          "-d", harnessDir,
          "-nowarn",
          "/str/harness/Grader.java",
          "/str/harness/Harness.java"
        );
        if (rc !== 0) throw new Error("The grader didn't compile (javac exit code " + rc + ").");
      }
      onStatus && onStatus("Ready");
    })();
    bootPromise.catch(() => { bootPromise = null; });
    return bootPromise;
  }

  /**
   * Grades one submission.
   * files:    [{ name: "BankAccount.java", text: "..." }]   (the student's)
   * provided: ["L4IF.java", "animalList.txt"]                (the teacher's)
   * Returns the parsed results.json, plus `sourceDir` for cleaning paths.
   */
  async function grade({ assignmentId, files, provided, timeLimitSeconds, javaVersion, onStatus }) {
    await boot(javaVersion, onStatus);

    const base = `assignments/${assignmentId}/`;
    const providedNames = provided || [];
    const [testsSrc, ...providedTexts] = await Promise.all([
      fetchText(base + "Tests.java"),
      ...providedNames.map((n) => fetchText(base + n)),
    ]);

    const id = Date.now().toString(36) + Math.random().toString(36).slice(2, 7);
    const sourceDir = `/str/sub-${id}`;
    const outDir = `/files/runs/${id}`;

    for (const f of files) cheerpOSAddStringFile(`${sourceDir}/${f.name}`, f.text);
    providedNames.forEach((n, i) => cheerpOSAddStringFile(`${sourceDir}/${n}`, providedTexts[i]));
    cheerpOSAddStringFile(`${sourceDir}/Tests.java`, testsSrc);

    onStatus && onStatus("Compiling and testing your code");
    const timeoutMs = Math.round((timeLimitSeconds || 10) * 1000);
    const providedJava = providedNames.filter((n) => n.endsWith(".java"));
    const run = cheerpjRunMain(
      "Harness",
      harnessDir,
      harnessDir,
      sourceDir,
      outDir,
      String(timeoutMs),
      "Tests.java",
      ...files.map((f) => f.name),
      ...(providedJava.length ? ["--provided", ...providedJava] : [])
    );

    // Backstop in case something hangs outside the per-test time limit.
    const WATCHDOG_MS = 300000;
    const finishedInTime = await Promise.race([
      run.then(() => true),
      new Promise((resolve) => setTimeout(() => resolve(false), WATCHDOG_MS)),
    ]);

    let results;
    try {
      results = await readJson(`${outDir}/results.json`);
    } catch (e) {
      results = {
        status: "internal_error",
        statusMessage: finishedInTime
          ? "The grader stopped before it could save any results. If your code calls System.exit(), remove that and submit again."
          : "Grading took too long and was stopped. Reload the page and try again.",
        compileOutput: "",
        tests: [],
        score: 0,
        maxScore: 0,
      };
    }

    if (!results.finished && results.status !== "internal_error") {
      // The run ended early: student code called System.exit(), or the watchdog fired.
      for (const t of results.tests) {
        if (t.status === "not_run" && !t.message) {
          t.message = "Not run because grading stopped early.";
        }
      }
      results.status = finishedInTime ? "stopped" : "timeout";
      results.statusMessage = finishedInTime
        ? "Grading stopped early. This usually means your code called System.exit(). Remove it and submit again."
        : "Grading took too long and was stopped. Reload the page before you submit again.";
    }

    results.sourceDir = sourceDir;
    return results;
  }

  return { boot, grade };
})();
