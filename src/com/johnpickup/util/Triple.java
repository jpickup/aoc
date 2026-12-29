package com.johnpickup.util;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class Triple<S, T, U> {
    final S value1;
    final T value2;
    final U value3;
    public static <S, T, U> Triple<S, T, U> of(S s, T t, U u) {
        return new Triple<>(s, t, u);
    }

    @Override
    public String toString() {
        return String.format("(%s + %s + %s)", value1, value2, value3);
    }
}
