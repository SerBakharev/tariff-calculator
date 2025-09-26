package ru.fastdelivery.domain.common.dimensions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.fastdelivery.domain.common.weight.Weight;

import java.math.BigInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LengthTest {

    @Test
    @DisplayName("Попытка создать отрицательный габарит -> исключение")
    void whenMillimetersBelowZero_thenException() {
        var lengthMillimeters = new BigInteger("-100");
        assertThatThrownBy(() -> new Length(lengthMillimeters))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void equalsTypeLength_same() {
        var length = new Length(new BigInteger("1000"));
        var lengthSame = new Length(new BigInteger("1000"));

        assertThat(length)
                .isEqualTo(lengthSame)
                .hasSameHashCodeAs(lengthSame);
    }

    @Test
    void equalsNull_false() {
        var length = new Length(new BigInteger("4"));

        assertThat(length).isNotEqualTo(null);
    }

    @ParameterizedTest
    @CsvSource({ "1000, 1, -1",
            "199, 199, 0",
            "50, 999, 1" })
    void compareToTest(BigInteger low, BigInteger high, int expected) {
        var lengthLow = new Length(low);
        var lengthHigh = new Length(high);

        assertThat(lengthLow.compareTo(lengthHigh))
                .isEqualTo(expected);
    }

    @Test
    @DisplayName("Первый габарит больше второго -> true")
    void whenFirstLengthGreaterThanSecond_thenTrue() {
        var lengthBig = new Length(new BigInteger("1499"));
        var lengthSmall = new Length(new BigInteger("1498"));

        assertThat(lengthBig.greaterThanLength(lengthSmall)).isTrue();
    }
}
