package no.nav.pensjon.kalkulator.lagring

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import no.nav.pensjon.kalkulator.lagring.SanityVisningsvilkaar.BEREGNER_AFP_PRIVAT
import no.nav.pensjon.kalkulator.lagring.SanityVisningsvilkaar.HAR_UFOERETRYGD
import no.nav.pensjon.kalkulator.lagring.client.LagreSimuleringClient
import no.nav.pensjon.kalkulator.lagring.client.sanity.ForbeholdClient
import no.nav.pensjon.kalkulator.lagring.client.sanity.dto.SanityBetingelse
import no.nav.pensjon.kalkulator.lagring.client.sanity.dto.SanityForbeholdAvsnittDto
import no.nav.pensjon.kalkulator.lagring.client.sanity.dto.SanityVilkaarGruppe
import no.nav.pensjon.kalkulator.lagring.client.sanity.map.SanityForbeholdMapper
import no.nav.pensjon.kalkulator.sak.SakService
import no.nav.pensjon.kalkulator.sak.SakType

class LagreSimuleringServiceTest : ShouldSpec({

    val sakService = mockk<SakService>()
    val client = mockk<LagreSimuleringClient>()
    val forbeholdClient = mockk<ForbeholdClient>()
    val service = LagreSimuleringService(sakService, client, forbeholdClient)

    should("hente sakId og delegere lagring til klient") {
        val simulering = simulering()
        val response = lagreSimuleringResponse()
        every { sakService.hentEllerOpprettSak(SakType.ALDERSPENSJON) } returns SAK_ID
        every { forbeholdClient.fetchForbeholdOgKortforbehold() } returns ForbeholdOgKortforbehold(forbehold = null, kortforbehold = null)
        every { client.lagreSimulering(SAK_ID, simulering, ForbeholdInnhold(seksjoner = emptyList()), null) } returns response

        service.lagreSimulering(simulering) shouldBe response

        verify(exactly = 1) { sakService.hentEllerOpprettSak(SakType.ALDERSPENSJON) }
        verify(exactly = 1) { client.lagreSimulering(SAK_ID, simulering, ForbeholdInnhold(seksjoner = emptyList()), null) }
    }

    should("returnere respons fra klient") {
        val simulering = simulering()
        val expected = LagreSimuleringResponse(brevId = "brev-999", sakId = "sak-999")
        every { sakService.hentEllerOpprettSak(SakType.ALDERSPENSJON) } returns SAK_ID
        every { forbeholdClient.fetchForbeholdOgKortforbehold() } returns ForbeholdOgKortforbehold(forbehold = null, kortforbehold = null)
        every { client.lagreSimulering(SAK_ID, simulering, ForbeholdInnhold(seksjoner = emptyList()), null) } returns expected

        service.lagreSimulering(simulering) shouldBe expected
    }

    val forbehold = SanityForbeholdMapper.fromDto(
        listOf(SanityForbeholdAvsnittDto(
            overskrift = "Uføretrygd og AFP",
            innhold = null,
            alltidSynlig = false,
            vilkaar = listOf("beregnerAfpPrivat", "beregnerAfpOffentlig").map { afpTag ->
                SanityVilkaarGruppe(listOf("harUfoeretrygd", afpTag).map { SanityBetingelse(it, negert = false) })
            }
        ))
    )

    for ((offentligAfp, vilkaar, vises) in listOf(
        Triple(true, listOf(HAR_UFOERETRYGD), true),
        Triple(false, listOf(HAR_UFOERETRYGD, BEREGNER_AFP_PRIVAT), true),
        Triple(false, listOf(HAR_UFOERETRYGD), false),
        Triple(true, emptyList(), false),
    )) {
        should("filtrere AFP-forbehold i brevet med offentlig AFP=$offentligAfp og vilkår=$vilkaar") {
            val simulering = simulering().copy(
                afpOffentligLivsvarig = if (offentligAfp) {
                    LagreAfpOffentligLivsvarigSimulering(beloep = null, beskrivelse = "AFP fra vedtak")
                } else null,
                simuleringsinformasjon = LagreSimuleringsinformasjon(
                    gradertUttakInformasjon = null,
                    heltUttakInformasjon = LagreUttaksinformasjon(LagreAlder(67, 0), "2027-01-01", 100),
                    normertUttakInformasjon = null,
                    sivilstatus = null,
                    utenlandsperioder = null,
                    kull = Kull.KAP20,
                    normertPensjonsalderPlassering = null,
                    sanityVisningsvilkaar = vilkaar,
                    simulererEndringMedAfpPrivat = false,
                    visAfpIAarsoversikt = null,
                ),
            )
            val sakstype = if (offentligAfp) SakType.AVTALEFESTET_PENSJON_I_OFFENTLIG_SEKTOR else SakType.ALDERSPENSJON
            val forventetForbehold = if (vises) forbehold else ForbeholdInnhold(emptyList())
            val response = lagreSimuleringResponse()
            every { sakService.hentEllerOpprettSak(sakstype) } returns SAK_ID
            every { forbeholdClient.fetchForbeholdOgKortforbehold() } returns ForbeholdOgKortforbehold(forbehold, null)
            every { client.lagreSimulering(SAK_ID, simulering, forventetForbehold, null) } returns response

            service.lagreSimulering(simulering) shouldBe response
        }
    }
}) {
    companion object {
        private const val SAK_ID = 42L

        private fun simulering() = LagreSimulering(
            alderspensjonListe = listOf(LagreAlderspensjon(alderAar = 67, beloep = 250000, gjenlevendetillegg = null)),
            afpPrivat = null,
            afpOffentligLivsvarig = null,
            afpOffentligTidsbegrenset = null,
            vilkaarsproevingsresultat = LagreVilkaarsproevingsresultat(erInnvilget = true, alternativ = null),
            trygdetid = null,
            pensjonsgivendeInntektListe = null,
            aarligInntektOgPensjonListe = null,
            pensjonsopptjeningListe = null,
            simuleringsinformasjon = null,
            maanedligAlderspensjonForKnekkpunkter = null,
            enhetsId = "4817",
            serviceberegning = null,
        )

        private fun lagreSimuleringResponse() =
            LagreSimuleringResponse(brevId = "brev-123", sakId = "sak-456")
    }
}
