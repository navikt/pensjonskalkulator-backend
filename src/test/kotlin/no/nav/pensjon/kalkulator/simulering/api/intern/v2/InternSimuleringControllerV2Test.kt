package no.nav.pensjon.kalkulator.simulering.api.intern.v2

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import no.nav.pensjon.kalkulator.general.Alder
import no.nav.pensjon.kalkulator.mock.PersonFactory.personWithPensjoneringAldre
import no.nav.pensjon.kalkulator.person.PersonService
import no.nav.pensjon.kalkulator.simulering.SimuleringResult
import no.nav.pensjon.kalkulator.simulering.SimuleringService
import no.nav.pensjon.kalkulator.simulering.SimulertAfpOffentlig
import no.nav.pensjon.kalkulator.simulering.Vilkaarsproeving
import no.nav.pensjon.kalkulator.simulering.api.intern.v2.acl.result.SimuleringV2AldersbestemtUtbetaling
import no.nav.pensjon.kalkulator.simulering.api.intern.v2.acl.result.SimuleringV2AfpBeloepKilde
import no.nav.pensjon.kalkulator.simulering.api.intern.v2.acl.spec.SimuleringV2AlderSpec
import no.nav.pensjon.kalkulator.simulering.api.intern.v2.acl.spec.SimuleringV2HeltUttakSpec
import no.nav.pensjon.kalkulator.simulering.api.intern.v2.acl.spec.SimuleringV2SimuleringstypeSpec
import no.nav.pensjon.kalkulator.simulering.api.intern.v2.acl.spec.SimuleringV2Spec
import no.nav.pensjon.kalkulator.tech.json.ObjectMapperConfiguration
import no.nav.pensjon.kalkulator.validity.Problem
import no.nav.pensjon.kalkulator.validity.ProblemType
import org.springframework.http.HttpStatus

class InternSimuleringControllerV2Test : ShouldSpec({

    val spec = SimuleringV2Spec(
        simuleringstype = SimuleringV2SimuleringstypeSpec.ALDERSPENSJON,
        heltUttak = SimuleringV2HeltUttakSpec(SimuleringV2AlderSpec(62, 6))
    )

    listOf(Alder(75, 0), Alder(76, 4)).forEach { oevreAlder ->
        listOf(
            listOf(SimulertAfpOffentlig(62, 60000, 10000)),
            listOf(SimulertAfpOffentlig(62, 60000, 10000), SimulertAfpOffentlig(63, 132000, 11000))
        ).forEach { utbetalinger ->
            should("returnere årlige AFP-utbetalinger til $oevreAlder fra ${utbetalinger.size} utbetalinger") {
                val result = simuleringResult(utbetalinger)
                val service = mockk<SimuleringService> {
                    every { simulerPensjon(spec.toInternalValue(tillatSenereFoersteuttakForUfoere = true)) } returns result
                }
                val person = personWithPensjoneringAldre()
                val personService = mockk<PersonService> {
                    every { getPerson() } returns person.copy(
                        pensjoneringAldre = person.pensjoneringAldre.copy(oevreAlder = oevreAlder)
                    )
                }
                val controller = InternSimuleringControllerV2(
                    service = service,
                    traceAid = mockk(relaxed = true),
                    jsonMapper = ObjectMapperConfiguration().objectMapper(),
                    personService = personService,
                    logViewerUrl = "https://example.org"
                )

                val response = controller.simulerPensjon(spec, request = mockk())

                response.statusCode shouldBe HttpStatus.OK
                response.body?.livsvarigOffentligAfpListe shouldBe (62..oevreAlder.aar).map { alder ->
                    val utbetaling = if (alder == 62) utbetalinger.first() else utbetalinger.last()
                    SimuleringV2AldersbestemtUtbetaling(
                        alder, utbetaling.beloep, utbetaling.maanedligBeloep, SimuleringV2AfpBeloepKilde.NAV_ESTIMERT
                    )
                }
                result.livsvarigOffentligAfpListe shouldBe utbetalinger
                verify(exactly = 1) { personService.getPerson() }
            }
        }
    }

    listOf(null, Problem(ProblemType.PERSON_IKKE_FUNNET, "person")).forEach { problem ->
        should("ikke hente aldersgrenser når AFP-listen er tom og problem er $problem") {
            val service = mockk<SimuleringService> {
                every { simulerPensjon(any()) } returns simuleringResult(emptyList()).copy(problem = problem)
            }
            val personService = mockk<PersonService>()
            val controller = InternSimuleringControllerV2(
                service = service,
                traceAid = mockk(relaxed = true),
                jsonMapper = ObjectMapperConfiguration().objectMapper(),
                personService = personService,
                logViewerUrl = "https://example.org"
            )

            val response = controller.simulerPensjon(spec, request = mockk())

            response.statusCode shouldBe if (problem == null) HttpStatus.OK else HttpStatus.NOT_FOUND
            response.body?.livsvarigOffentligAfpListe shouldBe emptyList()
            verify(exactly = 0) { personService.getPerson() }
        }
    }
})

private fun simuleringResult(utbetalinger: List<SimulertAfpOffentlig>) =
    SimuleringResult(
        alderspensjonListe = emptyList(),
        livsvarigOffentligAfpListe = utbetalinger,
        privatAfpListe = emptyList(),
        vilkaarsproeving = Vilkaarsproeving(innvilget = true),
        harForLiteTrygdetid = false,
        trygdetid = 40,
        opptjeningListe = emptyList(),
        alderAar = 62
    )
