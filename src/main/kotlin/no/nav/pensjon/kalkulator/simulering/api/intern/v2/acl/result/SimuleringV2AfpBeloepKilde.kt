package no.nav.pensjon.kalkulator.simulering.api.intern.v2.acl.result

import no.nav.pensjon.kalkulator.simulering.AfpBeloepKilde

enum class SimuleringV2AfpBeloepKilde {
    VEDTAK,
    TP_ORDNING,
    NAV_ESTIMERT;

    companion object {
        fun transferable(source: AfpBeloepKilde): SimuleringV2AfpBeloepKilde =
            when (source) {
                AfpBeloepKilde.VEDTAK -> VEDTAK
                AfpBeloepKilde.TP_ORDNING -> TP_ORDNING
                AfpBeloepKilde.PENSJONSSIMULATOR -> NAV_ESTIMERT
            }
    }
}
