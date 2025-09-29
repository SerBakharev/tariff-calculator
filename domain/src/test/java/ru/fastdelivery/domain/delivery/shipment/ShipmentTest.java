package ru.fastdelivery.domain.delivery.shipment;

import org.junit.jupiter.api.Test;
import ru.fastdelivery.domain.common.coordinats.Coordinate;
import ru.fastdelivery.domain.common.coordinats.Station;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.dimensions.Length;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Pack;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ShipmentTest {


    @Test
    void whenSummarizingWeightOfAllPackages_thenReturnSum() {
        var weight1 = new Weight(BigInteger.TEN);
        var weight2 = new Weight(BigInteger.ONE);
        var length1 = new Length(BigInteger.valueOf(1_000));
        var length2 = new Length(BigInteger.valueOf(500));

        var packages = List.of(new Pack(weight1, length1, length1, length1), new Pack(weight2, length1, length1, length2));
        var shipment = new Shipment(packages,
                new CurrencyFactory(code -> true).create("RUB"),
                new Station(new Coordinate(BigDecimal.valueOf(50)), new Coordinate(BigDecimal.valueOf(50))),
                new Station(new Coordinate(BigDecimal.valueOf(60)), new Coordinate(BigDecimal.valueOf(60))));

        var massOfShipment = shipment.weightAllPackages();

        assertThat(massOfShipment.weightGrams()).isEqualByComparingTo(BigInteger.valueOf(11));
    }

    @Test
    void whenSummarizingVolumeOfAllPackages_thenReturnSum() {
        var weight1 = new Weight(BigInteger.TEN);
        var weight2 = new Weight(BigInteger.ONE);
        var length1 = new Length(BigInteger.valueOf(1_000));
        var length2 = new Length(BigInteger.valueOf(500));

        var packages = List.of(new Pack(weight1, length1, length1, length1), new Pack(weight2, length1, length1, length2));
        var shipment = new Shipment(packages,
                new CurrencyFactory(code -> true).create("RUB"),
                new Station(new Coordinate(BigDecimal.valueOf(50)), new Coordinate(BigDecimal.valueOf(50))),
                new Station(new Coordinate(BigDecimal.valueOf(60)), new Coordinate(BigDecimal.valueOf(60))));

        var volumeOfShipment = shipment.volumeAllPackages();

        assertEquals(0, volumeOfShipment.compareTo(BigDecimal.valueOf(1.5000)));
    }

}