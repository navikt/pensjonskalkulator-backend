package no.nav.pensjon.kalkulator.lagring.client.skribenten.map

import no.nav.pensjon.kalkulator.lagring.*
import no.nav.pensjon.kalkulator.lagring.api.dto.BrevResponseDtoV1
import no.nav.pensjon.kalkulator.lagring.client.skribenten.dto.*

object OpprettBrevDtoV1Mapper {

    fun toDto(source: LagreSimulering, saksId: Long, forbehold: ForbeholdInnhold?, kortforbehold: Kortforbehold?): OpprettBrevRequestDtoV1<StatiskFagsystemBrevdata> {
        source.serviceberegning?.afp?.let { afp ->
            return opprettBrevRequest(
                source = source,
                saksId = saksId,
                brevkode = "SERVICEBEREGNING_SIMULERINGSBREV",
                statiskFagsystemBrevdata = ServiceberegningBrevDtoV1(
                    uttaksalder = mapToAlderDto(source.serviceberegning.uttaksalder),
                    uttaksdato = source.serviceberegning.uttaksdato,
                    forventetFremtidigInntekt = source.serviceberegning.forventetFremtidigInntekt,
                    afp = mapToTidsbegrensetOffentligAfpDto(afp),
                ),
                saksbehandlerValg = SaksbehandlerValgDtoV1(ingenYtelser = true),
            )
        }

        return opprettBrevRequest(
            source = source,
            saksId = saksId,
            brevkode = "PENSJONSKALKULATOR_AP_SIMULERING",
            statiskFagsystemBrevdata = SimuleringBrevDtoV1(
                simulering = SimuleringBrevV1(
                    alderspensjonListe = source.alderspensjonListe.map { AlderspensjonBrevDtoV1(it.alderAar, it.beloep, it.gjenlevendetillegg) },
                    maanedligAlderspensjonForKnekkpunkter = source.maanedligAlderspensjonForKnekkpunkter?.let(::mapToKnekkpunkterDto),
                    afpPrivat = source.afpPrivat?.let(::mapToAfpPrivatSimuleringDto),
                    afpOffentligLivsvarig = source.afpOffentligLivsvarig?.let(::mapToAfpOffentligLivsvarigSimuleringDto),
                    afpOffentligTidsbegrenset = source.afpOffentligTidsbegrenset?.let(::mapToTidsbegrensetOffentligAfpDto),
                ),
                simuleringsinformasjon = source.simuleringsinformasjon?.let(::mapToSimuleringsinformasjonDto),
                vilkaarsproevingsresultat = source.vilkaarsproevingsresultat?.let(::mapToVilkaarsproevingsresultatDto),
                trygdetid = source.trygdetid?.let(::mapToTrygdetidDto),
                pensjonsgivendeInntektListe = source.pensjonsgivendeInntektListe?.map(::mapToPensjonsgivendeInntektDto),
                aarligInntektOgPensjonListe = source.aarligInntektOgPensjonListe?.map(::mapToAarligInntektOgPensjonDto),
                pensjonsopptjeningListe = source.pensjonsopptjeningListe?.map(::mapToPensjonsopptjeningDto),
                forbehold = forbehold?.let(::mapToForbeholdDto),
                kortforbehold = kortforbehold?.let(::mapToKortforbeholdDto),
            ),
        )
    }

    private fun <T : StatiskFagsystemBrevdata> opprettBrevRequest(
        source: LagreSimulering,
        saksId: Long,
        brevkode: String,
        statiskFagsystemBrevdata: T,
        saksbehandlerValg: SaksbehandlerValgDtoV1? = null,
    ) = OpprettBrevRequestDtoV1(
        saksId = saksId,
        brevkode = brevkode,
        spraak = "NB",
        avsenderEnhetsId = source.enhetsId,
        reserverForRedigering = false,
        statiskFagsystemBrevdata = statiskFagsystemBrevdata,
        saksbehandlerValg = saksbehandlerValg,
    )

    fun fromDto(source: BrevResponseDtoV1) = LagreSimuleringResponse(
        brevId = source.brevId.toString(),
        sakId = source.sakId.toString(),
    )

    private fun mapToAfpPrivatSimuleringDto(source: LagreAfpPrivatSimulering) =
        AfpPrivatSimuleringBrevDtoV1(
            vedGradertUttak = source.vedGradertUttak?.let(::mapToPrivatAfpDto),
            vedHeltUttak = mapToPrivatAfpDto(source.vedHeltUttak),
            vedNormertPensjonsalder = source.vedNormertPensjonsalder?.let(::mapToPrivatAfpDto),
        )

    private fun mapToAfpOffentligLivsvarigSimuleringDto(source: LagreAfpOffentligLivsvarigSimulering) =
        AfpOffentligLivsvarigSimuleringBrevDtoV1(
            vedGradertUttak = source.vedGradertUttak?.let(::mapToLivsvarigOffentligAfpDto),
            vedHeltUttak = source.vedHeltUttak?.let(::mapToLivsvarigOffentligAfpDto),
            beskrivelse = source.beskrivelse,
        )

    private fun mapToLivsvarigOffentligAfpDto(source: LagreLivsvarigOffentligAfp) =
        LivsvarigOffentligAfpBrevDtoV1(
            alderAar = source.alderAar,
            aarligBeloep = source.aarligBeloep,
            maanedligBeloep = source.maanedligBeloep
        )

    private fun mapToTidsbegrensetOffentligAfpDto(source: LagreTidsbegrensetOffentligAfp) =
        TidsbegrensetOffentligAfpBrevDtoV1(
            alderAar = source.alderAar,
            totaltAfpBeloep = source.totaltAfpBeloep,
            tidligereArbeidsinntekt = source.tidligereArbeidsinntekt,
            grunnbeloep = source.grunnbeloep,
            sluttpoengtall = source.sluttpoengtall,
            trygdetid = source.trygdetid,
            poengaarTom1991 = source.poengaarTom1991,
            poengaarFom1992 = source.poengaarFom1992,
            grunnpensjon = source.grunnpensjon,
            tilleggspensjon = source.tilleggspensjon,
            afpTillegg = source.afpTillegg,
            saertillegg = source.saertillegg,
            afpGrad = source.afpGrad,
            erAvkortet = source.erAvkortet,
            fremtidigePensjonspoeng = source.fremtidigePensjonspoeng
        )

    private fun mapToPrivatAfpDto(source: LagreAfpPrivat) = AfpPrivatBrevDtoV1(
        alderAar = source.alderAar,
        aarligBeloep = source.aarligBeloep,
        kompensasjonstillegg = source.kompensasjonstillegg,
        kronetillegg = source.kronetillegg,
        livsvarig = source.livsvarig,
        maanedligBeloep = source.maanedligBeloep
    )

    private fun mapToPensjonsgivendeInntektDto(source: LagreAarligBeloep) = AarligBeloepBrevDtoV1(
        aarstall = source.aarstall,
        beloep = source.beloep
    )

    private fun mapToAarligInntektOgPensjonDto(source: LagreAarligInntektOgPensjon) = AarligInntektOgPensjonBrevDtoV1(
        alderLabel = source.alderLabel,
        alderspensjon = source.alderspensjon,
        avtalefestetPensjon = source.avtalefestetPensjon,
        pensjonsgivendeInntekt = source.pensjonsgivendeInntekt
    )

    private fun mapToPensjonsopptjeningDto(source: LagrePensjonsopptjening) = PensjonsopptjeningBrevDtoV1(
        aarstall = source.aarstall,
        pensjonsgivendeInntekt = source.pensjonsgivendeInntekt,
        pensjonspoeng = source.pensjonspoeng,
        pensjonsbeholdning = source.pensjonsbeholdning,
        merknad = source.merknad,
    )

    private fun mapToTrygdetidDto(source: LagreTrygdetid) = TrygdetidBrevDtoV1(
        antallAar = source.antallAar,
        erUtilstrekkelig = source.erUtilstrekkelig
    )

    private fun mapToVilkaarsproevingsresultatDto(source: LagreVilkaarsproevingsresultat) =
        VilkaarsproevingsresultatBrevDtoV1(
            erInnvilget = source.erInnvilget,
            alternativ = source.alternativ?.let(::mapToAlternativDto)
        )

    private fun mapToAlternativDto(source: LagreUttaksparametre) = AlternativUttaksparametreBrevDtoV1(
        gradertUttakAlder = source.gradertUttakAlder?.let(::mapToAlderDto),
        uttaksgrad = source.uttaksgrad,
        heltUttakAlder = mapToAlderDto(source.heltUttakAlder)
    )

    private fun mapToAlderDto(source: LagreAlder) = AlderBrevDtoV1(
        aar = source.aar,
        maaneder = source.maaneder
    )

    private fun mapToSimuleringsinformasjonDto(source: LagreSimuleringsinformasjon) =
        SimuleringsinformasjonBrevDtoV1(
            gradertUttakInformasjon = source.gradertUttakInformasjon?.let(::mapToUttaksinformasjonDto),
            heltUttakInformasjon = mapToUttaksinformasjonDto(source.heltUttakInformasjon),
            normertUttakInformasjon = source.normertUttakInformasjon?.let(::mapToUttaksinformasjonDto),
            sivilstatus = source.sivilstatus,
            utenlandsperioder = source.utenlandsperioder?.map(::mapToUtenlandsperiodeDto),
            kull = source.kull.name,
            normertPensjonsalderPlassering = source.normertPensjonsalderPlassering?.name,
            simulererEndringMedAfpPrivat = source.simulererEndringMedAfpPrivat
        )

    private fun mapToUttaksinformasjonDto(source: LagreUttaksinformasjon) =
        UttaksinformasjonBrevDtoV1(
            alder = mapToAlderDto(source.alder),
            uttaksdato = source.uttaksdato,
            grad = source.grad
        )

    private fun mapToUtenlandsperiodeDto(source: LagreUtenlandsperiode) =
        UtenlandsperiodeBrevDtoV1(
            fom = source.fom,
            tom = source.tom,
            landkode = source.landkode,
            arbeidetUtenlands = source.arbeidetUtenlands
        )

    private fun mapToKnekkpunkterDto(source: LagreMaanedligAlderspensjonForKnekkpunkter) =
        MaanedligAlderspensjonForKnekkpunkterBrevDtoV1(
            vedGradertUttak = source.vedGradertUttak?.let(::mapToMaanedligAlderspensjonDto),
            vedHeltUttak = mapToMaanedligAlderspensjonDto(source.vedHeltUttak),
            vedNormertPensjonsalder = source.vedNormertPensjonsalder?.let(::mapToMaanedligAlderspensjonDto)
        )

    private fun mapToMaanedligAlderspensjonDto(source: LagreMaanedligAlderspensjon) =
        MaanedligAlderspensjonBrevDtoV1(
            beloep = source.beloep,
            inntektspensjonBeloep = source.inntektspensjonBeloep,
            delingstall = source.delingstall,
            pensjonsbeholdningFoerUttakBeloep = source.pensjonsbeholdningFoerUttakBeloep,
            pensjonsbeholdningEtterUttakBeloep = source.pensjonsbeholdningEtterUttakBeloep,
            sluttpoengtall = source.sluttpoengtall,
            poengaarTom1991 = source.poengaarTom1991,
            poengaarFom1992 = source.poengaarFom1992,
            forholdstall = source.forholdstall,
            grunnpensjonBeloep = source.grunnpensjonBeloep,
            tilleggspensjonBeloep = source.tilleggspensjonBeloep,
            pensjonstillegg = source.pensjonstillegg,
            skjermingstillegg = source.skjermingstillegg,
            minstenivaatilleggIndividuelt = source.minstenivaatilleggIndividuelt,
            kapittel19AndelTeller = source.kapittel19AndelTeller,
            kapittel19Trygdetid = source.kapittel19Trygdetid,
            basispensjonBeloep = source.basispensjonBeloep,
            restpensjonBeloep = source.restpensjonBeloep,
            gjenlevendetillegg = source.gjenlevendetillegg,
            minstePensjonsnivaaSats = source.minstePensjonsnivaaSats,
            minstePensjonsnivaaBeloep = source.minstePensjonsnivaaBeloep,
            kapittel20AndelTeller = source.kapittel20AndelTeller,
            kapittel20Trygdetid = source.kapittel20Trygdetid,
            garantipensjonBeloep = source.garantipensjonBeloep,
            garantipensjonSats = source.garantipensjonSats,
            garantitilleggBeloep = source.garantitilleggBeloep,
            grunnbeloep = source.grunnbeloep
        )

    private fun mapToForbeholdDto(source: ForbeholdInnhold) =
        ForbeholdBrevDtoV1(
            seksjoner = source.seksjoner.map { seksjon ->
                ForbeholdSeksjonBrevDtoV1(
                    tittel = seksjon.tittel,
                    avsnitt = seksjon.avsnitt.map { avsnitt ->
                        ForbeholdAvsnittBrevDtoV1(
                            tekst = avsnitt.tekst,
                            punktliste = avsnitt.punktliste
                        )
                    }
                )
            }
        )

    private fun mapToKortforbeholdDto(source: Kortforbehold) =
        KortforbeholdBrevDtoV1(
            avsnitt = source.avsnitt.map { avsnitt ->
                ForbeholdAvsnittBrevDtoV1(
                    tekst = avsnitt.tekst,
                    punktliste = avsnitt.punktliste
                )
            }
        )
}
