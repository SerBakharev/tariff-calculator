package ru.fastdelivery.domain.common.dimensions;

import ru.fastdelivery.domain.common.weight.Weight;

import java.math.BigInteger;

public record Length(BigInteger lengthMillimeters) implements Comparable<Length>{

    public Length {
        if (isLessThanZero(lengthMillimeters)) {
            throw new IllegalArgumentException("One or more of dimensions cannot be below Zero!");
        }
        }

    private static boolean isLessThanZero(BigInteger length) {
        return BigInteger.ZERO.compareTo(length) > 0;
    }

    public static Length zero() {
        return new Length(BigInteger.ZERO);
    }

    @Override
    public int compareTo(Length l) {
        return l.lengthMillimeters().compareTo(lengthMillimeters());
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Length length = (Length) obj;
        return lengthMillimeters.compareTo(length.lengthMillimeters) == 0;
    }

    public boolean greaterThanLength(Length l) {
        return lengthMillimeters().compareTo(l.lengthMillimeters()) > 0;
    }


}
