package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.client.simulator.acl

import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.OffentligTjenestepensjonSimuleringFoer1963Resultat
import java.time.LocalDate

data class SimulatorTjenestepensjonFoer1963Result(
    val simulertPensjonListe: List<SimulatorSimulertPensjon>? = emptyList(),
    val feilkode: String?, // SimulatorFeilkode.externalValue
    val relevanteTpOrdninger: List<String>? = emptyList()
) {
    fun internalValue(foedselsdato: LocalDate): OffentligTjenestepensjonSimuleringFoer1963Resultat {
        val internalFeilkode = feilkode?.let { SimulatorFeilkode.fromExternalValue(it) }

        return simulertPensjonListe?.firstOrNull()
            ?.internalValue(foedselsdato, internalFeilkode, relevanteTpOrdninger)
            ?: OffentligTjenestepensjonSimuleringFoer1963Resultat(
                feilkode = internalFeilkode,
                relevantTpOrdningListe = relevanteTpOrdninger
            )
    }
}