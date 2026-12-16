package no.nav.pensjon.kalkulator.lagring

import no.nav.pensjon.kalkulator.lagring.client.LagreSimuleringClient
import no.nav.pensjon.kalkulator.lagring.client.sanity.ForbeholdClient
import no.nav.pensjon.kalkulator.sak.SakService
import no.nav.pensjon.kalkulator.sak.SakType
import org.springframework.stereotype.Service

@Service
class LagreSimuleringService(
    private val sakService: SakService,
    private val client: LagreSimuleringClient,
    private val forbeholdClient: ForbeholdClient
) {
    fun lagreSimulering(simulering: LagreSimulering): LagreSimuleringResponse {
        val harOffentligAfp = simulering.afpOffentligLivsvarig != null || simulering.afpOffentligTidsbegrenset != null
        val sakstype = if (harOffentligAfp || simulering.serviceberegning != null) SakType.AVTALEFESTET_PENSJON_I_OFFENTLIG_SEKTOR
        else SakType.ALDERSPENSJON

        val sakId = sakService.hentEllerOpprettSak(sakstype)
        val forbeholdOgKortforbehold = forbeholdClient.fetchForbeholdOgKortforbehold()
        val forbehold = forbeholdOgKortforbehold.forbehold
        val kortforbehold = forbeholdOgKortforbehold.kortforbehold
        val visningsvilkaar = buildSet {
            addAll(simulering.simuleringsinformasjon?.sanityVisningsvilkaar.orEmpty())
            if (harOffentligAfp) add(SanityVisningsvilkaar.BEREGNER_AFP_OFFENTLIG)
        }
        val filteredForbehold = forbehold?.seksjoner?.filter { it.erSynligMed(visningsvilkaar) }

        return client.lagreSimulering(sakId, simulering, ForbeholdInnhold(filteredForbehold ?: emptyList()), kortforbehold)
    }
}
