package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.client.simulator.acl

import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.FeilkodeFoer1963
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.OffentligTjenestepensjonSimuleringFoer1963Resultat
import java.time.LocalDate

data class SimulatorSimulertPensjon(
    val tpnr: String?,
    val navnOrdning: String?,
    val inkluderteOrdninger: List<String>?,
    val leverandorUrl: String?,
    val utbetalingsperioder: List<SimulatorUtbetalingsperiode> = emptyList()
) {
    fun internalValue(
        foedselsdato: LocalDate,
        feilkode: FeilkodeFoer1963?,
        relevanteTpOrdninger: List<String>?
    ) = OffentligTjenestepensjonSimuleringFoer1963Resultat(
        tpNummer = tpnr,
        ordningNavn = navnOrdning,
        utbetalingsperiodeListe = utbetalingsperioder.map { it.internalValue(foedselsdato) },
        feilkode,
        relevantTpOrdningListe = relevanteTpOrdninger
    )
}