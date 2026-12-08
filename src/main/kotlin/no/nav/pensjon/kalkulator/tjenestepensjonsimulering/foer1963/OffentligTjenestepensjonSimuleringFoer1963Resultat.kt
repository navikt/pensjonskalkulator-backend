package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963

import no.nav.pensjon.kalkulator.general.Alder

data class OffentligTjenestepensjonSimuleringFoer1963Resultat(
    val tpNummer: String? = null,
    val ordningNavn: String? = null,
    val utbetalingsperiodeListe: List<UtbetalingsperiodeResultat> = emptyList(),
    val feilkode: FeilkodeFoer1963? = null,
    val relevantTpOrdningListe: List<String>? = emptyList()
)

data class UtbetalingsperiodeResultat(
    val alderFom: Alder,
    val alderTom: Alder? = null,
    val grad: Int? = null,
    val aarligUtbetaling: Double? = null,
    val ytelsestype: YtelsestypeFoer1963,
    val mangelfullSimuleringkode: String? = null
)

enum class YtelsestypeFoer1963{
    ALDERSPENSJON, // Alderspensjon (tjenestepensjon)
    AVTALEFESTET_PENSJON,
    SAERALDER, // Alderspensjon med særaldersgrense
    UNKNOWN
}

enum class FeilkodeFoer1963 {
    TEKNISK_FEIL,
    KAN_IKKE_SIMULERES,
    BEREGNING_GIR_NULL_UTBETALING,
    BRUKER_IKKE_MEDLEM_AV_TP_ORDNING,
    TP_ORDNING_STOETTES_IKKE,
    OPPFYLLER_IKKE_INNGANGSVILKAAR
}