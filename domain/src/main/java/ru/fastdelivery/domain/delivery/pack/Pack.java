package ru.fastdelivery.domain.delivery.pack;

import ru.fastdelivery.domain.common.dimensions.Length;
import ru.fastdelivery.domain.common.weight.Weight;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

/**
 * Упаковка груза
 *
 * @param weight вес товаров в упаковке
 */
public record Pack (Weight weight, Length length, Length width, Length height) {

    private static final Weight maxWeight = new Weight(BigInteger.valueOf(150_000));
    private static final Length maxLength = new Length(BigInteger.valueOf(1_500));

    public Pack {
        if (weight.greaterThan(maxWeight)) {
            throw new IllegalArgumentException("Package can't be more than " + maxWeight);
        }
        if(length.greaterThanLength(maxLength) || width.greaterThanLength(maxLength) || height.greaterThanLength(maxLength)) {
            throw new IllegalArgumentException("One of dimensions can't be more than " + maxLength);
        }
    }

    public BigDecimal getVolume() {
        BigInteger roundedLength = roundDimension(length.lengthMillimeters());
        BigInteger roundedWidth = roundDimension(width.lengthMillimeters());
        BigInteger roundedHeight = roundDimension(height.lengthMillimeters());

        BigInteger rowVolume = roundedLength.multiply(roundedWidth).multiply(roundedHeight);
        BigDecimal bdVolume = new BigDecimal(rowVolume);
        BigDecimal endedVolume = bdVolume.divide(BigDecimal.valueOf(1_000_000_000), 4, RoundingMode.HALF_UP);

        return endedVolume;
    }

    public BigInteger roundDimension(BigInteger dimension) {
        // Создаем BigDecimal для дальнейших операций
        BigDecimal bdNumber = new BigDecimal(dimension);
        BigDecimal divisor = new BigDecimal("50");
        // Делим на 50 и округляем
        BigDecimal divided = bdNumber.divide(divisor, 0, RoundingMode.HALF_UP); // Округляем до ближайшего целого
        // Умножаем обратно на 50
        BigInteger roundedDimension = divided.multiply(divisor).toBigInteger();

        return roundedDimension;
    }

}
