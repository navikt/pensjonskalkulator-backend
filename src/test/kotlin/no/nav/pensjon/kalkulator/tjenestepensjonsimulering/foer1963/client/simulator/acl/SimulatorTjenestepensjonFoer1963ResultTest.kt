package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.client.simulator.acl

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import no.nav.pensjon.kalkulator.general.Alder
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.OffentligTjenestepensjonSimuleringFoer1963Resultat
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.UtbetalingsperiodeResultat
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.YtelsestypeFoer1963
import java.time.LocalDate
import java.time.ZoneId

class SimulatorTjenestepensjonFoer1963ResultTest : ShouldSpec({

    should("map alderTom riktig når fom og tom er i samme år") {
        val foedselsdato = LocalDate.of(1960, 3, 15)
        val datoFom = LocalDate.of(2025, 4, 1)
        val datoTom = LocalDate.of(2025, 10, 1)

        SimulatorTjenestepensjonFoer1963Result(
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
                            mangelfullSimuleringkode = "M"
                        )
                    )
                )
            ),
            feilkode = null,
            relevanteTpOrdninger = listOf("O1", "O2")
        ).internalValue(foedselsdato) shouldBe OffentligTjenestepensjonSimuleringFoer1963Resultat(
            tpNummer = "1",
            ordningNavn = "test",
            utbetalingsperiodeListe = listOf(
                UtbetalingsperiodeResultat(
                    alderFom = Alder(aar = 65, maaneder = 0),
                    alderTom = Alder(aar = 65, maaneder = 6),
                    grad = 100,
                    aarligUtbetaling = 120000.0,
                    ytelsestype = YtelsestypeFoer1963.ALDERSPENSJON,
                    mangelfullSimuleringkode = "M"
                )
            ),
            feilkode = null,
            relevantTpOrdningListe = listOf("O1", "O2")
        )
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