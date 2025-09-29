package ru.fastdelivery.presentation.api.request;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.math.BigInteger;

public record CargoStation(
        @Schema(description = "Координаты широты, градусы", example = "73.398660")
        BigDecimal latitude,

        @Schema(description = "Координаты долготы, градусы", example = "55.027532")
        BigDecimal longitude
) {
}
