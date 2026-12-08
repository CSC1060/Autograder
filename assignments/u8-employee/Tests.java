/**
 * Unit 8, Lab: Build me a Class, Employee (Employee.java)
 * Mirrors the provided Manager.java. The raise method is accepted as either
 * recievePayRaise (the spelling in Manager.java) or receivePayRaise. 5 points.
 */
public class Tests {

    static final String[] RAISE = {"recievePayRaise", "receivePayRaise"};

    static Object emp(Grader g, String first, String last, int age, int id, double hours) {
        return g.newInstance("Employee", first, last, age, 10.5, id, "01/04/2026", "Candy Store", hours);
    }

    static String expectedString(String first, String last, int age, int id, double rate, double paid, double hours) {
        return "\nMy name is: " + first + " " + last
                + "\nI am " + age + " years old"
                + "\nI work at: Candy Store"
                + "\nMy ID number is: " + id
                + "\nMy hourly pay rate is: $" + rate + " and I have been paid a total of: $" + paid
                + "\nI desire to work: " + hours + " Hours";
    }

    public static void run(Grader g) {

        g.test("Eleven private fields; ID and date joined are final", 0.75, () -> {
            g.requirePrivateFields("Employee");
            g.assertEquals(11, g.instanceFields("Employee").size(), "Employee should have 11 instance variables");
            g.requireFinalField("Employee", int.class, "the ID number");
            g.requireFinalField("Employee", String.class, "the date they joined the company");
            Object d = g.newInstance("Employee");
            g.assertEquals(-10, g.call(d, "getIdNumber"), "The default constructor sets the ID number to -10");
        });

        g.test("8-parameter constructor and getters", 1, () -> {
            Object e = emp(g, "Isaac", "Brock", 44, 2, 5);
            g.assertEquals("Isaac", g.call(e, "getFirstName"), "getFirstName()");
            g.assertEquals("Brock", g.call(e, "getLastName"), "getLastName()");
            g.assertEquals(44, g.call(e, "getAge"), "getAge()");
            g.assertEquals(10.5, g.call(e, "getPayRate"), "getPayRate()");
            g.assertEquals(2, g.call(e, "getIdNumber"), "getIdNumber()");
            g.assertEquals(0.0, g.call(e, "getHoursWorked"), "getHoursWorked() starts at 0");
            g.assertEquals(0.0, g.call(e, "getHoursPaid"), "getHoursPaid() starts at 0");
            g.assertEquals(0.0, g.call(e, "getTotalPay"), "getTotalPay() starts at 0");
            g.assertEquals(5.0, g.call(e, "getDesiredHours"), "getDesiredHours()");
        });

        g.test("Setters", 0.75, () -> {
            Object e = emp(g, "Doug", "Martsch", 50, 3, 7);
            g.call(e, "setFirstName", "Dug");
            g.assertEquals("Dug", g.call(e, "getFirstName"), "setFirstName(\"Dug\")");
            g.call(e, "setLastName", "Jazzmaster");
            g.assertEquals("Jazzmaster", g.call(e, "getLastName"), "setLastName(\"Jazzmaster\")");
            g.call(e, "setAge", 27);
            g.assertEquals(27, g.call(e, "getAge"), "setAge(27)");
            g.call(e, "setPayRate", 8.5);
            g.assertEquals(8.5, g.call(e, "getPayRate"), "setPayRate(8.5)");
            g.call(e, "setHoursWorked", 8.0);
            g.assertEquals(8.0, g.call(e, "getHoursWorked"), "setHoursWorked(8)");
            g.call(e, "setDesiredHours", 3.0);
            g.assertEquals(3.0, g.call(e, "getDesiredHours"), "setDesiredHours(3)");
        });

        g.test("work, getPaid, and the pay raise", 1, () -> {
            Object e = emp(g, "Jim", "Roth", 58, 5, 4);
            g.call(e, "work", 4.0);
            g.call(e, "work", 2.0);
            g.assertEquals(6.0, g.call(e, "getHoursWorked"), "work(4) then work(2)");
            g.call(e, "getPaid", 42.0);
            g.assertEquals(42.0, g.call(e, "getTotalPay"), "getTotalPay() after getPaid(42.0)");
            g.assertEquals(4.0, g.call(e, "getHoursPaid"), "getHoursPaid() after getPaid(42.0) at $10.50 an hour");
            g.callFirst(e, RAISE, 0.5);
            g.assertEquals(11.0, g.call(e, "getPayRate"), "Pay rate after a raise of 0.50");
        });

        g.test("compareName and equals", 0.75, () -> {
            Object tchad = emp(g, "Tchad", "Blake", 65, 1, 5);
            g.assertEquals(true, g.call(tchad, "compareName", "Tchad", "Blake"), "compareName(\"Tchad\", \"Blake\")");
            g.assertEquals(false, g.call(tchad, "compareName", "Tchad", "Brock"), "compareName(\"Tchad\", \"Brock\")");
            g.assertEquals(false, g.call(tchad, "compareName", "Isaac", "Blake"), "compareName(\"Isaac\", \"Blake\")");
            Object fake = emp(g, "Tchad", "Blake", 1, 1, 0);
            Object other = emp(g, "Tchad", "Blake", 65, 6, 5);
            g.assertEquals(true, g.call(tchad, "equals", fake), "Employees with the same ID are equal");
            g.assertEquals(false, g.call(tchad, "equals", other), "Employees with different IDs are not equal");
        });

        g.test("toString matches Manager.java", 0.75, () -> {
            Object e = emp(g, "Tchad", "Blake", 65, 1, 5);
            g.assertEquals(expectedString("Tchad", "Blake", 65, 1, 10.5, 0.0, 5.0), String.valueOf(e),
                    "toString() for a new employee (note the new line at the start)");
            g.call(e, "work", 5.0);
            g.call(e, "getPaid", 52.5);
            g.assertEquals(expectedString("Tchad", "Blake", 65, 1, 10.5, 52.5, 5.0), String.valueOf(e),
                    "toString() after working 5 hours and being paid $52.50");
        });
    }
}
