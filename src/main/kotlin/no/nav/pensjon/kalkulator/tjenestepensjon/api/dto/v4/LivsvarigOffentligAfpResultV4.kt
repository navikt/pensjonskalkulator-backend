package no.nav.pensjon.kalkulator.tjenestepensjon.api.dto.v4

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING
import io.swagger.v3.oas.annotations.media.Schema
import no.nav.pensjon.kalkulator.tjenestepensjon.AfpStatus
import java.time.LocalDate

data class LivsvarigOffentligAfpResultV4(
    val afpInnvilget: Boolean?,
    val maanedligBeloepListe: List<MaanedligBeloepV4>,
    @param:JsonFormat(shape = STRING, pattern = "yyyy-MM-dd")
    val virkningFom: LocalDate?,
    val sistBenyttetGrunnbeloep: Int?,
    val tpNummer: String?,
    val tpOrdningNavn: String?,
    @field:Schema(description = "Status for livsvarig offentlig AFP. UKJENT når statusdata mangler.")
    val afpStatus: AfpStatus
)

data class MaanedligBeloepV4(
    @param:JsonFormat(shape = STRING, pattern = "yyyy-MM-dd") val virkningFom: LocalDate?,
    val beloep: Int?,
)
