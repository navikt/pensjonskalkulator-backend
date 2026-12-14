package no.nav.pensjon.kalkulator.simulering

data class SimulertAfpOffentlig(
    val alder: Int,
    val beloep: Int,
    val maanedligBeloep: Int,
    val kilde: AfpBeloepKilde = AfpBeloepKilde.PENSJONSSIMULATOR
)

enum class AfpBeloepKilde {
    VEDTAK,
    TP_ORDNING,
    PENSJONSSIMULATOR
}
