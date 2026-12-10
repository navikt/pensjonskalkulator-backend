package no.nav.pensjon.kalkulator.simulering.client.simulator.acl.result

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import no.nav.pensjon.kalkulator.simulering.AfpBeloepKilde
import no.nav.pensjon.kalkulator.simulering.SimulertAfpOffentlig
import no.nav.pensjon.kalkulator.tech.json.ObjectMapperConfiguration

class PersonligSimuleringResultMapperTest : ShouldSpec({

    val jsonMapper = ObjectMapperConfiguration().objectMapper()

    listOf(
        "" to AfpBeloepKilde.PENSJONSSIMULATOR,
        """, "kilde": null""" to AfpBeloepKilde.PENSJONSSIMULATOR,
        """, "kilde": "VEDTAK"""" to AfpBeloepKilde.VEDTAK,
        """, "kilde": "TP_ORDNING"""" to AfpBeloepKilde.TP_ORDNING,
        """, "kilde": "PENSJONSSIMULATOR"""" to AfpBeloepKilde.PENSJONSSIMULATOR
    ).forEach { (kildeJson, expectedKilde) ->
        should("read and map AFP source $kildeJson to $expectedKilde") {
            val dto = jsonMapper.readValue(
                """{
                    "alderspensjonListe": [],
                    "livsvarigOffentligAfpListe": [
                        {"alderAar": 62, "beloep": 60000, "maanedligBeloep": 10000 $kildeJson}
                    ],
                    "privatAfpListe": [],
                    "vilkaarsproevingsresultat": {"erInnvilget": true},
                    "opptjeningListe": []
                }""",
                PersonligSimuleringResultDto::class.java
            )

            PersonligSimuleringResultMapper.fromDto(dto).livsvarigOffentligAfpListe shouldBe listOf(
                SimulertAfpOffentlig(62, 60000, 10000, expectedKilde)
            )
        }
    }
})
