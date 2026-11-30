package no.nav.pensjon.kalkulator.lagring.api.dto

import jakarta.validation.constraints.NotNull
import no.nav.pensjon.kalkulator.lagring.Kull
import no.nav.pensjon.kalkulator.lagring.NormertPensjonsalderPlassering
import no.nav.pensjon.kalkulator.lagring.SanityVisningsvilkaar
import java.time.LocalDate

data class LagreSimuleringSpecDtoV1(
    @field:NotNull val alderspensjonListe: List<LagreAlderspensjonDto>,
    val afpPrivat: LagreAfpPrivatSimuleringDto?,
    val afpOffentligLivsvarig: LagreAfpOffentligLivsvarigSimuleringDto?,
    val afpOffentligTidsbegrenset: LagreTidsbegrensetOffentligAfpDto?,
    @field:NotNull val vilkaarsproevingsresultat: LagreVilkaarsproevingsresultatDto,
    val trygdetid: LagreTrygdetidDto?,
    val pensjonsgivendeInntektListe: List<LagreAarligBeloepDto>?,
    val aarligInntektOgPensjonListe: List<LagreAarligInntektOgPensjonDto>?,
    val pensjonsopptjeningListe: List<LagrePensjonsopptjeningDto>?,
    val simuleringsinformasjon: LagreSimuleringsinformasjonDto?,
    val maanedligAlderspensjonForKnekkpunkter: LagreMaanedligAlderspensjonForKnekkpunkterDto?,
    val navEnhetId: String?,
    val serviceberegning: LagreServiceberegningDto? = null,
)

data class LagreAlderspensjonDto(
    @field:NotNull val alderAar: Int,
    @field:NotNull val beloep: Int,
    val gjenlevendetillegg: Int?
)

data class LagreAfpPrivatSimuleringDto(
    val vedGradertUttak: LagrePrivatAfpDto?,
    @field:NotNull val vedHeltUttak: LagrePrivatAfpDto,
    val vedNormertPensjonsalder: LagrePrivatAfpDto?,
)

data class LagreAfpOffentligLivsvarigSimuleringDto(
    val vedGradertUttak: LagreLivsvarigOffentligAfpDto? = null,
    val vedHeltUttak: LagreLivsvarigOffentligAfpDto? = null,
    val beskrivelse: String? = null,
)

data class LagreLivsvarigOffentligAfpDto(
    @field:NotNull val alderAar: Int,
    @field:NotNull val aarligBeloep: Int,
    @field:NotNull val maanedligBeloep: Int
)

data class LagreTidsbegrensetOffentligAfpDto(
    val alderAar: Int?,
    val totaltAfpBeloep: Int?,
    val tidligereArbeidsinntekt: Int?,
    val grunnbeloep: Int?,
    val sluttpoengtall: Double?,
    val trygdetid: Int?,
    val poengaarTom1991: Int?,
    val poengaarFom1992: Int?,
    val grunnpensjon: Int?,
    val tilleggspensjon: Int?,
    val afpTillegg: Int?,
    val saertillegg: Int?,
    val afpGrad: Int?,
    val erAvkortet: Boolean?,
    val fremtidigePensjonspoeng: Double? = null
)

data class LagreServiceberegningDto(
    @field:NotNull val uttaksalder: LagreAlderDto,
    @field:NotNull val uttaksdato: String,
    val forventetFremtidigInntekt: Int?,
    val afp: LagreTidsbegrensetOffentligAfpDto?,
)

data class LagrePrivatAfpDto(
    @field:NotNull val alderAar: Int,
    @field:NotNull val aarligBeloep: Int,
    @field:NotNull val kompensasjonstillegg: Int,
    val kronetillegg: Int?,
    @field:NotNull val livsvarig: Int,
    @field:NotNull val maanedligBeloep: Int
)

data class LagreVilkaarsproevingsresultatDto(
    @field:NotNull val erInnvilget: Boolean,
    val alternativ: LagreUttaksparametreDto?
)

data class LagreTrygdetidDto(
    @field:NotNull val antallAar: Int,
    @field:NotNull val erUtilstrekkelig: Boolean
)

data class LagreAarligBeloepDto(
    @field:NotNull val aarstall: Int,
    @field:NotNull val beloep: Int
)

data class LagrePensjonsopptjeningDto(
    @field:NotNull val aarstall: Int,
    val pensjonsgivendeInntekt: Int?,
    val pensjonspoeng: Double?,
    val pensjonsbeholdning: Int?,
    val merknad: String?,
)

data class LagreUttaksparametreDto(
    val gradertUttakAlder: LagreAlderDto?,
    val uttaksgrad: Int?,
    @field:NotNull val heltUttakAlder: LagreAlderDto
)

data class LagreAlderDto(
    @field:NotNull val aar: Int,
    @field:NotNull val maaneder: Int
)

data class LagreSimuleringsinformasjonDto(
    val gradertUttakInformasjon: LagreUttaksinformasjonDto?,
    @field:NotNull val heltUttakInformasjon: LagreUttaksinformasjonDto,
    val normertUttakInformasjon: LagreUttaksinformasjonDto?,
    val sivilstatus: String?,
    val utenlandsperioder: List<LagreUtenlandsperiodeDto>?,
    val kull: Kull,
    val normertPensjonsalderPlassering: NormertPensjonsalderPlassering?,
    val forbeholdVisningsvilkaar: List<ForbeholdVisningsvilkaar>,
    @field:NotNull val simulererEndringMedAfpPrivat: Boolean,
)

data class LagreUttaksinformasjonDto(
    @field:NotNull val alder: LagreAlderDto,
    @field:NotNull val uttaksdato: String,
    @field:NotNull val grad: Int
)

data class LagreUtenlandsperiodeDto(
    @field:NotNull val fom: LocalDate,
    val tom: LocalDate?,
    @field:NotNull val landkode: String,
    val arbeidetUtenlands: Boolean?
)

data class LagreMaanedligAlderspensjonForKnekkpunkterDto(
    val vedGradertUttak: LagreMaanedligAlderspensjonDto?,
    @field:NotNull val vedHeltUttak: LagreMaanedligAlderspensjonDto,
    val vedNormertPensjonsalder: LagreMaanedligAlderspensjonDto?
)

data class LagreMaanedligAlderspensjonDto(
    @field:NotNull val beloep: Int,
    val inntektspensjonBeloep: Int?,
    val delingstall: Double?,
    val pensjonsbeholdningFoerUttakBeloep: Int?,
    val pensjonsbeholdningEtterUttakBeloep: Int?,
    val sluttpoengtall: Double?,
    val poengaarTom1991: Int?,
    val poengaarFom1992: Int?,
    val forholdstall: Double?,
    val grunnpensjonBeloep: Int?,
    val tilleggspensjonBeloep: Int?,
    val pensjonstillegg: Int?,
    val skjermingstillegg: Int?,
    val minstenivaatilleggIndividuelt: Int? = null,
    val kapittel19AndelTeller: Int?,
    val kapittel19Trygdetid: Int?,
    val basispensjonBeloep: Int?,
    val restpensjonBeloep: Int?,
    val gjenlevendetillegg: Int?,
    val minstePensjonsnivaaSats: Double?,
    val minstePensjonsnivaaBeloep: Int?,
    val kapittel20AndelTeller: Int?,
    val kapittel20Trygdetid: Int?,
    val garantipensjonBeloep: Int?,
    val garantipensjonSats: Int?,
    val garantitilleggBeloep: Int?,
    val grunnbeloep: Int?
)

data class LagreAarligInntektOgPensjonDto(
    @field:NotNull val alderLabel: String,
    @field:NotNull val alderspensjon: Int,
    @field:NotNull val avtalefestetPensjon: Int,
    @field:NotNull val pensjonsgivendeInntekt: Int,
)

enum class ForbeholdVisningsvilkaar(val internalValue: SanityVisningsvilkaar) {
    BEREGNER_GAMMEL_AFP(SanityVisningsvilkaar.BEREGNER_GAMMEL_AFP),
    BEREGNER_AFP_GENERELT(SanityVisningsvilkaar.BEREGNER_AFP_GENERELT),
    BEREGNER_AFP_PRIVAT(SanityVisningsvilkaar.BEREGNER_AFP_PRIVAT),
    BEREGNER_MED_GJENLEVENDERETT(SanityVisningsvilkaar.BEREGNER_MED_GJENLEVENDERETT),
    HAR_UFOERETRYGD(SanityVisningsvilkaar.HAR_UFOERETRYGD),
    HAR_UTENLANDSOPPHOLD(SanityVisningsvilkaar.HAR_UTENLANDSOPPHOLD),
    HAR_VEDTAK_UTENLANDSOPPHOLD(SanityVisningsvilkaar.HAR_VEDTAK_UTENLANDSOPPHOLD),
    HAR_GJENLEVENDE_ELLER_OMSTILLINGSSTOENAD(SanityVisningsvilkaar.HAR_GJENLEVENDE_ELLER_OMSTILLINGSSTOENAD);
}
