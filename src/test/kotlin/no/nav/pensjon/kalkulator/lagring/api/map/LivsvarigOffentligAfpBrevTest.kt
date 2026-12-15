package no.nav.pensjon.kalkulator.lagring.api.map

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import no.nav.pensjon.kalkulator.lagring.api.dto.LagreAfpOffentligLivsvarigSimuleringDto
import no.nav.pensjon.kalkulator.lagring.api.dto.LagreSimuleringSpecDtoV1
import no.nav.pensjon.kalkulator.lagring.api.dto.LagreVilkaarsproevingsresultatDto
import no.nav.pensjon.kalkulator.lagring.client.skribenten.dto.SimuleringBrevDtoV1
import no.nav.pensjon.kalkulator.lagring.client.skribenten.map.OpprettBrevDtoV1Mapper
import tools.jackson.databind.json.JsonMapper

class LivsvarigOffentligAfpBrevTest : ShouldSpec({
    val mapper = JsonMapper.builder().findAndAddModules().build()
    val beskrivelse = "AFP-beløpet er hentet fra <Statens pensjonskasse>."

    listOf(
        "utelatt beloep" to """{"beskrivelse":"$beskrivelse"}""",
        "beloep satt til null" to """{"beloep":null,"beskrivelse":"$beskrivelse"}""",
        "beloep og beskrivelse" to """
            {
                "beloep":{"alderAar":65,"aarligBeloep":100164,"maanedligBeloep":8347},
                "beskrivelse":"$beskrivelse"
            }
        """,
        "null kroner" to """
            {
                "beloep":{"alderAar":65,"aarligBeloep":0,"maanedligBeloep":0},
                "beskrivelse":"$beskrivelse"
            }
        """,
        "beloep uten beskrivelse" to """
            {
                "beloep":{"alderAar":65,"aarligBeloep":100164,"maanedligBeloep":8347}
            }
        """,
    ).forEach { (scenario, json) ->
        should("videresende livsvarig AFP uendret med $scenario") {
            val afp = mapper.readValue(json, LagreAfpOffentligLivsvarigSimuleringDto::class.java)
            val spec = LagreSimuleringSpecDtoV1(
                alderspensjonListe = emptyList(),
                afpPrivat = null,
                afpOffentligLivsvarig = afp,
                afpOffentligTidsbegrenset = null,
                vilkaarsproevingsresultat = LagreVilkaarsproevingsresultatDto(true, null),
                trygdetid = null,
                pensjonsgivendeInntektListe = null,
                aarligInntektOgPensjonListe = null,
                pensjonsopptjeningListe = null,
                simuleringsinformasjon = null,
                maanedligAlderspensjonForKnekkpunkter = null,
                navEnhetId = null,
            )

            val request = OpprettBrevDtoV1Mapper.toDto(
                source = LagreSimuleringMapperV1.fromDto(spec),
                saksId = 42L,
                forbehold = null,
                kortforbehold = null,
            )
            val brevdata = request.statiskFagsystemBrevdata.shouldBeInstanceOf<SimuleringBrevDtoV1>()
            val videresendt = mapper.readTree(mapper.writeValueAsString(brevdata.simulering.afpOffentligLivsvarig))
            val forventet = mapper.readTree(json)
            videresendt.get("beloep") shouldBe (forventet.get("beloep") ?: mapper.nullNode())
            videresendt.get("beskrivelse") shouldBe (forventet.get("beskrivelse") ?: mapper.nullNode())
        }
    }

    listOf(true, false, null).forEach { visAfp ->
        should("videresende kolonnevalg $visAfp fra simuleringsinformasjon til Skribenten") {
            val kolonnevalg = visAfp?.let { ""","visAfpIAarsoversikt":$it""" }.orEmpty()
            val spec = mapper.readValue(
                """
                {
                    "alderspensjonListe": [],
                    "vilkaarsproevingsresultat": {"erInnvilget": true},
                    "simuleringsinformasjon": {
                        "heltUttakInformasjon": {
                            "alder": {"aar":67,"maaneder":0},
                            "uttaksdato": "2026-01-01",
                            "grad": 100
                        },
                        "kull": "KAP20",
                        "forbeholdVisningsvilkaar": [],
                        "simulererEndringMedAfpPrivat": false
                        $kolonnevalg
                    }
                }
                """.trimIndent(),
                LagreSimuleringSpecDtoV1::class.java,
            )
            val request = OpprettBrevDtoV1Mapper.toDto(
                source = LagreSimuleringMapperV1.fromDto(spec),
                saksId = 42L,
                forbehold = null,
                kortforbehold = null,
            )
            val json = mapper.readTree(mapper.writeValueAsString(request.statiskFagsystemBrevdata))
            json.get("visAfpIAarsoversikt") shouldBe mapper.readTree(visAfp.toString())
        }
    }
})
