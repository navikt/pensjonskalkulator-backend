package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.api.dto

import com.fasterxml.jackson.annotation.JsonInclude
import jakarta.validation.constraints.NotNull
import no.nav.pensjon.kalkulator.general.Alder
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.FeilkodeFoer1963
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.YtelsestypeFoer1963
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.fra1963.api.dto.SimuleringsresultatStatusV2

@JsonInclude(JsonInclude.Include.NON_NULL)
data class OffentligTjenestepensjonSimuleringFoer1963ResultV1(
    // NB: Version mismatch w.r.t. endpoint URL
    @field:NotNull val simuleringsresultatStatus: SimuleringsresultatStatusV2 = SimuleringsresultatStatusV2.OK,
    @field:NotNull val muligeTpLeverandoerListe: List<String> = emptyList(),
    val simulertTjenestepensjon: SimulertTjenestepensjonFoer1963V1? = null,
    var serviceData: List<String>? = null,
    val feilkode: Feilkode? = null
)

data class SimulertTjenestepensjonFoer1963V1(
    @field:NotNull val tpLeverandoer: String,
    @field:NotNull val tpNummer: String,
    @field:NotNull val simuleringsresultat: SimuleringsresultatFoer1963V1
)

data class SimuleringsresultatFoer1963V1(
    @field:NotNull val utbetalingsperioder: List<UtbetalingsperiodeFoer1963V1>,
)

// Updated to same style as UtbetalingsperiodeV2 (fra1963) except maanedligUtbetaling not present
@JsonInclude(JsonInclude.Include.NON_NULL)
data class UtbetalingsperiodeFoer1963V1(
    @field:NotNull val startAlder: Alder,
    val sluttAlder: Alder?,
    @field:NotNull val aarligUtbetaling: Int,
    val grad: Int?,
    @field:NotNull val ytelsekode: YtelseskodeFoer1963,
    val mangelfullSimuleringkode: String?,
    val maanedligUtbetaling: Int?
)

enum class YtelseskodeFoer1963(
    private val internalValue: YtelsestypeFoer1963
) {
    AP(internalValue = YtelsestypeFoer1963.ALDERSPENSJON),
    AFP(internalValue = YtelsestypeFoer1963.AVTALEFESTET_PENSJON),
    SERALDER(internalValue = YtelsestypeFoer1963.SAERALDER);

    companion object {
        private val valuesByInternal = entries.associateBy { it.internalValue }

        // NB: Using ALDERSPENSJON as default
        fun externalValue(internalValue: YtelsestypeFoer1963): YtelseskodeFoer1963 =
            valuesByInternal[internalValue] ?: AP
    }
}

enum class Feilkode(private val internalValue: FeilkodeFoer1963) {
    TEKNISK_FEIL(internalValue = FeilkodeFoer1963.TEKNISK_FEIL),
    // KAN_IKKE_SIMULERES(internalValue = FeilkodeFoer1963.KAN_IKKE_SIMULERES), <-- to be included in new endpoint version
    BEREGNING_GIR_NULL_UTBETALING(internalValue = FeilkodeFoer1963.BEREGNING_GIR_NULL_UTBETALING),
    BRUKER_IKKE_MEDLEM_AV_TP_ORDNING(internalValue = FeilkodeFoer1963.BRUKER_IKKE_MEDLEM_AV_TP_ORDNING),
    TP_ORDNING_STOETTES_IKKE(internalValue = FeilkodeFoer1963.TP_ORDNING_STOETTES_IKKE),
    OPPFYLLER_IKKE_INNGANGSVILKAAR(internalValue = FeilkodeFoer1963.OPPFYLLER_IKKE_INNGANGSVILKAAR);

    companion object {
        private val valuesByInternal = entries.associateBy { it.internalValue }

        // NB: Using TEKNISK_FEIL as default
        fun externalValue(internalValue: FeilkodeFoer1963): Feilkode =
            valuesByInternal[internalValue] ?: TEKNISK_FEIL
    }
}