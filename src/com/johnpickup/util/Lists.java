package com.johnpickup.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Lists {
    public static <T> List<T> with(List<T> list, T item) {
        List<T> result = new ArrayList<>(list);
        result.add(item);
        return result;
    }

    public static <T> List<T> without(List<T> list, T item) {
        List<T> result = new ArrayList<>(list);
        result.remove(item);
        return result;
    }

    public static <T>  List<List<T>> subLists(List<T> list) {
        if (list.isEmpty()) return Collections.singletonList(Collections.emptyList());
        List<List<T>> result = new ArrayList<>();
        result.add(list);
        for (T element : list) {
            List<T> subList = new ArrayList<>(list);
            subList.remove(element);
            result.addAll(subLists(subList));
        }
        return result;
    }
}
