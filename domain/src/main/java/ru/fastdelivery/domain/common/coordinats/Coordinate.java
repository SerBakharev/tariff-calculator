package ru.fastdelivery.domain.common.coordinats;

import ru.fastdelivery.domain.common.dimensions.Length;

import java.math.BigDecimal;
import java.math.BigInteger;

public record Coordinate(BigDecimal degreesCoordinate) implements Comparable<Coordinate> {

    public Coordinate {
        if (isLessThanZero(degreesCoordinate)) {
            throw new IllegalArgumentException("One or more of coordinate cannot be below Zero!");
        }
    }

    private static boolean isLessThanZero(BigDecimal coordinate) {
        return BigDecimal.ZERO.compareTo(coordinate) > 0;
    }

    public static Coordinate zero() {
        return new Coordinate(BigDecimal.ZERO);
    }


    @Override
    public int compareTo(Coordinate c) {
        return c.degreesCoordinate().compareTo(degreesCoordinate());
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Coordinate coordinate = (Coordinate) obj;
        return degreesCoordinate.compareTo(coordinate.degreesCoordinate) == 0;
    }

    public boolean greaterThanCoordinate(Coordinate c) {
        return degreesCoordinate().compareTo(c.degreesCoordinate()) > 0;
    }
}
