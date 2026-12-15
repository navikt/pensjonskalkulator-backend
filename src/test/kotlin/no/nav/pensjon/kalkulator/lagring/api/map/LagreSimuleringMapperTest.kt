package no.nav.pensjon.kalkulator.lagring.api.map

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import no.nav.pensjon.kalkulator.lagring.*
import no.nav.pensjon.kalkulator.lagring.api.dto.*

class LagreSimuleringMapperTest : ShouldSpec({

    should("map LagreSimuleringResponse to DTO") {
        LagreSimuleringMapperV1.toDto(
            LagreSimuleringResponse(
                brevId = "brev-123",
                sakId = "sak-456",
            ),
            "https://pensjon-skribenten-web-q2.intern.dev.nav.no"
        ) shouldBe LagreSimuleringResponseDtoV1(
            brevId = "brev-123",
            sakId = "sak-456",
            url = "https://pensjon-skribenten-web-q2.intern.dev.nav.no/saksnummer/sak-456/brev/brev-123",
        )
    }

    should("map all fields from DTO to domain object") {
        LagreSimuleringMapperV1.fromDto(
            LagreSimuleringSpecDtoV1(
                alderspensjonListe = listOf(
                    LagreAlderspensjonDto(alderAar = 67, beloep = 250000, gjenlevendetillegg = null)
                ),
                afpPrivat = LagreAfpPrivatSimuleringDto(
                    vedGradertUttak = null,
                    vedHeltUttak = LagrePrivatAfpDto(
                        alderAar = 62,
                        aarligBeloep = 30000,
                        kompensasjonstillegg = 1000,
                        kronetillegg = 2000,
                        livsvarig = 27000,
                        maanedligBeloep = 2500
                    ),
                    vedNormertPensjonsalder = null
                ),
                afpOffentligLivsvarig = LagreAfpOffentligLivsvarigSimuleringDto(
                    beloep = LagreLivsvarigOffentligAfpDto(alderAar = 65, aarligBeloep = 50000, maanedligBeloep = 4167),
                    beskrivelse = "Beløpet er hentet fra tjenestepensjonsordningen."
                ),
                afpOffentligTidsbegrenset = null,
                vilkaarsproevingsresultat = LagreVilkaarsproevingsresultatDto(
                    erInnvilget = true,
                    alternativ = LagreUttaksparametreDto(
                        gradertUttakAlder = LagreAlderDto(aar = 62, maaneder = 3),
                        uttaksgrad = 50,
                        heltUttakAlder = LagreAlderDto(aar = 67, maaneder = 0)
                    )
                ),
                trygdetid = LagreTrygdetidDto(antallAar = 40, erUtilstrekkelig = false),
                pensjonsgivendeInntektListe = listOf(
                    LagreAarligBeloepDto(aarstall = 2024, beloep = 600000)
                ),
                aarligInntektOgPensjonListe = null,
                pensjonsopptjeningListe = listOf(
                    LagrePensjonsopptjeningDto(
                        aarstall = 2024,
                        pensjonsgivendeInntekt = 600000,
                        pensjonspoeng = 5.2,
                        pensjonsbeholdning = 1000000,
                        merknad = "Omsorgspoeng",
                    )
                ),
                simuleringsinformasjon = LagreSimuleringsinformasjonDto(
                    gradertUttakInformasjon = null,
                    heltUttakInformasjon = LagreUttaksinformasjonDto(
                        alder = LagreAlderDto(aar = 67, maaneder = 0),
                        uttaksdato = "2030-01-01",
                        grad = 100
                    ),
                    normertUttakInformasjon = null,
                    sivilstatus = null,
                    utenlandsperioder = null,
                    kull = Kull.KAP20,
                    normertPensjonsalderPlassering = NormertPensjonsalderPlassering.ETTER_HELT,
                    forbeholdVisningsvilkaar = emptyList(),
                    simulererEndringMedAfpPrivat = false,
                    visAfpIAarsoversikt = true,
                ),
                maanedligAlderspensjonForKnekkpunkter = null,
                navEnhetId = null
            )
        ) shouldBe LagreSimulering(
            alderspensjonListe = listOf(
                LagreAlderspensjon(alderAar = 67, beloep = 250000, gjenlevendetillegg = null)
            ),
            afpPrivat = LagreAfpPrivatSimulering(
                vedGradertUttak = null,
                vedHeltUttak = LagreAfpPrivat(
                    alderAar = 62,
                    aarligBeloep = 30000,
                    kompensasjonstillegg = 1000,
                    kronetillegg = 2000,
                    livsvarig = 27000,
                    maanedligBeloep = 2500
                ),
                vedNormertPensjonsalder = null
            ),
            afpOffentligLivsvarig = LagreAfpOffentligLivsvarigSimulering(
                beloep = LagreLivsvarigOffentligAfp(alderAar = 65, aarligBeloep = 50000, maanedligBeloep = 4167),
                beskrivelse = "Beløpet er hentet fra tjenestepensjonsordningen."
            ),
            afpOffentligTidsbegrenset = null,
            vilkaarsproevingsresultat = LagreVilkaarsproevingsresultat(
                erInnvilget = true,
                alternativ = LagreUttaksparametre(
                    gradertUttakAlder = LagreAlder(aar = 62, maaneder = 3),
                    uttaksgrad = 50,
                    heltUttakAlder = LagreAlder(aar = 67, maaneder = 0)
                )
            ),
            trygdetid = LagreTrygdetid(antallAar = 40, erUtilstrekkelig = false),
            pensjonsgivendeInntektListe = listOf(
                LagreAarligBeloep(aarstall = 2024, beloep = 600000)
            ),
            aarligInntektOgPensjonListe = null,
            pensjonsopptjeningListe = listOf(
                LagrePensjonsopptjening(
                    aarstall = 2024,
                    pensjonsgivendeInntekt = 600000,
                    pensjonspoeng = 5.2,
                    pensjonsbeholdning = 1000000,
                    merknad = "Omsorgspoeng",
                )
            ),
            simuleringsinformasjon = LagreSimuleringsinformasjon(
                gradertUttakInformasjon = null,
                heltUttakInformasjon = LagreUttaksinformasjon(
                    alder = LagreAlder(aar = 67, maaneder = 0),
                    uttaksdato = "2030-01-01",
                    grad = 100
                ),
                normertUttakInformasjon = null,
                sivilstatus = null,
                utenlandsperioder = null,
                kull = Kull.KAP20,
                normertPensjonsalderPlassering = NormertPensjonsalderPlassering.ETTER_HELT,
                emptyList(),
                simulererEndringMedAfpPrivat = false,
                visAfpIAarsoversikt = true,
            ),
            maanedligAlderspensjonForKnekkpunkter = null,
            enhetsId = "4817",
            serviceberegning = null,
        )
    }

    should("map serviceberegning from DTO to domain object") {
        val mapped = LagreSimuleringMapperV1.fromDto(
            LagreSimuleringSpecDtoV1(
                alderspensjonListe = emptyList(),
                afpPrivat = null,
                afpOffentligLivsvarig = null,
                afpOffentligTidsbegrenset = null,
                vilkaarsproevingsresultat = LagreVilkaarsproevingsresultatDto(erInnvilget = false, alternativ = null),
                trygdetid = null,
                pensjonsgivendeInntektListe = null,
                aarligInntektOgPensjonListe = null,
                pensjonsopptjeningListe = null,
                simuleringsinformasjon = null,
                maanedligAlderspensjonForKnekkpunkter = null,
                navEnhetId = null,
                serviceberegning = LagreServiceberegningDto(
                    uttaksalder = LagreAlderDto(aar = 62, maaneder = 0),
                    uttaksdato = "2028-01-01",
                    forventetFremtidigInntekt = 500000,
                    afp = LagreTidsbegrensetOffentligAfpDto(
                        alderAar = 62,
                        totaltAfpBeloep = 100000,
                        tidligereArbeidsinntekt = 600000,
                        grunnbeloep = 124028,
                        sluttpoengtall = 4.2,
                        trygdetid = 40,
                        poengaarTom1991 = 10,
                        poengaarFom1992 = 20,
                        grunnpensjon = 40000,
                        tilleggspensjon = 50000,
                        afpTillegg = 10000,
                        saertillegg = 0,
                        afpGrad = 100,
                        erAvkortet = false,
                        fremtidigePensjonspoeng = 1.5,
                    ),
                ),
            )
        )

        mapped.serviceberegning shouldBe LagreServiceberegning(
            uttaksalder = LagreAlder(aar = 62, maaneder = 0),
            uttaksdato = "2028-01-01",
            forventetFremtidigInntekt = 500000,
            afp = LagreTidsbegrensetOffentligAfp(
                alderAar = 62,
                totaltAfpBeloep = 100000,
                tidligereArbeidsinntekt = 600000,
                grunnbeloep = 124028,
                sluttpoengtall = 4.2,
                trygdetid = 40,
                poengaarTom1991 = 10,
                poengaarFom1992 = 20,
                grunnpensjon = 40000,
                tilleggspensjon = 50000,
                afpTillegg = 10000,
                saertillegg = 0,
                afpGrad = 100,
                erAvkortet = false,
                fremtidigePensjonspoeng = 1.5,
            ),
        )
    }

    should("map with nullable fields as null") {
        LagreSimuleringMapperV1.fromDto(
            LagreSimuleringSpecDtoV1(
                alderspensjonListe = emptyList(),
                afpPrivat = null,
                afpOffentligLivsvarig = null,
                afpOffentligTidsbegrenset = null,
                vilkaarsproevingsresultat = LagreVilkaarsproevingsresultatDto(
                    erInnvilget = false,
                    alternativ = null
                ),
                trygdetid = null,
                pensjonsgivendeInntektListe = null,
                aarligInntektOgPensjonListe = null,
                pensjonsopptjeningListe = null,
                simuleringsinformasjon = null,
                maanedligAlderspensjonForKnekkpunkter = null,
                navEnhetId = null
            )
        ) shouldBe LagreSimulering(
            alderspensjonListe = emptyList(),
            afpPrivat = null,
            afpOffentligLivsvarig = null,
            afpOffentligTidsbegrenset = null,
            vilkaarsproevingsresultat = LagreVilkaarsproevingsresultat(
                erInnvilget = false,
                alternativ = null
            ),
            trygdetid = null,
            pensjonsgivendeInntektListe = null,
            aarligInntektOgPensjonListe = null,
            pensjonsopptjeningListe = null,
            simuleringsinformasjon = null,
            maanedligAlderspensjonForKnekkpunkter = null,
            enhetsId = "4817",
            serviceberegning = null
        )
    }
})
