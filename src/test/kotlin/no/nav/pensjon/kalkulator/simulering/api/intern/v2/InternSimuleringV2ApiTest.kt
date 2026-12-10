package no.nav.pensjon.kalkulator.simulering.api.intern.v2

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import no.nav.pensjon.kalkulator.mock.PersonFactory.personWithPensjoneringAldre
import no.nav.pensjon.kalkulator.person.PersonService
import no.nav.pensjon.kalkulator.simulering.AfpBeloepKilde
import no.nav.pensjon.kalkulator.simulering.SimuleringResult
import no.nav.pensjon.kalkulator.simulering.SimuleringService
import no.nav.pensjon.kalkulator.simulering.SimulertAfpOffentlig
import no.nav.pensjon.kalkulator.simulering.Vilkaarsproeving
import no.nav.pensjon.kalkulator.simulering.api.intern.v2.acl.result.SimuleringV2Result
import no.nav.pensjon.kalkulator.tech.json.ObjectMapperConfiguration
import no.nav.pensjon.kalkulator.tech.trace.TraceAid
import no.nav.pensjon.kalkulator.validity.Problem
import no.nav.pensjon.kalkulator.validity.ProblemType
import org.springframework.http.MediaType
import org.springframework.test.json.JsonCompareMode.STRICT
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders

class InternSimuleringV2ApiTest : ShouldSpec({

    val specJson = """{
        "simuleringstype": "ALDERSPENSJON",
        "heltUttak": {"uttaksalder": {"aar": 62, "maaneder": 6}}
    }"""
    val jsonMapper = ObjectMapperConfiguration().objectMapper()
    val service = mockk<SimuleringService>()
    val personService = mockk<PersonService> {
        every { getPerson() } returns personWithPensjoneringAldre()
    }
    val traceAid = mockk<TraceAid>(relaxed = true) {
        every { callId() } returns "call-id"
    }
    val controller = InternSimuleringControllerV2(
        service, traceAid, jsonMapper, personService, "https://example.org"
    )
    val mvc = MockMvcBuilders.standaloneSetup(controller).build()

    listOf(
        AfpBeloepKilde.VEDTAK to "VEDTAK",
        AfpBeloepKilde.TP_ORDNING to "TP_ORDNING",
        AfpBeloepKilde.PENSJONSSIMULATOR to "NAV_ESTIMERT"
    ).forEach { (kilde, expectedKilde) ->
        should("return $expectedKilde in V2 for $kilde") {
            every { service.simulerPensjon(any()) } returns result(
                listOf(SimulertAfpOffentlig(62, 60000, 10000, kilde))
            )

            val response = mvc.perform(
                post("/api/intern/v2/pensjon/simulering")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(specJson)
            )
                .andExpect(status().isOk())
                .andReturn()

            val body = jsonMapper.readValue(response.response.contentAsString, SimuleringV2Result::class.java)
            val oevreAlder = personWithPensjoneringAldre().pensjoneringAldre.oevreAlder.aar
            body.livsvarigOffentligAfpListe?.map { it.alderAar } shouldBe (62..oevreAlder).toList()
            body.livsvarigOffentligAfpListe?.forEach {
                it.afpBeloepKilde.name shouldBe expectedKilde
                it.aarligBeloep shouldBe 60000
                it.maanedligBeloep shouldBe 10000
            }
            body.logViewerUrl shouldBe
                    "https://example.org/?transaction=call-id&showResponse=true&showDollyAndOrkestratoren=false"

            verify { service.simulerPensjon(match { it.tillatSenereFoersteuttakForUfoere }) }
        }
    }

    listOf(
        ProblemType.UGYLDIG_INNTEKT to 400,
        ProblemType.PERSON_IKKE_FUNNET to 404,
        ProblemType.UTILSTREKKELIG_OPPTJENING to 200,
        ProblemType.TREDJEPARTSFEIL to 500
    ).forEach { (problemType, httpStatus) ->
        should("preserve HTTP status $httpStatus for $problemType") {
            every { service.simulerPensjon(any()) } returns result(emptyList()).copy(
                problem = Problem(problemType, "problem")
            )

            mvc.perform(
                post("/api/intern/v2/pensjon/simulering")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(specJson)
            )
                .andExpect(status().`is`(httpStatus))
                .andExpect(jsonPath("$.problem.kode").value(problemType.name))
                .andExpect(jsonPath("$.problem.beskrivelse").value("problem"))
        }
    }

    should("return the V2 error contract on unexpected errors") {
        every { service.simulerPensjon(any()) } throws IllegalStateException("simulering feilet")
        val expectedTraceId = TraceAid.traceId()

        mvc.perform(
            post("/api/intern/v2/pensjon/simulering")
                .contentType(MediaType.APPLICATION_JSON)
                .content(specJson)
        )
            .andExpect(status().isInternalServerError())
            .andExpect(content().json("""{
                "alderspensjonListe": [],
                "vilkaarsproevingsresultat": {"erInnvilget": false},
                "opptjeningListe": [],
                "problem": {
                    "kode": "SERVERFEIL",
                    "beskrivelse": "simulering feilet",
                    "traceId": "$expectedTraceId"
                }
            }""", STRICT))
    }

    should("not expose a V3 endpoint") {
        mvc.perform(
            post("/api/intern/v3/pensjon/simulering")
                .contentType(MediaType.APPLICATION_JSON)
                .content(specJson)
        )
            .andExpect(status().isNotFound())
    }
})

private fun result(utbetalinger: List<SimulertAfpOffentlig>) =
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
