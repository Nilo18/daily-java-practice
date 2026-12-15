package org.example;

import java.io.BufferedReader;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

enum Operation {
    ADD {
        @Override
        public int apply(int a, int b) {
            return a + b;
        }
    },

    MULTIPLY {
        @Override
        public int apply(int a, int b) {
            return a * b;
        }
    };

    public abstract int apply(int a, int b);
}

interface Animal {
    int VALUE = initialize();

    static int initialize() {
        System.out.println("Animal initialized");
        return 10;
    }

    default void speak() {
        System.out.println("Hello");
    }
}

class Dog implements Animal {
    public Dog() {
        System.out.println("Dog initialized");
    }
}

sealed class Payment
        permits CreditCardPayment, BankTransferPayment {
}

final class CreditCardPayment extends Payment {
}

final class BankTransferPayment extends Payment {
}

public class Main {
    public static int finallyReturn() {
        int x = 1;

        try {
            return x;
        } finally {
            x = 2;
            System.out.println("Finally block is running and it changed x: " + x);
        }
    }

    public static void changePrimitive(double value) {
        value = Math.random();
    }

    public static void test() {
        try {
            throw new IllegalStateException("Original");
        } finally {
            throw new RuntimeException("Cleanup failed");
        }
    }

    public static void changeObject(A a) {
        a.value = 3;
    }

    public static Runnable task() {
        return () -> System.out.println("Hello");
    }

    public static void varargsMethod(int... args) {
        System.out.println(Arrays.toString(args));
    }

    public static final ClassValue<String> classDescriptions = new ClassValue<>() {
        @Override
        protected String computeValue(Class<?> type) {
            System.out.println("Computing metadata for: " + type.getName() + " " +  type.getDeclaredMethods().length);
            return type.getName();
        }
    };

    static void print(Object value) {}
    static void print(String value) {}

    public static Optional<String> method() {
        return Optional.empty();
    }

    public static void main(String[] args) throws InterruptedException {
        Runnable a = task();
        Runnable b = task();

        Class<?> clazz = b.getClass();

        Company company = new Company("EPAM");
        Person person = new Person("Joni", 5);
//        person.method();
        Person.LocalClassChild classChild = person.new LocalClassChild(10);
        classChild.test();
//        Person.StaticNestedClass staticNestedClass = new Person.StaticNestedClass(2);
//        System.out.println("Field value of the static nested class: " + staticNestedClass.getField());
        IO.println(a == b);
        int[] arr = {1, 2, 3};
        varargsMethod(arr);
        varargsMethod(1, 2, 3);
        System.out.println(classDescriptions.get(String.class));
        System.out.println(classDescriptions.get(Integer.class));
        System.out.println(classDescriptions.get(String.class));
        classDescriptions.remove(String.class);
        System.out.println(classDescriptions.get(String.class));
        List<String> original = new ArrayList<>();
        original.add("Java");

        ImmutableClass immutableClass = new ImmutableClass(original);
        System.out.println(immutableClass.getList());

        original.add("Python");
        System.out.println(immutableClass.getList());
        immutableClass.getList().add("C++");
        System.out.println(immutableClass.getList());
        print(null);

    }
}