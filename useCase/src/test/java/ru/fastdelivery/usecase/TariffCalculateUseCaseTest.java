package ru.fastdelivery.usecase;

import org.assertj.core.util.BigDecimalComparator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.fastdelivery.domain.common.coordinats.Coordinate;
import ru.fastdelivery.domain.common.coordinats.Station;
import ru.fastdelivery.domain.common.currency.Currency;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.dimensions.Length;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Pack;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TariffCalculateUseCaseTest {

    final WeightPriceProvider weightPriceProvider = mock(WeightPriceProvider.class);
    final Currency currency = new CurrencyFactory(code -> true).create("RUB");

    final TariffCalculateUseCase tariffCalculateUseCase = new TariffCalculateUseCase(weightPriceProvider);

    @Test
    @DisplayName("Расчет стоимости доставки -> успешно")
    void whenCalculatePrice_thenSuccess() {
        var minimalPrice = new Price(BigDecimal.TEN, currency);
        var pricePerKg = new Price(BigDecimal.valueOf(100), currency);
        var pricePerCbm = new Price(BigDecimal.valueOf(10_000), currency);

        var minLatitude = new Coordinate(BigDecimal.valueOf(45));
        var maxLatitude = new Coordinate(BigDecimal.valueOf(65));
        var minLongitude = new Coordinate(BigDecimal.valueOf(30));
        var maxLongitude = new Coordinate(BigDecimal.valueOf(96));

        var baseDistance = new BigDecimal(450);

        when(weightPriceProvider.minimalPrice()).thenReturn(minimalPrice);
        when(weightPriceProvider.costPerKg()).thenReturn(pricePerKg);
        when(weightPriceProvider.costPerCbm()).thenReturn(pricePerCbm);
        when(weightPriceProvider.minLatitude()).thenReturn(minLatitude.degreesCoordinate());
        when(weightPriceProvider.maxLatitude()).thenReturn(maxLatitude.degreesCoordinate());
        when(weightPriceProvider.minLongitude()).thenReturn(minLongitude.degreesCoordinate());
        when(weightPriceProvider.maxLongitude()).thenReturn(maxLongitude.degreesCoordinate());
        when(weightPriceProvider.baseDistance()).thenReturn(baseDistance);

        var shipment = new Shipment(List.of(new Pack(new Weight(BigInteger.valueOf(1200)),
                                            new Length(BigInteger.valueOf(500)),
                                            new Length(BigInteger.valueOf(500)),
                                            new Length(BigInteger.valueOf(500)))),
                new CurrencyFactory(code -> true).create("RUB"),
                new Station(new Coordinate(BigDecimal.valueOf(51)), new Coordinate(BigDecimal.valueOf(51))),
                new Station(new Coordinate(BigDecimal.valueOf(52)), new Coordinate(BigDecimal.valueOf(52))));
        var expectedPrice = new Price(BigDecimal.valueOf(1250), currency);

        var actualPrice = tariffCalculateUseCase.calcByDistance(shipment);

        assertThat(actualPrice).usingRecursiveComparison()
                .withComparatorForType(BigDecimalComparator.BIG_DECIMAL_COMPARATOR, BigDecimal.class)
                .isEqualTo(expectedPrice);
    }

    @Test
    @DisplayName("Некорректная широта -> исключение")
    void whenNotCorrectLatitude_thenException() {
        var minLatitude = new Coordinate(BigDecimal.valueOf(45));
        var maxLatitude = new Coordinate(BigDecimal.valueOf(65));
        when(weightPriceProvider.minLatitude()).thenReturn(minLatitude.degreesCoordinate());
        when(weightPriceProvider.maxLatitude()).thenReturn(maxLatitude.degreesCoordinate());

        boolean result = tariffCalculateUseCase.latitudeIsCorrect(BigDecimal.TEN);
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Некорректная долгота -> исключение")
    void whenNotCorrectLongitude_thenException() {
        var minLongitude = new Coordinate(BigDecimal.valueOf(30));
        var maxLongitude = new Coordinate(BigDecimal.valueOf(96));
        when(weightPriceProvider.minLongitude()).thenReturn(minLongitude.degreesCoordinate());
        when(weightPriceProvider.maxLongitude()).thenReturn(maxLongitude.degreesCoordinate());

        boolean result = tariffCalculateUseCase.longitudeIsCorrect(BigDecimal.TEN);
        assertThat(result).isFalse();
    }



    @Test
    @DisplayName("Получение минимальной стоимости -> успешно")
    void whenMinimalPrice_thenSuccess() {
        BigDecimal minimalValue = BigDecimal.TEN;
        var minimalPrice = new Price(minimalValue, currency);
        when(weightPriceProvider.minimalPrice()).thenReturn(minimalPrice);

        var actual = tariffCalculateUseCase.minimalPrice();

        assertThat(actual).isEqualTo(minimalPrice);
    }
}