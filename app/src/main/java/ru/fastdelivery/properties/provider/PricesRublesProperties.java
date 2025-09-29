package ru.fastdelivery.properties.provider;

import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.usecase.WeightPriceProvider;

import java.math.BigDecimal;

/**
 * Настройки базовых цен стоимости перевозки из конфига
 */
@ConfigurationProperties("cost.rub")
@Setter
public class PricesRublesProperties implements WeightPriceProvider {

    private BigDecimal perKg;
    private BigDecimal minimal;
    private BigDecimal perCbm;
    private BigDecimal minLatitude;
    private BigDecimal maxLatitude;
    private BigDecimal minLongitude;
    private BigDecimal maxLongitude;
    private BigDecimal baseDistance;

    @Autowired
    private CurrencyFactory currencyFactory;

    @Override
    public Price costPerKg() {
        return new Price(perKg, currencyFactory.create("RUB"));
    }

    @Override
    public Price costPerCbm() {
        return new Price(perCbm, currencyFactory.create("RUB"));
    }

    @Override
    public Price minimalPrice() {
        return new Price(minimal, currencyFactory.create("RUB"));
    }

    @Override
    public BigDecimal minLatitude() {
        return minLatitude;
    }

    @Override
    public BigDecimal maxLatitude() {
        return maxLatitude;
    }

    @Override
    public BigDecimal minLongitude() {
        return minLongitude;
    }

    @Override
    public BigDecimal maxLongitude() {
        return maxLongitude;
    }

    @Override
    public BigDecimal baseDistance() {
        return baseDistance;
    }
}
