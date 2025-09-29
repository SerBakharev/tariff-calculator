package ru.fastdelivery.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

import javax.inject.Named;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Named
@RequiredArgsConstructor
@Slf4j
public class TariffCalculateUseCase {
    private final WeightPriceProvider weightPriceProvider;

    public Price calc(Shipment shipment) {
        var weightAllPackagesKg = shipment.weightAllPackages().kilograms();
        var minimalPrice = weightPriceProvider.minimalPrice();

        return weightPriceProvider
                .costPerKg()
                .multiply(weightAllPackagesKg)
                .max(minimalPrice);
    }

    public Price calcByVolume(Shipment shipment) {
        var volumeAllPackages = shipment.volumeAllPackages();
        return weightPriceProvider
                .costPerCbm()
                .multiply(volumeAllPackages)
                .max(calc(shipment));
    }

    public Price calcByDistance(Shipment shipment) {
        if(!latitudeIsCorrect(shipment.departure().latitude().degreesCoordinate()) ||
                !latitudeIsCorrect(shipment.destination().latitude().degreesCoordinate())) {
        throw new IllegalArgumentException("latitude should be between " + weightPriceProvider.minLatitude()
                + " and " + weightPriceProvider.maxLatitude());
        }
        if(!longitudeIsCorrect(shipment.departure().longitude().degreesCoordinate()) ||
                !longitudeIsCorrect(shipment.destination().longitude().degreesCoordinate())) {
            throw new IllegalArgumentException("longitude should be between " + weightPriceProvider.minLongitude()
                    + " and " + weightPriceProvider.maxLongitude());
        }
        Price basedPrice = calcByVolume(shipment);
        log.info("BasedPrice is: " + basedPrice);

        BigDecimal distanceCoefficient = getDistanceBetweenStations(shipment)
                .divide(weightPriceProvider.baseDistance(), 2, RoundingMode.HALF_UP);
        log.info("distanceCoefficient is " + distanceCoefficient);

        if(distanceCoefficient.compareTo(BigDecimal.ONE) < 0) {
            return basedPrice;
        } else {
            return basedPrice.multiply(distanceCoefficient);
        }


    }

    public Price minimalPrice() {
        return weightPriceProvider.minimalPrice();
    }

    public BigDecimal getDistanceBetweenStations(Shipment shipment) {
        double lat1Deg = (shipment.departure().latitude().degreesCoordinate())
                .min(shipment.destination().latitude().degreesCoordinate()).doubleValue();
        double lat2Deg = (shipment.departure().latitude().degreesCoordinate())
                .max(shipment.destination().latitude().degreesCoordinate()).doubleValue();
        double lon1Deg = (shipment.departure().longitude().degreesCoordinate())
                .min(shipment.destination().longitude().degreesCoordinate()).doubleValue();
        double lon2Deg = (shipment.departure().longitude().degreesCoordinate())
                .max(shipment.destination().longitude().degreesCoordinate()).doubleValue();
        double lat1Rad = Math.toRadians(lat1Deg);
        double lon1Rad = Math.toRadians(lon1Deg);
        double lat2Rad = Math.toRadians(lat2Deg);
        double lon2Rad = Math.toRadians(lon2Deg);

        double dLat = lat2Rad - lat1Rad;
        double dLon = lon2Rad - lon1Rad;

        double a = Math.pow(Math.sin(dLat / 2), 2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                        Math.pow(Math.sin(dLon / 2), 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)); // более устойчивая форма

        double radiusOfEarth = 6371e3; // Радиус Земли в метрах
        double distance = radiusOfEarth * c;
        BigDecimal roundedDistanceKm = BigDecimal.valueOf(distance).divide(BigDecimal.valueOf(1000), 3, RoundingMode.HALF_UP);
        log.info("distance was calculated and amounted to " + roundedDistanceKm + " km");

        return roundedDistanceKm;
    }

    public boolean latitudeIsCorrect(BigDecimal latitude) {
        if((latitude.compareTo(weightPriceProvider.minLatitude()) >= 0)
                && (latitude.compareTo(weightPriceProvider.maxLatitude()) <= 0)) {
            return true;
        } else {
            return false;
        }
    }

    public boolean longitudeIsCorrect(BigDecimal longitude) {
        if((longitude.compareTo(weightPriceProvider.minLongitude()) >= 0)
                && (longitude.compareTo(weightPriceProvider.maxLongitude()) <= 0)) {
            return true;
        } else {
            return false;
        }
    }


}
