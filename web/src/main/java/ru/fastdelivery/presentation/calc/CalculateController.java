package ru.fastdelivery.presentation.calc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.fastdelivery.domain.common.coordinats.Coordinate;
import ru.fastdelivery.domain.common.coordinats.Station;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.dimensions.Length;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Pack;
import ru.fastdelivery.domain.delivery.shipment.Shipment;
import ru.fastdelivery.presentation.api.request.CalculatePackagesRequest;
import ru.fastdelivery.presentation.api.request.CargoPackage;
import ru.fastdelivery.presentation.api.request.CargoStation;
import ru.fastdelivery.presentation.api.response.CalculatePackagesResponse;
import ru.fastdelivery.usecase.TariffCalculateUseCase;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/calculate/")
@RequiredArgsConstructor
@Tag(name = "Расчеты стоимости доставки")
public class CalculateController {
    private final TariffCalculateUseCase tariffCalculateUseCase;
    private final CurrencyFactory currencyFactory;

    @PostMapping
    @Operation(summary = "Расчет стоимости по упаковкам груза")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successful operation"),
        @ApiResponse(responseCode = "400", description = "Invalid input provided")
    })
    public CalculatePackagesResponse calculate(
            @Valid @RequestBody CalculatePackagesRequest request) {
        /*var packsWeights = request.packages().stream()
                .map(CargoPackage::new)
                .map(Weight::new)
                .map(Pack::new)
                .toList();
                */
        List<Pack> fullyPacks = new ArrayList<>();
        List<CargoPackage> requestPacks = request.packages();

        for (CargoPackage pack :requestPacks) {
            fullyPacks.add(new Pack (new Weight(pack.weight()), new Length(pack.length()), new Length(pack.width()), new Length(pack.height())));
        }
        CargoStation requestDeparture = request.departure();
        CargoStation requestDestination = request.destination();
        Station departure = new Station(new Coordinate(requestDeparture.latitude()), new Coordinate(requestDeparture.longitude()));
        Station destination = new Station(new Coordinate(requestDestination.latitude()), new Coordinate(requestDestination.longitude()));

        var shipment = new Shipment(fullyPacks, currencyFactory.create(request.currencyCode()), departure, destination);
        var totalPrice = tariffCalculateUseCase.calcByDistance(shipment);

        var minimalPrice = tariffCalculateUseCase.minimalPrice();
        return new CalculatePackagesResponse(totalPrice, minimalPrice);
    }
}

