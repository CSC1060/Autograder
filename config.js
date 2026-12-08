// ---------------------------------------------------------------------------
// Autograder settings. Edit this file to change the course, periods, points,
// or assignments. Each assignment has a folder in /assignments with the same
// id, holding Tests.java and any files you provide to students.
// ---------------------------------------------------------------------------
window.AUTOGRADER_CONFIG = {
  courseName: "AP Computer Science A",

  // Paste the Web App URL from your Google Apps Script deployment here
  // (see README.md, "Connect the score sheet"). Leave "" to grade without
  // reporting scores.
  reportUrl: "",

  // Class periods students pick from.
  periods: ["Period 1", "Period 2", "Period 3", "Period 4", "Period 5", "Period 6"],

  // Java version used to compile and run student code: 17 or 21.
  javaVersion: 17,

  // Points for each kind of assignment. Every Tests.java adds up to these.
  points: { lab: 5, project: 25 },

  // Seconds each test may run before it counts as an infinite loop.
  // Java in the browser is slower than in Eclipse, so these are generous.
  timeLimitSeconds: { lab: 10, project: 20 },

  // How each assignment entry works:
  //   id          folder name in /assignments, and the link: .../#u4-lab8
  //   kind        "lab" or "project"
  //   title       shown to students and used as the gradebook column
  //   files       files students turn in. "A.java|B.java" means either name works.
  //   provided    files you supply (interfaces, Maze.java...). Students don't upload
  //               these; if they do, your copy is used instead.
  //   ignore      files students might upload that aren't graded (GUI windows,
  //               old testers). They're skipped.
  //   due         optional, like "2026-12-18T23:59". Late submissions are marked.
  //   open        false hides the assignment without deleting it.
  units: [
    {
      number: 1,
      name: "Java Fundamentals, Variables, Data Types",
      assignments: [
        {
          id: "u1-lab0", kind: "lab", title: "Lab 0: Your First Java Program",
          files: ["P0.java"], ignore: ["Tester.java"],
          description: "Print the seven lines from the instructions: the greeting, your name as Last, First, your favorite thing, 1234 times 2 (computed by Java), 01/23/1996, AP Computer Science A, and a 60 to 80 character sentence about why you're taking this class."
        },
        {
          id: "u1-lab1", kind: "lab", title: "Lab 1: Primitive Data Types",
          files: ["L1.java"],
          description: "Declare the 14 variables, print the 12 expressions in order, then the 5 print experiments. Add comments explaining each result."
        },
        {
          id: "u1-lab2", kind: "lab", title: "Lab 2: Scanners and Expressions",
          files: ["L2.java"],
          description: "Read coefficients A, B, and C with a Scanner, print the formula, and print the positive and negative roots with one digit after the decimal point."
        }
      ]
    },
    {
      number: 2,
      name: "Understanding Methods & Objects",
      assignments: [
        {
          id: "u2-lab3", kind: "lab", title: "Lab 3: Method Basics",
          files: ["L3.java"],
          description: "Write the static methods circleArea, sphereVolume, round, and pluralize."
        },
        {
          id: "u2-lab4", kind: "lab", title: "Lab 4: Interfaces",
          files: ["Convert.java", "Test.java"], provided: ["L4IF.java"],
          description: "Make Convert implement L4IF (toPounds, toFahrenheit, toASCII, webify, isEven), and finish the print statements in Test.java so its output matches the comment."
        },
        {
          id: "u2-p2", kind: "project", title: "P2: Strange Formulas Methods",
          files: ["P2.java"], provided: ["P2IF.java"], ignore: ["Tester_P2.java"],
          description: "Make P2 implement P2IF by moving the HBU and SRM calculations into the hbu and srm methods, then call them from main. The program's output stays the same as P1."
        }
      ]
    },
    {
      number: 3,
      name: "Conditional Statements",
      assignments: [
        {
          id: "u3-lab5", kind: "lab", title: "Lab 5: Booleans, Comparisons, Conditionals",
          files: ["L5.java"], ignore: ["booleanOperators.java", "parsingStrings.java"],
          description: "Print the boolean variables and comparisons, compare two integers with if / else if / else, and use a switch to name the region of a state."
        },
        {
          id: "u3-p3", kind: "project", title: "P3: Desktop Calculator",
          files: ["P3.java"], ignore: ["Calculator.java"],
          description: "Write evaluate(String expression): read the first operand, operator, and second operand with a Scanner, compute the result with a switch (+ - * / % ^), and return it as a String, or return the right \"Invalid ...!\" message."
        }
      ]
    },
    {
      number: 4,
      name: "Loops",
      assignments: [
        {
          id: "u4-lab7", kind: "lab", title: "Lab 7: Scanners, Strings, Characters",
          files: ["L7.java"],
          description: "Steps A through P: string concatenation, length, charAt, indexOf, toUpperCase, substring, == versus equals, and printing characters and their ASCII values. Ten lines of output."
        },
        {
          id: "u4-lab7-5", kind: "lab", title: "Lab 7.5: Simple Loop Practice",
          files: ["SimpleLoops.java"],
          description: "Write three static methods: printNumbers() prints 1 to 10, sumOfNumbers() returns the sum of 1 to 10, and multTable(int n) prints n times 1 through 10 on one line, like 5, 10, 15, ..., 50,"
        },
        {
          id: "u4-lab8", kind: "lab", title: "Lab 8: Loops",
          files: ["L8.java"],
          description: "Complete reverseString, printAscii, and raiseToPower with loops. Don't use Math.pow()."
        }
      ]
    },
    {
      number: 5,
      name: "Object Oriented Basics",
      assignments: [
        {
          id: "u5-lab9", kind: "lab", title: "Lab 9: Methods and Parameters",
          files: ["L9.java"],
          description: "Write smallestNumber, middleChar, countVowels, and reverseCase. reverseCase must use a loop."
        },
        {
          id: "u5-lab10", kind: "lab", title: "Lab 10: Interpreting Java",
          files: ["Interpret.java"],
          description: "In comments in Interpret.java, list the return type and parameter types for each Java method and each mystery method call in the instructions."
        },
        {
          id: "u5-p4", kind: "project", title: "P4: Maze Navigation",
          files: ["MazeNavigator.java"], provided: ["Maze.java"],
          description: "Move the Falcon through the maze using the exact algorithm: left to right on even rows, right to left on odd rows, down at the ends, and a Solo Special around any Tie-Fighter. Tested on all six mazes and HardMaze."
        }
      ]
    },
    {
      number: 6,
      name: "Writing Classes",
      assignments: [
        {
          id: "u6-lab17-18", kind: "lab", title: "Lab 17/18: Object Oriented Programming",
          files: ["Species.java"], ignore: ["MimicOct.java", "UnderTheSea.java"],
          description: "Finish Species: a constructor that keeps population between 1 and 1500 and growth rate between 1 and 20, toString, mergeSpecies, grow, and populationInXYears."
        }
      ]
    },
    {
      number: 7,
      name: "Arrays & ArrayLists",
      assignments: [
        {
          id: "u7-lab11", kind: "lab", title: "Lab 11: Array Practice",
          files: ["L11.java"],
          description: "Steps 1 through 21: create, print, and change the grades, numbers, and arguments arrays, then write arrayAverage and print the average with 3 decimals."
        },
        {
          id: "u7-lab17", kind: "lab", title: "Lab 17: ArrayLists",
          files: ["Animal.java", "GuinnessBook.java"], provided: ["animalList.txt"],
          description: "Finish Animal (getters, setters that reject speeds over 70 or below 0, a constructor, toString, and equals within 2 mph), then the GuinnessBook constructor and toString."
        },
        {
          id: "u7-lab20", kind: "lab", title: "Lab 20: More ArrayLists",
          files: ["ArrayListPractice.java"],
          description: "Follow steps 1 through 17 with the solarSystem ArrayList. Comment out the line that fails in step 7 so the program runs to the end."
        },
        {
          id: "u7-p9", kind: "project", title: "P9: Point Cloud",
          files: ["Point.java", "Cloud.java"],
          description: "Implement Point (constructors, getX, getY, equals with EPSILON, euclidDist), then Cloud (isEmpty, size, hasPoint, addPoint, extremes, centerP, minDist, crop)."
        }
      ]
    },
    {
      number: 8,
      name: "Inheritance",
      assignments: [
        {
          id: "u8-candy", kind: "lab", title: "Lab: Build me a Class, Candy",
          files: ["Candy.java"], ignore: ["CandyTester.java"],
          description: "Write Candy with 4 private fields (type is final), three constructors, the getters, sell, setPrice, and the toString that CandyTester checks."
        },
        {
          id: "u8-employee", kind: "lab", title: "Lab: Build me a Class, Employee",
          files: ["Employee.java"], ignore: ["Manager.java"],
          description: "Write Employee with 11 private fields, both constructors, the getters and setters, work, getPaid, recievePayRaise, compareName, equals, and the toString that Manager.java checks."
        },
        {
          id: "u8-p11", kind: "project", title: "P11: Inheritance",
          files: ["StoreItem.java", "Candy.java", "Meat.java", "Steak.java", "Chicken.java"],
          ignore: ["StoreItemTester.java"],
          description: "Build the StoreItem superclass and its subclasses Candy and Meat, then Steak and Chicken, which extend Meat. Each toString builds on super.toString()."
        }
      ]
    },
    {
      number: 9,
      name: "2D Arrays",
      assignments: [
        {
          id: "u9-lab15-16", kind: "lab", title: "Lab 15/16: Image Processing",
          files: ["Image.java"], provided: ["RecitationInterface.java", "PictureLibrary.java"],
          ignore: ["RecitationProgram.java"],
          description: "Write Image implementing RecitationInterface: readImage, writeImage, imageData, negateImage, increaseContrast (clamped), and decreaseContrast."
        },
        {
          id: "u9-p8", kind: "project", title: "P8: Manipulating Images",
          files: ["Transforms.java"], provided: ["ImageInterface.java", "PictureLibrary.java"],
          ignore: ["ImageProgram.java"],
          description: "Write Transforms implementing ImageInterface: readImage, writeImage, imageData (a copy), decode, swap, mirror, and exchange. Each one must restore the scrambled image exactly."
        }
      ]
    },
    {
      number: 10,
      name: "Recursion & Algorithms",
      assignments: [
        {
          id: "u10-lab21", kind: "lab", title: "Lab 21: Recursion",
          files: ["Recursion.java|Lab21.java"], provided: ["IR21.java"],
          description: "Implement IR21 with recursion only: pracSeq1, sequence2, and sequence3. No loops."
        },
        {
          id: "u10-lab22", kind: "lab", title: "Lab 22: Recursion Again",
          files: ["RecursionAgain.java|Lab22.java"], provided: ["IR22.java"],
          description: "Implement IR22 with recursion only: starString, starPattern (using starString), and palindrome. No loops."
        },
        {
          id: "u10-p12", kind: "project", title: "P12: Recursion",
          files: ["P12.java"], provided: ["IP12.java"],
          description: "Implement IP12 with recursion only: printPattern, convertNum, and intersection. Use helper methods. A loop anywhere in P12.java is a zero."
        }
      ]
    }
  ]
};
