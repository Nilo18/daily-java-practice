package org.example;

import java.util.Objects;

public class Person {
    private String name;
    private static String staticField;

    {
        class LocalClass {
           public LocalClass() {
                Person.this.name = "ww";
            }
        }
    }

    static class StaticNestedClass {
        private int field;

        public StaticNestedClass(int field) {
            System.out.println("Static field of Person is: " + staticField);
            this.field = field;
        }

        public int getField() {
            return field;
        }

        public void setField(int field) {
            this.field = field;
        }

        public static void staticMethod() {
            System.out.println("Hello from static method");
        }
    }

    class LocalClass {
        private int field;

        public LocalClass(int field) {
            this.field = field;
        }

        public int getField() {
            return field;
        }

        public void setField(int field) {
            this.field = field;
        }
    }

    class LocalClassChild extends LocalClass {
        public LocalClassChild(int field) {
            super(field);
        }

        public void test() {
            System.out.println(name);
        }
    }

    public Person() {
        this("John", 12);
    }

    public Person(String name, int i) {
        this.name = name;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Person p
                && Objects.equals(name, p.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}