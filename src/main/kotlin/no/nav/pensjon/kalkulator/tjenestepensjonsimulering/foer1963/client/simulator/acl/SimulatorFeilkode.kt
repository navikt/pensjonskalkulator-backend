package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.client.simulator.acl

import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.Feilkode

enum class SimulatorFeilkode(
    private val externalValue: String,
    private val internalValue: Feilkode
) {
    TEKNISK_FEIL(
        externalValue = "TEKNISK_FEIL",
        internalValue = Feilkode.TEKNISK_FEIL
    ),
    KAN_IKKE_SIMULERES(
        externalValue = "KAN_IKKE_SIMULERES",
        internalValue = Feilkode.KAN_IKKE_SIMULERES
    ),
    BEREGNING_GIR_NULL_UTBETALING(
        externalValue = "BEREGNING_GIR_NULL_UTBETALING",
        internalValue = Feilkode.BEREGNING_GIR_NULL_UTBETALING
    ),
    BRUKER_IKKE_MEDLEM_AV_TP_ORDNING(
        externalValue = "BRUKER_IKKE_MEDLEM_AV_TP_ORDNING",
        internalValue = Feilkode.BRUKER_IKKE_MEDLEM_AV_TP_ORDNING
    ),
    TP_ORDNING_STOETTES_IKKE(
        externalValue = "TP_ORDNING_STOETTES_IKKE",
        internalValue = Feilkode.TP_ORDNING_STOETTES_IKKE
    ),
    OPPFYLLER_IKKE_INNGANGSVILKAAR(
        externalValue = "OPPFYLLER_IKKE_INNGANGSVILKAAR",
        internalValue = Feilkode.OPPFYLLER_IKKE_INNGANGSVILKAAR
    );

    companion object {
        private val valuesByExternal = entries.associateBy { it.externalValue }

        fun fromExternalValue(externalValue: String): Feilkode =
            valuesByExternal[externalValue]?.internalValue ?: Feilkode.TEKNISK_FEIL
    }
}