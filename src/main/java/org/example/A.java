package org.example;

public class A {
    int value;

    public A() {}

    public A(int a) {
        this.value = a;
    }

    @Override
    public String toString() {
        return "The value is: " + value;
    }
}

