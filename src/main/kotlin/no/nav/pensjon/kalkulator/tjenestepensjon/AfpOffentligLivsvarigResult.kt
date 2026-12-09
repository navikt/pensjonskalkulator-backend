package no.nav.pensjon.kalkulator.tjenestepensjon

import java.time.LocalDate

data class AfpOffentligLivsvarigResult(
    val afpInnvilget: Boolean?,
    val afpStatus: AfpStatus = AfpStatus.UKJENT,
    val virkningFom: LocalDate?,
    val maanedligBeloepListe: List<MaanedligBeloep>,
    val sistBenyttetGrunnbeloep: Int?,
    val tpNummer: String? = null,
    val tpOrdningNavn: String? = null,
)

enum class AfpStatus {
    INNVILGET,
    SOEKT,
    AVSLAG,
    IKKE_SOEKT,
    UKJENT
}

data class MaanedligBeloep(
    val fom: LocalDate,
    val beloep: Int,
)
