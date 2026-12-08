(() => {
  const CONFIG = window.AUTOGRADER_CONFIG || { units: [], periods: [] };
  const POINTS = Object.assign({ lab: 5, project: 25 }, CONFIG.points || {});
  const LIMITS = Object.assign({ lab: 10, project: 20 }, CONFIG.timeLimitSeconds || {});
  const TEACHER_MODE = new URLSearchParams(location.search).has("teacher");
  const $ = (id) => document.getElementById(id);

  // Flatten units into one list of open assignments, each knowing its unit.
  const units = (CONFIG.units || []).map((u) => {
    const unit = { ...u };
    unit.assignments = (u.assignments || []).filter((a) => a.open !== false).map((a) => ({ ...a, unit }));
    return unit;
  }).filter((u) => u.assignments.length);
  const assignments = units.flatMap((u) => u.assignments);

  const state = {
    assignment: null,
    files: new Map(), // name -> { name, text }
    busy: false,
    needsReload: false,
    lastReport: null,
  };

  // ---------------------------------------------------------------- helpers

  const kindWord = (a) => (a.kind === "project" ? "Project" : "Lab");
  const pointsFor = (a) => (a.points != null ? a.points : POINTS[a.kind] || 0);
  const limitFor = (a) => a.timeLimitSeconds || LIMITS[a.kind] || 10;
  /** "Lab 7.5: Simple Loop Practice" -> { code: "Lab 7.5", name: "Simple Loop Practice" } */
  function splitTitle(title) {
    const i = title.indexOf(":");
    return i < 0 ? { code: "", name: title } : { code: title.slice(0, i).trim(), name: title.slice(i + 1).trim() };
  }
  /** Each required file is a list of acceptable names. */
  const requiredSets = (a) => (a.files || []).map((f) => f.split("|").map((s) => s.trim()));
  const blockedNames = (a) => new Set([...(a.provided || []), ...(a.ignore || [])]);

  function el(tag, props, ...children) {
    const e = document.createElement(tag);
    if (props) for (const [k, v] of Object.entries(props)) {
      if (k === "class") e.className = v;
      else if (k === "text") e.textContent = v;
      else e.setAttribute(k, v);
    }
    for (const c of children) if (c != null) e.append(c);
    return e;
  }

  // ---------------------------------------------------------------- setup

  document.title = `${CONFIG.courseName || "Java"} autograder`;
  $("course-name").textContent = CONFIG.courseName || "Autograder";
  if (TEACHER_MODE) $("teacher-banner").hidden = false;
  $("lab-pts").textContent = `${POINTS.lab} points`;
  $("project-pts").textContent = `${POINTS.project} points`;

  const periodSelect = $("student-period");
  periodSelect.append(new Option("Choose…", ""));
  for (const p of CONFIG.periods || []) periodSelect.append(new Option(p, p));

  try {
    $("student-name").value = localStorage.getItem("ag-name") || "";
    periodSelect.value = localStorage.getItem("ag-period") || "";
  } catch (e) { /* storage blocked; that's fine */ }
  for (const field of [$("student-name"), periodSelect]) {
    field.addEventListener("change", () => {
      try {
        localStorage.setItem("ag-name", cleanName($("student-name").value));
        localStorage.setItem("ag-period", periodSelect.value);
      } catch (e) { /* ignore */ }
      field.classList.remove("missing");
      updateSubmitButton();
    });
    field.addEventListener("input", updateSubmitButton);
  }

  // ---------------------------------------------------------------- navigation

  function renderNav() {
    const nav = $("unit-nav");
    nav.innerHTML = "";
    for (const u of units) {
      const labs = u.assignments.filter((a) => a.kind !== "project");
      const projects = u.assignments.filter((a) => a.kind === "project");
      const isCurrent = state.assignment && state.assignment.unit === u;
      const details = el("details", { class: "unit" });
      if (isCurrent) details.open = true;
      details.append(el("summary", null,
        el("span", { class: "unit-num", "aria-hidden": "true", text: String(u.number) }),
        el("span", { class: "unit-name", text: `Unit ${u.number}: ${u.name}` })));
      const body = el("div", { class: "unit-body" });
      const group = (list, kind) => {
        if (!list.length) return;
        const label = kind === "project" ? (list.length > 1 ? "Projects" : "Project") : (list.length > 1 ? "Labs" : "Lab");
        const wrap = el("div", { class: kind === "project" ? "is-project" : "is-lab" },
          el("p", { class: "group-label" },
            el("span", { class: `chip chip-${kind}`, text: label }),
            `${POINTS[kind]} pts${list.length > 1 ? " each" : ""}`));
        const ul = el("ul");
        for (const a of list) {
          const link = el("a", { href: `#${a.id}`, text: a.title });
          if (state.assignment === a) link.setAttribute("aria-current", "page");
          ul.append(el("li", null, link));
        }
        wrap.append(ul);
        body.append(wrap);
      };
      group(labs, "lab");
      group(projects, "project");
      details.append(body);
      nav.append(details);
    }
    const mapLink = document.querySelector(".map-link");
    if (state.assignment) mapLink.removeAttribute("aria-current");
    else mapLink.setAttribute("aria-current", "page");
  }

  function renderMap() {
    const ol = $("unit-map");
    ol.innerHTML = "";
    for (const u of units) {
      const tiles = el("div", { class: "tiles" });
      for (const a of [...u.assignments].sort((x, y) => (x.kind === "project") - (y.kind === "project"))) {
        const { code, name } = splitTitle(a.title);
        const kind = a.kind === "project" ? "project" : "lab";
        tiles.append(el("a", {
          class: `tile tile-${kind}`, href: `#${a.id}`,
          "aria-label": `${a.title}, ${kindWord(a)}, ${pointsFor(a)} points`,
        }, el("span", { text: name }), el("small", { text: `${code || kindWord(a)}, ${pointsFor(a)} pts` })));
      }
      ol.append(el("li", { class: "unit-row" },
        el("span", { class: "big-num", "aria-hidden": "true", text: String(u.number) }),
        el("div", null, el("h3", { text: `Unit ${u.number}: ${u.name}` }), tiles)));
    }
    if (!units.length) ol.append(el("li", { text: "No assignments are open right now." }));
  }

  function route() {
    const id = decodeURIComponent(location.hash.slice(1));
    const a = assignments.find((x) => x.id === id) || null;
    if (a === state.assignment && (a || !$("overview").hidden)) return;
    state.assignment = a;
    state.files.clear();
    $("results").hidden = true;
    renderNav();
    if (!a) {
      $("assignment").hidden = true;
      $("overview").hidden = false;
      return;
    }
    $("overview").hidden = true;
    $("assignment").hidden = false;
    $("a-unit").textContent = `Unit ${a.unit.number}: ${a.unit.name}`;
    $("a-title").textContent = a.title;
    const kind = a.kind === "project" ? "project" : "lab";
    $("a-kind").className = `chip chip-${kind}`;
    $("a-kind").textContent = kindWord(a);
    $("a-points").textContent = `${pointsFor(a)} points`;
    $("a-description").textContent = a.description || "";
    const due = $("a-due");
    due.classList.remove("past");
    due.textContent = "";
    if (a.due) {
      const d = new Date(a.due);
      if (!isNaN(d)) {
        due.textContent = `Due ${longDate(d)}`;
        if (d < new Date()) {
          due.classList.add("past");
          due.textContent += " (past due: submissions are marked late)";
        }
      }
    }
    const provided = $("a-provided");
    provided.innerHTML = "";
    for (const n of a.provided || []) provided.append(el("li", { text: n }));
    $("provided-box").hidden = !(a.provided || []).length;
    renderFiles();
    $("work").focus({ preventScroll: true });
    window.scrollTo({ top: 0 });
  }

  // ---------------------------------------------------------------- files

  const drop = $("drop");
  const input = $("file-input");

  input.addEventListener("change", () => {
    addFiles(input.files);
    input.value = "";
  });
  drop.addEventListener("dragover", (e) => { e.preventDefault(); drop.classList.add("over"); });
  drop.addEventListener("dragleave", () => drop.classList.remove("over"));
  drop.addEventListener("drop", (e) => {
    e.preventDefault();
    drop.classList.remove("over");
    addFiles(e.dataTransfer.files);
  });

  async function addFiles(list) {
    const notes = [];
    const blocked = blockedNames(state.assignment);
    for (const file of list) {
      if (!file.name.endsWith(".java")) { notes.push(`${file.name} isn't a .java file`); continue; }
      if (blocked.has(file.name)) {
        notes.push((state.assignment.provided || []).includes(file.name)
          ? `${file.name} is already provided, so you don't need to turn it in`
          : `${file.name} isn't graded, so it was left out`);
        continue;
      }
      if (file.size > 300 * 1024) { notes.push(`${file.name} is too large`); continue; }
      const text = await file.text();
      state.files.set(file.name, { name: file.name, text: neutralizePackage(text) });
    }
    renderFiles();
    if (notes.length) setHint(`${notes.join(". ")}.`);
  }

  // Classes in a package would land in a subfolder and the tests couldn't find
  // them. Blank out the package line but keep line numbers the same.
  function neutralizePackage(text) {
    return text.replace(/^(\s*)package\s+[\w.]+\s*;/m, "$1// (package line removed by the autograder)");
  }

  function renderFiles() {
    const a = state.assignment;
    if (!a) return;
    const req = $("a-files");
    req.innerHTML = "";
    for (const names of requiredSets(a)) {
      const li = el("li");
      li.append(names[0]);
      if (names.length > 1) li.append(el("span", { class: "or", text: ` or ${names.slice(1).join(" or ")}` }));
      if (names.some((n) => state.files.has(n))) li.classList.add("have");
      req.append(li);
    }

    const ul = $("uploaded");
    ul.innerHTML = "";
    const allowed = requiredSets(a).flat();
    for (const f of state.files.values()) {
      const label = el("span", { text: f.name });
      if (!allowed.includes(f.name)) {
        const close = allowed.find((r) => r.toLowerCase() === f.name.toLowerCase());
        label.append(el("span", {
          class: "note",
          text: close ? `Rename this to ${close}: capitalization matters in Java.`
                      : "Extra file: it will be compiled with the others.",
        }));
      }
      const remove = el("button", { type: "button", "aria-label": `Remove ${f.name}`, text: "Remove" });
      remove.addEventListener("click", () => { state.files.delete(f.name); renderFiles(); });
      ul.append(el("li", null, label, remove));
    }
    updateSubmitButton();
  }

  function missingFiles() {
    if (!state.assignment) return [];
    return requiredSets(state.assignment)
      .filter((names) => !names.some((n) => state.files.has(n)))
      .map((names) => names.join(" or "));
  }

  function updateSubmitButton() {
    if (state.busy || !state.assignment) return;
    const btn = $("submit-btn");
    if (state.needsReload) {
      btn.disabled = true;
      setHint("Reload the page before you submit again.");
      return;
    }
    const missing = missingFiles();
    if (!state.files.size) {
      btn.disabled = true;
      setHint("Add your files to get started.");
    } else if (missing.length) {
      btn.disabled = true;
      setHint(`Still needed: ${missing.join(", ")}.`);
    } else {
      btn.disabled = false;
      setHint(TEACHER_MODE ? "Test mode: the score won't be recorded." : "Your score is sent to your teacher when grading finishes.");
    }
  }

  function setHint(text, working = false) {
    const h = $("submit-hint");
    h.textContent = text;
    h.classList.toggle("working", working);
  }

  // ---------------------------------------------------------------- Java status

  function setJavaStatus(text, kind) {
    const s = $("java-status");
    s.classList.toggle("ready", kind === "ready");
    s.classList.toggle("error", kind === "error");
    $("java-status-text").textContent = text;
  }

  function bootJava() {
    setJavaStatus("Loading Java (the first visit can take up to a minute)…");
    return JavaRunner.boot(CONFIG.javaVersion || 17, (s) => {
      if (s === "Ready") setJavaStatus("Java is ready", "ready");
      else setJavaStatus(`${s}…`);
    }).catch((err) => {
      setJavaStatus(err.message, "error");
      throw err;
    });
  }

  // ---------------------------------------------------------------- submit

  $("submit-btn").addEventListener("click", submit);

  async function submit() {
    const name = cleanName($("student-name").value);
    const period = periodSelect.value;
    if (!name || !period) {
      if (!name) $("student-name").classList.add("missing");
      if (!period) periodSelect.classList.add("missing");
      setHint("Enter your name and class first, so your teacher gets your score.");
      (!name ? $("student-name") : periodSelect).focus();
      return;
    }

    const a = state.assignment;
    const files = [...state.files.values()];
    state.busy = true;
    $("submit-btn").disabled = true;
    $("results").hidden = true;
    setHint("Getting Java ready", true);

    let results;
    try {
      results = await JavaRunner.grade({
        assignmentId: a.id,
        files,
        provided: a.provided || [],
        timeLimitSeconds: limitFor(a),
        javaVersion: CONFIG.javaVersion || 17,
        onStatus: (s) => {
          if (s === "Ready") setJavaStatus("Java is ready", "ready");
          else setHint(s, true);
        },
      });
    } catch (err) {
      state.busy = false;
      setHint(`Couldn't grade: ${err.message}`);
      $("submit-btn").disabled = false;
      return;
    }

    state.busy = false;
    // Scores are always out of the assignment's points, even if grading stopped early.
    results.maxScore = pointsFor(a);
    if (results.status === "timeout") state.needsReload = true;
    setHint("");
    renderResults(results);

    state.lastReport = { name, period, assignment: a, results, submittedAt: new Date() };
    if (results.status !== "internal_error") await report(state.lastReport, files);
    updateSubmitButton();
  }

  // ---------------------------------------------------------------- results

  function renderResults(r) {
    $("results").hidden = false;
    const score = num(r.score), max = num(r.maxScore);

    const scoreEl = $("score");
    const st = $("score-text");
    st.innerHTML = "";
    st.append(document.createTextNode(score), el("small", { text: ` / ${max}` }));
    scoreEl.setAttribute("aria-label", `Score: ${score} out of ${max}`);
    scoreEl.classList.remove("draw");
    void scoreEl.offsetWidth; // restart the pencil animation
    scoreEl.classList.add("draw");

    const passed = r.tests.filter((t) => t.status === "passed").length;
    const verdicts = {
      ok: r.score >= r.maxScore && r.maxScore > 0 ? "Every test passed." : `${passed} of ${r.tests.length} tests passed.`,
      compile_error: "Your code didn't compile.",
      test_compile_error: "The tests couldn't find what they needed.",
      timeout: "A test ran out of time.",
      stopped: "Grading stopped early.",
      internal_error: "The grader hit a problem.",
    };
    $("verdict").textContent = verdicts[r.status] || "Grading finished.";

    const problem = $("problem");
    problem.hidden = r.status === "ok";
    problem.classList.toggle("warn", r.status === "timeout" || r.status === "stopped");
    $("problem-text").textContent = r.statusMessage || "";
    $("compiler-output").textContent = cleanPaths(r.compileOutput || "", r.sourceDir);

    $("reload-btn").hidden = !state.needsReload;

    const ol = $("tests");
    ol.innerHTML = "";
    for (const t of r.tests) {
      const li = el("li", { class: t.status });
      const nm = el("span", { class: "t-name", text: t.name });
      if (t.hidden) nm.append(el("span", { class: "tag", text: "hidden test" }));
      const pts = el("span", {
        class: "t-points",
        text: `${num(t.earned)} / ${num(t.points)}`,
        "aria-label": `${num(t.earned)} out of ${num(t.points)} points, ${statusWord(t.status)}`,
      });
      li.append(el("div", { class: "t-head" }, nm, pts));

      const msg = t.hidden && t.status !== "not_run"
        ? (t.status === "passed" ? "" : "Details for hidden tests aren't shown. Re-read the assignment and test the edge cases yourself.")
        : t.message;
      if (msg) {
        li.append(el("pre", { class: t.hidden ? "t-message note" : "t-message", text: cleanPaths(msg, r.sourceDir) }));
      }
      if (t.output && t.output.trim()) {
        li.append(el("details", null, el("summary", { text: "What your code printed" }), el("pre", { text: t.output })));
      }
      ol.append(li);
    }
    $("results").scrollIntoView({ behavior: matchMedia("(prefers-reduced-motion: reduce)").matches ? "auto" : "smooth", block: "start" });
  }

  $("reload-btn").addEventListener("click", () => location.reload());
  $("copy-btn").addEventListener("click", async () => {
    if (!state.lastReport) return;
    const text = resultsText(state.lastReport);
    try {
      await navigator.clipboard.writeText(text);
      $("copy-btn").textContent = "Copied";
      setTimeout(() => ($("copy-btn").textContent = "Copy results"), 2000);
    } catch (e) {
      window.prompt("Copy your results:", text);
    }
  });

  function resultsText({ name, period, assignment, results, submittedAt }) {
    const lines = [
      `Unit ${assignment.unit.number} ${assignment.title}: ${num(results.score)} / ${num(results.maxScore)}`,
      `${name}, ${period}`,
      `Submitted ${submittedAt.toLocaleString()}`,
      "",
    ];
    if (results.status !== "ok") lines.push(results.statusMessage, "");
    for (const t of results.tests) {
      const mark = t.status === "passed" ? "✓" : t.status === "not_run" ? "–" : "✗";
      lines.push(`${mark} ${t.name}  (${num(t.earned)}/${num(t.points)})`);
    }
    return lines.join("\n");
  }

  // ---------------------------------------------------------------- report to teacher

  async function report({ name, period, assignment, results, submittedAt }, files) {
    const status = $("report-status");
    status.className = "report-status";

    if (TEACHER_MODE) {
      status.textContent = "Test mode: this score was not recorded.";
      return;
    }
    if (!CONFIG.reportUrl) {
      status.textContent = "Score reporting isn't set up yet. Use Copy results and paste them into Google Classroom.";
      return;
    }

    status.textContent = "Sending your score to your teacher…";
    const payload = {
      name,
      period,
      assignmentId: assignment.id,
      assignmentTitle: `U${assignment.unit.number} ${assignment.title}`,
      kind: assignment.kind,
      unit: assignment.unit.number,
      due: assignment.due || "",
      score: results.score,
      maxScore: results.maxScore,
      status: results.status,
      tests: results.tests.map((t) => ({ name: t.name, earned: t.earned, points: t.points, status: t.status })),
      files: files.map((f) => ({ name: f.name, text: f.text })),
      clientTime: submittedAt.toISOString(),
    };

    try {
      // A plain-text body keeps this a "simple" request, which Apps Script accepts
      // from another website without extra setup.
      const res = await fetch(CONFIG.reportUrl, { method: "POST", body: JSON.stringify(payload), redirect: "follow" });
      const data = await res.json();
      if (!data.ok) throw new Error(data.error || "the sheet refused it");
      status.classList.add("sent");
      status.textContent = data.late
        ? `Score sent to your teacher (marked late) at ${new Date().toLocaleTimeString()}.`
        : `Score sent to your teacher at ${new Date().toLocaleTimeString()}.`;
    } catch (err) {
      status.classList.add("failed");
      status.textContent = "Your score didn't reach your teacher. Use Copy results and paste them into Google Classroom.";
    }
  }

  // ---------------------------------------------------------------- small helpers

  function cleanName(s) { return s.replace(/\s+/g, " ").trim(); }
  function num(n) { return Number.isInteger(n) ? String(n) : String(Math.round(n * 100) / 100); }
  function statusWord(s) {
    return { passed: "passed", partial: "partial credit", failed: "failed", error: "error", timeout: "timed out", not_run: "not run" }[s] || s;
  }
  function cleanPaths(text, dir) {
    if (!dir) return text;
    return text.split(dir + "/").join("").replace(/\/str\/sub-[a-z0-9]+\//g, "");
  }
  function longDate(d) {
    return d.toLocaleString(undefined, { weekday: "short", month: "short", day: "numeric", hour: "numeric", minute: "2-digit" });
  }

  // ---------------------------------------------------------------- go

  window.addEventListener("hashchange", route);
  renderMap();
  renderNav();
  route();
  bootJava().catch(() => {});
})();
