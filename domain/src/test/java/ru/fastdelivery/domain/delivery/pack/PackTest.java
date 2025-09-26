package ru.fastdelivery.domain.delivery.pack;

import org.junit.jupiter.api.Test;
import ru.fastdelivery.domain.common.dimensions.Length;
import ru.fastdelivery.domain.common.weight.Weight;

import java.math.BigInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PackTest {

    @Test
    void whenWeightMoreThanMaxWeight_thenThrowException() {
        var weight = new Weight(BigInteger.valueOf(150_001));
        assertThatThrownBy(() -> new Pack(weight, new Length(BigInteger.ONE), new Length(BigInteger.ONE), new Length(BigInteger.ONE)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void whenLengthMoreThanMaxLength_thenThrowException() {
        var length = new Length(BigInteger.valueOf(1501));
        assertThatThrownBy(() -> new Pack(new Weight(BigInteger.ONE), new Length(BigInteger.ONE), length, new Length(BigInteger.ONE)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void whenWeightAndDimensionsLessThanMax_thenObjectCreated() {
        var actual = new Pack(new Weight(BigInteger.valueOf(1_000)), new Length(BigInteger.valueOf(1499)),
                new Length(BigInteger.valueOf(1499)),new Length(BigInteger.valueOf(1499)));
        assertThat(actual.weight()).isEqualTo(new Weight(BigInteger.valueOf(1_000)));
        assertThat(actual.length()).isEqualTo(new Length(BigInteger.valueOf(1499)));
        assertThat(actual.width()).isEqualTo(new Length(BigInteger.valueOf(1499)));
        assertThat(actual.height()).isEqualTo(new Length(BigInteger.valueOf(1499)));
    }




}