package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963

import no.nav.pensjon.kalkulator.ekskludering.EkskluderingFacade
import no.nav.pensjon.kalkulator.tech.security.ingress.PidGetter
import no.nav.pensjon.kalkulator.tjenestepensjon.client.tp.TpTjenestepensjonClient
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.client.TjenestepensjonSimuleringFoer1963Client
import no.nav.pensjon.kalkulator.vedtak.LoependeVedtakService
import org.springframework.stereotype.Service

@Service
class TjenestepensjonSimuleringFoer1963Service(
    private val pidGetter: PidGetter,
    private val simuleringskilde: TjenestepensjonSimuleringFoer1963Client,
    private val vedtakService: LoependeVedtakService,
    private val ekskluderingFacade: EkskluderingFacade,
    private val forholdskilde: TpTjenestepensjonClient
) {
    fun hentTjenestepensjonSimulering(
        spec: SimuleringOffentligTjenestepensjonFoer1963Spec
    ): OffentligTjenestepensjonSimuleringFoer1963Resultat =
        if (tjenestepensjonsordningStoettesIkke(spec))
            OffentligTjenestepensjonSimuleringFoer1963Resultat(
                feilkode = FeilkodeFoer1963.TP_ORDNING_STOETTES_IKKE,
                relevantTpOrdningListe = forholdskilde.tjenestepensjonsforhold(pid = pidGetter.pid()).tpOrdninger
            )
        else
            simuleringskilde.hentTjenestepensjonSimulering(spec = spec, pid = pidGetter.pid())

    private fun tjenestepensjonsordningStoettesIkke(spec: SimuleringOffentligTjenestepensjonFoer1963Spec): Boolean =
        erApoteker() || (gammelOrdningGjelder(spec) && harUfoeretrygdEllerTidsbegrensetOffentligAfp())

    private fun erApoteker(): Boolean =
        ekskluderingFacade.apotekerEkskludering().ekskludert

    private fun harUfoeretrygdEllerTidsbegrensetOffentligAfp(): Boolean =
        vedtakService.hentLoependeVedtak().let {
            it.ufoeretrygd != null || it.tidsbegrensetOffentligAfp != null
        }

    companion object {
        private const val TIDLIGSTE_FOEDSELSAAR_FOR_NY_ORDNING = 1963

        private fun gammelOrdningGjelder(spec: SimuleringOffentligTjenestepensjonFoer1963Spec): Boolean =
            spec.foedselsdato.year < TIDLIGSTE_FOEDSELSAAR_FOR_NY_ORDNING
    }
}