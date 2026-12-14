package no.nav.pensjon.kalkulator.simulering.api

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import no.nav.pensjon.kalkulator.simulering.AfpBeloepKilde
import no.nav.pensjon.kalkulator.simulering.SimuleringResult
import no.nav.pensjon.kalkulator.simulering.SimulertAfpOffentlig
import no.nav.pensjon.kalkulator.simulering.Vilkaarsproeving
import no.nav.pensjon.kalkulator.simulering.api.map.AnonymSimuleringResultMapperV1
import no.nav.pensjon.kalkulator.simulering.api.map.PersonligSimuleringExtendedResultMapperV9
import no.nav.pensjon.kalkulator.simulering.api.map.PersonligSimuleringResultMapperV9
import no.nav.pensjon.kalkulator.simulering.api.v1.acl.result.MappingMode
import no.nav.pensjon.kalkulator.simulering.api.v1.acl.result.SimuleringResultMapper
import no.nav.pensjon.kalkulator.tech.json.ObjectMapperConfiguration
import java.time.LocalDate

class SimuleringKildeCompatibilityTest : ShouldSpec({

    val jsonMapper = ObjectMapperConfiguration().objectMapper()
    val foedselsdato = LocalDate.of(1963, 1, 1)
    val source = SimuleringResult(
        alderspensjonListe = emptyList(),
        livsvarigOffentligAfpListe = listOf(SimulertAfpOffentlig(62, 60000, 10000)),
        privatAfpListe = emptyList(),
        vilkaarsproeving = Vilkaarsproeving(innvilget = true),
        harForLiteTrygdetid = false,
        trygdetid = 40,
        opptjeningListe = emptyList()
    )
    val mappings: Map<String, (SimuleringResult) -> Any> = mapOf(
        "intern v1" to { SimuleringResultMapper.toDto(it, 62, MappingMode.INTERNAL) },
        "ekstern v1" to { SimuleringResultMapper.toDto(it, 62, MappingMode.NORMAL_EXTERNAL) },
        "utvidet ekstern v1" to { SimuleringResultMapper.toDto(it, 62, MappingMode.EXTENDED_EXTERNAL) },
        "personlig v9" to { PersonligSimuleringResultMapperV9.resultV9(it, foedselsdato) },
        "utvidet personlig v9" to { PersonligSimuleringExtendedResultMapperV9.extendedResultV9(it, foedselsdato) },
        "anonym v1" to AnonymSimuleringResultMapperV1::resultatV1
    )

    mappings.forEach { (name, mapping) ->
        AfpBeloepKilde.entries.forEach { kilde ->
            should("preserve the $name JSON contract for source $kilde") {
                val withKilde = source.copy(
                    livsvarigOffentligAfpListe = source.livsvarigOffentligAfpListe.map { it.copy(kilde = kilde) }
                )
                val json = jsonMapper.writeValueAsString(mapping(withKilde))

                json shouldBe jsonMapper.writeValueAsString(mapping(source))
                json.contains("\"afpBeloepKilde\"") shouldBe false
                json.contains("\"kilde\"") shouldBe false
            }
        }
    }
})
