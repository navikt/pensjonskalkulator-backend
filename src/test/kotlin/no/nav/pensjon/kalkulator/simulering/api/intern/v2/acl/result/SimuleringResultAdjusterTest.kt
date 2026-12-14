package no.nav.pensjon.kalkulator.simulering.api.intern.v2.acl.result

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe

class SimuleringResultAdjusterTest : ShouldSpec({

    context("justerLivsvarigOffentligAfpListe") {
        should("beholde tom liste uten å kreve øvre alder") {
            SimuleringResultAdjuster.justerLivsvarigOffentligAfpListe(emptyList()) {
                error("Skal ikke hente øvre alder for tom AFP-liste")
            } shouldBe emptyList()
        }

        should("videreføre første utbetaling til og med øvre alder") {
            val pensjon = SimuleringV2AldersbestemtUtbetaling(62, 120000, 10000, SimuleringV2AfpBeloepKilde.NAV_ESTIMERT)

            SimuleringResultAdjuster.justerLivsvarigOffentligAfpListe(listOf(pensjon)) { 76 } shouldBe
                    (62..76).map { pensjon.copy(alderAar = it) }
        }

        should("beholde første utbetaling og videreføre andre utbetaling") {
            val foerste = SimuleringV2AldersbestemtUtbetaling(62, 60000, 10000, SimuleringV2AfpBeloepKilde.VEDTAK)
            val andre = SimuleringV2AldersbestemtUtbetaling(63, 132000, 11000, SimuleringV2AfpBeloepKilde.TP_ORDNING)

            SimuleringResultAdjuster.justerLivsvarigOffentligAfpListe(listOf(foerste, andre)) { 75 } shouldBe
                    listOf(foerste) + (63..75).map { andre.copy(alderAar = it) }
        }

        should("fylle mellomliggende aldre med siste kjente utbetaling uavhengig av rekkefølge") {
            val foerste = SimuleringV2AldersbestemtUtbetaling(62, 120000, 10000, SimuleringV2AfpBeloepKilde.TP_ORDNING)
            val andre = SimuleringV2AldersbestemtUtbetaling(65, 132000, 11000, SimuleringV2AfpBeloepKilde.NAV_ESTIMERT)

            SimuleringResultAdjuster.justerLivsvarigOffentligAfpListe(listOf(andre, foerste)) { 67 } shouldBe
                    (62..64).map { foerste.copy(alderAar = it) } +
                    (65..67).map { andre.copy(alderAar = it) }
        }

        should("ikke returnere aldre over øvre alder") {
            val pensjon = SimuleringV2AldersbestemtUtbetaling(75, 120000, 10000, SimuleringV2AfpBeloepKilde.VEDTAK)

            SimuleringResultAdjuster.justerLivsvarigOffentligAfpListe(listOf(pensjon)) { 75 } shouldBe listOf(pensjon)
            SimuleringResultAdjuster.justerLivsvarigOffentligAfpListe(listOf(pensjon)) { 74 } shouldBe emptyList()
        }

        should("hente øvre alder kun én gang når listen inneholder utbetalinger") {
            var antallKall = 0
            val pensjon = SimuleringV2AldersbestemtUtbetaling(62, 120000, 10000, SimuleringV2AfpBeloepKilde.TP_ORDNING)

            SimuleringResultAdjuster.justerLivsvarigOffentligAfpListe(listOf(pensjon)) {
                antallKall++
                75
            } shouldBe (62..75).map { pensjon.copy(alderAar = it) }

            antallKall shouldBe 1
        }
    }

    context("justerAlderspensjonListe") {
        context("alder 0 år er i listen, nåværende alder er ikke i listen") {
            should("erstatte alder 0 med nåværende alder") {
                val result = SimuleringResultAdjuster.justerAlderspensjonListe(
                    pensjonListe = listOf(
                        SimuleringV2Alderspensjon(
                            alderAar = 0,
                            beloep = 3,
                            inntektspensjonBeloep = 1,
                            basispensjonBeloep = 2,
                            garantipensjonBeloep = null,
                            garantipensjonSats = null,
                            garantitilleggBeloep = null,
                            restpensjonBeloep = null,
                            gjenlevendetillegg = null,
                            minstePensjonsnivaaSats = null,
                            delingstall = null,
                            forholdstall = null,
                            pensjonsbeholdningFoerUttakBeloep = null,
                            kapittel19Andel = null,
                            kapittel20Andel = null,
                            sluttpoengtall = null,
                            kapittel19Trygdetid = null,
                            kapittel20Trygdetid = null,
                            poengaarTom1991 = null,
                            poengaarFom1992 = null
                        )
                    ),
                    naavaerendeAlderAar = 61
                )

                result shouldHaveSize 1
                with(result.first()) {
                    alderAar shouldBe 61
                    beloep shouldBe 3
                    inntektspensjonBeloep shouldBe 1
                    basispensjonBeloep shouldBe 2
                }
            }
        }
    }
})