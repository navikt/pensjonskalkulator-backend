package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.client.simulator.acl

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import no.nav.pensjon.kalkulator.general.Alder
import java.time.LocalDate
import java.time.ZoneId

class SimulatorTjenestepensjonFoer1963ResultTest : ShouldSpec({

    should("map alderTom riktig når fom og tom er i samme år") {
        val foedselsdato = LocalDate.of(1960, 3, 15)
        val datoFom = LocalDate.of(2025, 4, 1)
        val datoTom = LocalDate.of(2025, 10, 1)

        val dto = SimulatorTjenestepensjonFoer1963Result(
            simulertPensjonListe = listOf(
                SimulatorSimulertPensjon(
                    tpnr = "1",
                    navnOrdning = "test",
                    inkluderteOrdninger = null,
                    leverandorUrl = null,
                    utbetalingsperioder = listOf(
                        SimulatorUtbetalingsperiode(
                            datoFom = localDateToEpochMillis(datoFom),
                            datoTom = localDateToEpochMillis(datoTom),
                            grad = 100,
                            arligUtbetaling = 120000.0,
                            ytelsekode = "AP",
                            mangelfullSimuleringkode = null
                        )
                    )
                )
            ),
            feilkode = null,
            relevanteTpOrdninger = emptyList()
        )

        val result = dto.internalValue(foedselsdato)
        val periode = result.utbetalingsperiodeListe.first()

        periode.alderFom shouldBe Alder(aar = 65, maaneder = 0)
        periode.alderTom shouldBe Alder(aar = 65, maaneder = 6)
    }

    should("map alderTom riktig når fom og tom er i forskjellige år") {
        val foedselsdato = LocalDate.of(1960, 3, 15)
        val datoFom = LocalDate.of(2025, 4, 1)
        val datoTom = LocalDate.of(2026, 10, 1)

        val dto = SimulatorTjenestepensjonFoer1963Result(
            simulertPensjonListe = listOf(
                SimulatorSimulertPensjon(
                    tpnr = "1",
                    navnOrdning = "test",
                    inkluderteOrdninger = null,
                    leverandorUrl = null,
                    utbetalingsperioder = listOf(
                        SimulatorUtbetalingsperiode(
                            datoFom = localDateToEpochMillis(datoFom),
                            datoTom = localDateToEpochMillis(datoTom),
                            grad = 100,
                            arligUtbetaling = 120000.0,
                            ytelsekode = "AP",
                            mangelfullSimuleringkode = null
                        )
                    )
                )
            ),
            feilkode = null,
            relevanteTpOrdninger = emptyList()
        )

        val result = dto.internalValue(foedselsdato)
        val periode = result.utbetalingsperiodeListe.first()

        periode.alderFom shouldBe Alder(aar = 65, maaneder = 0)
        periode.alderTom shouldBe Alder(aar = 66, maaneder = 6)
    }
})

private fun localDateToEpochMillis(date: LocalDate): Long =
    date.atStartOfDay(ZoneId.of("Europe/Oslo")).toInstant().toEpochMilli()