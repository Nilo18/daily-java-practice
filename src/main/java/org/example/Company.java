package org.example;

public class Company extends A {
    private String name;

    static {
        System.out.println("Static block");
    }

    {
        System.out.println("super.value is: " + super.value);
    }

    public Company(String name) {
        this.name = name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
