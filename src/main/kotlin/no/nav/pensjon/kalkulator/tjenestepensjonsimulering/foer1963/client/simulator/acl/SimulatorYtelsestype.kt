package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.client.simulator.acl

import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.YtelsestypeFoer1963

enum class SimulatorYtelsestype(
    private val externalValue: String,
    private val internalValue: YtelsestypeFoer1963
) {
    ALDERSPENSJON(
        externalValue = "AP",
        internalValue = YtelsestypeFoer1963.ALDERSPENSJON
    ),
    AVTALEFESTET_PENSJON(
        externalValue = "AFP",
        internalValue = YtelsestypeFoer1963.AVTALEFESTET_PENSJON
    ),
    SAERALDER(
        externalValue = "SERALDER",
        internalValue = YtelsestypeFoer1963.SAERALDER
    ),
    UNKNOWN(
        externalValue = "UNKNOWN",
        internalValue = YtelsestypeFoer1963.UNKNOWN
    );

    companion object {
        private val valuesByExternal = entries.associateBy { it.externalValue }

        fun fromExternalValue(externalValue: String?): YtelsestypeFoer1963 =
            externalValue?.let { valuesByExternal[it] }?.internalValue ?: YtelsestypeFoer1963.UNKNOWN
    }
}