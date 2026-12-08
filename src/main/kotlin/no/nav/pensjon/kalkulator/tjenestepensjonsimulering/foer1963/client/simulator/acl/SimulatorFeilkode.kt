package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.client.simulator.acl

import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.FeilkodeFoer1963

enum class SimulatorFeilkode(
    private val externalValue: String,
    private val internalValue: FeilkodeFoer1963
) {
    TEKNISK_FEIL(
        externalValue = "TEKNISK_FEIL",
        internalValue = FeilkodeFoer1963.TEKNISK_FEIL
    ),
    KAN_IKKE_SIMULERES(
        externalValue = "KAN_IKKE_SIMULERES",
        internalValue = FeilkodeFoer1963.KAN_IKKE_SIMULERES
    ),
    BEREGNING_GIR_NULL_UTBETALING(
        externalValue = "BEREGNING_GIR_NULL_UTBETALING",
        internalValue = FeilkodeFoer1963.BEREGNING_GIR_NULL_UTBETALING
    ),
    BRUKER_IKKE_MEDLEM_AV_TP_ORDNING(
        externalValue = "BRUKER_IKKE_MEDLEM_AV_TP_ORDNING",
        internalValue = FeilkodeFoer1963.BRUKER_IKKE_MEDLEM_AV_TP_ORDNING
    ),
    TP_ORDNING_STOETTES_IKKE(
        externalValue = "TP_ORDNING_STOETTES_IKKE",
        internalValue = FeilkodeFoer1963.TP_ORDNING_STOETTES_IKKE
    ),
    OPPFYLLER_IKKE_INNGANGSVILKAAR(
        externalValue = "OPPFYLLER_IKKE_INNGANGSVILKAAR",
        internalValue = FeilkodeFoer1963.OPPFYLLER_IKKE_INNGANGSVILKAAR
    );

    companion object {
        private val valuesByExternal = entries.associateBy { it.externalValue }

        fun fromExternalValue(externalValue: String): FeilkodeFoer1963 =
            valuesByExternal[externalValue]?.internalValue ?: FeilkodeFoer1963.TEKNISK_FEIL
    }
}