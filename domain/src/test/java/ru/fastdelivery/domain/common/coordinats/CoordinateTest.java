package ru.fastdelivery.domain.common.coordinats;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.fastdelivery.domain.common.dimensions.Length;

import java.math.BigDecimal;
import java.math.BigInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CoordinateTest {

    @Test
    @DisplayName("Попытка создать отрицательную координату -> исключение")
    void whenMillimetersBelowZero_thenException() {
        var degreesCoordinate = new BigDecimal("-100");
        assertThatThrownBy(() -> new Coordinate(degreesCoordinate))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void equalsTypeCoordinate_same() {
        var coordinate = new Coordinate(new BigDecimal("50"));
        var coordinateSame = new Coordinate(new BigDecimal("50"));

        assertThat(coordinate)
                .isEqualTo(coordinateSame)
                .hasSameHashCodeAs(coordinateSame);
    }

    @Test
    void equalsNull_false() {
        var coordinate = new Coordinate(new BigDecimal("50"));

        assertThat(coordinate).isNotEqualTo(null);
    }

    @ParameterizedTest
    @CsvSource({ "50, 49, -1",
            "55, 55, 0",
            "55, 56, 1" })
    void compareToTest(BigDecimal low, BigDecimal high, int expected) {
        var coordinateLow = new Coordinate(low);
        var coordinateHigh = new Coordinate(high);

        assertThat(coordinateLow.compareTo(coordinateHigh))
                .isEqualTo(expected);
    }

    @Test
    @DisplayName("Первый координата больше второй -> true")
    void whenFirstCoordinateGreaterThanSecond_thenTrue() {
        var coordinateBig = new Coordinate(new BigDecimal("59"));
        var coordinateSmall = new Coordinate(new BigDecimal("49"));

        assertThat(coordinateBig.greaterThanCoordinate(coordinateSmall)).isTrue();
    }
}
