# AP Computer Science A Autograder

A Gradescope-style autograder that runs on GitHub Pages. Students pick an
assignment from their unit, upload their `.java` files, and get a score with
test-by-test feedback. Each score is sent to a Google Sheet for your gradebook.

Java runs inside the student's browser using [CheerpJ](https://cheerpj.com)
(real OpenJDK compiled to WebAssembly), so there is no server to run or pay for.

## What's here

27 assignments across 10 units, each with its own tests:

| Unit | Labs (5 points each) | Project (25 points) |
| --- | --- | --- |
| 1 Java Fundamentals | Lab 0, Lab 1, Lab 2 | |
| 2 Methods & Objects | Lab 3, Lab 4 | P2: Strange Formulas Methods |
| 3 Conditionals | Lab 5 | P3: Desktop Calculator |
| 4 Loops | Lab 7, Lab 7.5, Lab 8 | |
| 5 Object Oriented Basics | Lab 9, Lab 10 | P4: Maze Navigation |
| 6 Writing Classes | Lab 17/18 (Species) | |
| 7 Arrays & ArrayLists | Lab 11, Lab 17 (Animals), Lab 20 | P9: Point Cloud |
| 8 Inheritance | Candy, Employee | P11: Inheritance |
| 9 2D Arrays | Lab 15/16 (Image) | P8: Manipulating Images |
| 10 Recursion | Lab 21, Lab 22 | P12: Recursion |

| Path | What it is |
| --- | --- |
| `index.html`, `css/`, `js/` | The student page |
| `config.js` | **The file you edit**: course name, periods, points, units, assignments, score-sheet URL |
| `assignments/<id>/Tests.java` | The tests for one assignment |
| `assignments/<id>/*.java, *.txt` | Files you provide (interfaces, Maze.java, PictureLibrary.java, animalList.txt) |
| `grader/` | The grading engine (`Grader.java` is the toolkit tests use) |
| `apps-script/Code.gs` | Script for the Google Sheet that collects scores |

Answer keys are not in this repository, so students can't find them here.

## 1. Put it on GitHub Pages

1. Create a new public repository (for example `java-autograder`).
2. Upload everything in this folder, keeping the folders.
3. **Settings → Pages**: Source *Deploy from a branch*, branch `main`, folder `/ (root)`.
4. After a minute it's live at `https://<your-username>.github.io/java-autograder/`.

Share a direct link to one assignment in Google Classroom, like
`https://<you>.github.io/java-autograder/#u5-p4`. The ids are in `config.js`.

The first time Java loads on a computer it can take up to a minute; after that
it's cached.

## 2. Connect the score sheet

1. Create a new Google Sheet.
2. **Extensions → Apps Script**. Replace what's there with `apps-script/Code.gs` and save.
3. **Deploy → New deployment**, gear icon, **Web app**. Execute as **Me**, access **Anyone**.
4. Deploy, approve the permissions, and copy the **Web app URL**.
5. Paste it into `config.js` as `reportUrl` and commit.

The **Gradebook** tab has one row per student and one column per assignment
(project columns are shaded). It keeps each student's best score; set
`SCORE_POLICY = "latest"` in `Code.gs` to keep the most recent instead. The
**Submissions** tab logs every attempt with the student's code.

After editing `Code.gs`, use **Deploy → Manage deployments → Edit → New version**
so the URL stays the same.

## 3. Try it without recording a score

Add `?teacher` to the address: `https://…/java-autograder/?teacher#u5-p4`.

## Changing or adding assignments

- **Due dates:** add `due: "2026-12-18T23:59"` to an assignment in `config.js`.
- **Hide one:** add `open: false`.
- **Points:** `points: { lab: 5, project: 25 }` in `config.js`. If you change
  these, also change the points in that kind's `Tests.java` files so they add up.
- **New assignment:** make `assignments/<id>/Tests.java`, add an entry to its
  unit in `config.js`, and list any files you provide under `provided`.

## Writing tests

```java
public class Tests {
    public static void run(Grader g) {
        g.test("add(2, 3) returns 5", 2, () -> {
            g.assertEquals(5, g.callAny("Calculator", "add", 2, 3));
        });
    }
}
```

| Helper | Does |
| --- | --- |
| `g.test(name, points, () -> {…})` | A visible test |
| `g.newInstance("Dog", "Rex", 3)` | `new Dog("Rex", 3)` |
| `g.call(obj, "getName")` | `obj.getName()` |
| `g.callStatic("L3", "round", 2.5)` | `L3.round(2.5)` |
| `g.callAny("L9", "middleChar", "abc")` | Works whether the student made it static or not |
| `g.runMain("L5", "1\n2\nUtah\n")` | Runs `main` with that typed input; returns what it printed |
| `g.captureOutput(() -> …)` | What a void method printed |
| `g.assertEquals`, `assertClose`, `assertLine`, `assertOutputEquals`, `assertOutputContains` | Checks with clear messages |
| `g.requireImplements`, `requireExtends`, `requirePrivateFields`, `requireFinalField` | Structure checks |
| `g.usesLoop(g.source("P12.java"))` | Loop detection for recursion assignments |
| `g.partialCredit(0.5)` | Award part of a test's points |

To run tests on your own computer with a JDK:

```
javac -d /tmp/h grader/Grader.java grader/Harness.java
mkdir /tmp/s && cp YourSolution.java assignments/u4-lab8/* /tmp/s/
java -cp /tmp/h Harness /tmp/h /tmp/s /tmp/out 10000 Tests.java L8.java --provided
cat /tmp/out/results.json
```

## Notes on specific assignments

- **Lab 7.5** doesn't name its methods, so the tests use the names from your
  `SimpleLoops.java`: `printNumbers`, `sumOfNumbers`, `multTable`.
- **Lab 10** is answered in comments, so its tests only check that every
  question has an answer naming types. Read the answers before grading.
- **Lab 21 / Lab 22** accept the class name from the instructions
  (`Recursion`, `RecursionAgain`) or from the key (`Lab21`, `Lab22`).
- **Employee** accepts `recievePayRaise` (as in Manager.java) or `receivePayRaise`.
- **P4** uses a Maze.java with no window or delay that records every move. It
  checks the exact path on all six mazes and HardMaze.
- **P8 and Lab 15/16** use a PictureLibrary.java that can also hold images in
  memory, so tests don't need the large .pgm files. Real files still work.
- **P11** files may keep `package storeItems;`; the autograder removes it.
- **P12** `IP12.java` was missing `import java.util.ArrayList;`; the provided
  copy has it. Stripes may be `-` (instructions) or `_` (key).

## Things to know

- **Grading happens on the student's computer.** A student who knows browser
  developer tools could send a fake score, and `Tests.java` is readable in the
  public repository. The Submissions tab keeps each student's code, so you can
  re-grade anything with `?teacher`.
- **Network:** the page needs `cjrtnc.leaningtech.com` (Java) and
  `script.google.com` (scores).
- **Licensing:** CheerpJ is free for educational use. Keep "Built with CheerpJ"
  in the footer.
- **System.exit()** in student code ends grading early; the page explains this.
