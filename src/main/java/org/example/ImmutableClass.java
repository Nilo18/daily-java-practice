package org.example;

import java.util.List;

public final class ImmutableClass {
    private List<String> list;

    public ImmutableClass(List<String> list) {
        this.list = list;
    }

    public List<String> getList() {
        return list;
    }

    @Override
    public String toString() {
        return "ImmutableClass{" +
                "list=" + list +
                '}';
    }
}
