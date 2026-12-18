public <T> void append(T element, List<T> list) {
    list.add(element);
}

void main() {
    List<Number> numberList = new ArrayList<>();
    List<Object> objectList = new ArrayList<>();
//    List<Integer> integerList = new ArrayList<>();
    append(10, numberList);
    append(30.5, objectList);
    IO.println(numberList);
    IO.println(objectList);
//    append(25.5, integerList);
}

