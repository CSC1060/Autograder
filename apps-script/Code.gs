/**
 * Autograder score sheet.
 *
 * Paste this into Extensions > Apps Script of a new Google Sheet, then
 * Deploy > New deployment > Web app (Execute as: Me, Who has access: Anyone).
 * Put the Web app URL in config.js as reportUrl. Full steps are in README.md.
 *
 * The sheet gets two tabs:
 *   Submissions  every attempt, newest at the bottom, with the student's code
 *   Gradebook    one row per student, one column per assignment, ready to copy
 */

// "best" keeps each student's highest score in the Gradebook tab.
// "latest" keeps their most recent score instead.
var SCORE_POLICY = "best";

// Google Sheets cells hold at most 50,000 characters.
var MAX_CODE_CHARS = 45000;

function doPost(e) {
  var lock = LockService.getScriptLock();
  try {
    lock.waitLock(20000);
    var d = JSON.parse(e.postData.contents);
    var problem = validate_(d);
    if (problem) return json_({ ok: false, error: problem });

    var ss = SpreadsheetApp.getActiveSpreadsheet();
    var now = new Date();
    var late = false;
    if (d.due) {
      var due = new Date(d.due);
      if (!isNaN(due.getTime()) && now > due) late = true;
    }

    var name = String(d.name).replace(/\s+/g, " ").trim().slice(0, 80);
    var period = String(d.period).trim().slice(0, 40);
    var score = Number(d.score) || 0;
    var max = Number(d.maxScore) || 0;

    appendSubmission_(ss, now, name, period, d, score, max, late);
    updateGradebook_(ss, name, period, d, score, max, late);

    return json_({ ok: true, late: late });
  } catch (err) {
    return json_({ ok: false, error: String(err) });
  } finally {
    lock.releaseLock();
  }
}

function doGet() {
  return ContentService.createTextOutput("The autograder score sheet is running.");
}

function validate_(d) {
  if (!d || typeof d !== "object") return "No data";
  if (!d.name || !String(d.name).trim()) return "Missing name";
  if (!d.period) return "Missing class period";
  if (!d.assignmentId) return "Missing assignment";
  if (!/^[A-Za-z0-9_-]{1,80}$/.test(d.assignmentId)) return "Bad assignment id";
  return null;
}

function appendSubmission_(ss, now, name, period, d, score, max, late) {
  var sh = ss.getSheetByName("Submissions") || ss.insertSheet("Submissions");
  if (sh.getLastRow() === 0) {
    sh.appendRow(["Submitted", "Name", "Period", "Unit", "Type", "Assignment", "Score", "Out of",
                  "Percent", "Late", "Result", "Tests", "Code"]);
    sh.setFrozenRows(1);
    sh.getRange("A1:M1").setFontWeight("bold");
  }

  var tests = (d.tests || []).map(function (t) {
    var mark = t.status === "passed" ? "✓" : (t.status === "not_run" ? "–" : "✗");
    return mark + " " + t.name + " (" + t.earned + "/" + t.points + ")";
  }).join("\n");

  var code = (d.files || []).map(function (f) {
    return "// ===== " + f.name + " =====\n" + f.text;
  }).join("\n\n");
  if (code.length > MAX_CODE_CHARS) code = code.slice(0, MAX_CODE_CHARS) + "\n…(cut off)";

  var resultWords = {
    ok: "Graded", compile_error: "Didn't compile", test_compile_error: "Names didn't match",
    timeout: "Timed out", stopped: "Stopped early"
  };

  sh.appendRow([
    now, name, period, d.unit || "", d.kind === "project" ? "Project" : "Lab",
    d.assignmentTitle || d.assignmentId, score, max,
    max ? score / max : "", late ? "Late" : "", resultWords[d.status] || d.status,
    tests, code
  ]);
  var row = sh.getLastRow();
  sh.getRange(row, 9).setNumberFormat("0%");
  sh.getRange(row, 1).setNumberFormat("m/d/yyyy h:mm am/pm");
}

function updateGradebook_(ss, name, period, d, score, max, late) {
  var sh = ss.getSheetByName("Gradebook") || ss.insertSheet("Gradebook");
  if (sh.getLastRow() === 0) {
    sh.getRange(1, 1, 1, 2).setValues([["Name", "Period"]]).setFontWeight("bold");
    sh.setFrozenRows(1);
    sh.setFrozenColumns(2);
  }

  // Find the assignment's column. Its id is stored in the header cell's note,
  // so you can rename the header text without breaking anything.
  var lastCol = Math.max(sh.getLastColumn(), 2);
  var notes = sh.getRange(1, 1, 1, lastCol).getNotes()[0];
  var col = -1;
  for (var c = 2; c < notes.length; c++) {
    if (notes[c] === d.assignmentId) { col = c + 1; break; }
  }
  if (col === -1) {
    col = lastCol + 1;
    sh.getRange(1, col)
      .setValue((d.assignmentTitle || d.assignmentId) + " (/" + max + ")")
      .setNote(d.assignmentId)
      .setFontWeight("bold")
      .setBackground(d.kind === "project" ? "#e8eaf2" : null);
  }

  // Find the student's row (same name and period, ignoring capitalization).
  var lastRow = sh.getLastRow();
  var row = -1;
  if (lastRow > 1) {
    var people = sh.getRange(2, 1, lastRow - 1, 2).getValues();
    for (var r = 0; r < people.length; r++) {
      if (String(people[r][0]).toLowerCase() === name.toLowerCase() &&
          String(people[r][1]) === period) { row = r + 2; break; }
    }
  }
  if (row === -1) {
    row = lastRow + 1;
    sh.getRange(row, 1, 1, 2).setValues([[name, period]]);
  }

  var cell = sh.getRange(row, col);
  var current = cell.getValue();
  var keep = SCORE_POLICY === "latest" || current === "" || Number(current) < score;
  if (keep) {
    cell.setValue(score);
    cell.setNote(late ? "Late submission" : "");
    cell.setBackground(late ? "#fde8e6" : null);
  }

  // Keep students sorted by period, then name.
  if (sh.getLastRow() > 2) {
    sh.getRange(2, 1, sh.getLastRow() - 1, sh.getLastColumn())
      .sort([{ column: 2, ascending: true }, { column: 1, ascending: true }]);
  }
}

function json_(obj) {
  return ContentService.createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}
