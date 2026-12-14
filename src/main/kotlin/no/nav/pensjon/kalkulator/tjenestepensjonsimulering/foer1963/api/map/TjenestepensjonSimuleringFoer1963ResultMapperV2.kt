package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.api.map

import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.FeilkodeFoer1963
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.OffentligTjenestepensjonSimuleringFoer1963Resultat
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.UtbetalingsperiodeResultat
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.api.dto.*
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.fra1963.api.dto.SimuleringsresultatStatusV2 // NB: cross-service
import kotlin.math.floor

object TjenestepensjonSimuleringFoer1963ResultMapperV2 {

    fun toDtoV2(resultat: OffentligTjenestepensjonSimuleringFoer1963Resultat): OffentligTjenestepensjonSimuleringFoer1963ResultV1 {
        val utbetalingsperioder = resultat.utbetalingsperiodeListe.map(::utbetalingsperiode)

        val tjenestepensjon =
            if (resultat.tpNummer != null && resultat.ordningNavn != null)
                SimulertTjenestepensjonFoer1963V1(
                    tpLeverandoer = resultat.ordningNavn,
                    tpNummer = resultat.tpNummer,
                    simuleringsresultat = SimuleringsresultatFoer1963V1(utbetalingsperioder)
                )
            else null

        return OffentligTjenestepensjonSimuleringFoer1963ResultV1(
            simuleringsresultatStatus = resultat.feilkode?.let {
                when (it) {
                    FeilkodeFoer1963.BRUKER_IKKE_MEDLEM_AV_TP_ORDNING -> SimuleringsresultatStatusV2.BRUKER_ER_IKKE_MEDLEM_AV_TP_ORDNING
                    FeilkodeFoer1963.TP_ORDNING_STOETTES_IKKE -> SimuleringsresultatStatusV2.TP_ORDNING_STOETTES_IKKE
                    FeilkodeFoer1963.KAN_IKKE_SIMULERES -> SimuleringsresultatStatusV2.TEKNISK_FEIL
                    FeilkodeFoer1963.TEKNISK_FEIL -> SimuleringsresultatStatusV2.TEKNISK_FEIL
                    else -> SimuleringsresultatStatusV2.OK
                }
            } ?: SimuleringsresultatStatusV2.OK,
            muligeTpLeverandoerListe = resultat.relevantTpOrdningListe?.takeIf { it.isNotEmpty() } ?: listOfNotNull(resultat.ordningNavn),
            simulertTjenestepensjon = tjenestepensjon,
            serviceData = null,
            feilkode = resultat.feilkode?.let(Feilkode::externalValue)
        )
    }

    private fun utbetalingsperiode(utbetaling: UtbetalingsperiodeResultat) =
        UtbetalingsperiodeFoer1963V1(
            startAlder = utbetaling.alderFom,
            sluttAlder = utbetaling.alderTom,
            aarligUtbetaling = utbetaling.aarligUtbetaling?.let { floor(it).toInt() } ?: 0,
            grad = utbetaling.grad,
            ytelsekode = YtelseskodeFoer1963.externalValue(internalValue = utbetaling.ytelsestype),
            mangelfullSimuleringkode = utbetaling.mangelfullSimuleringkode,
            maanedligUtbetaling = utbetaling.aarligUtbetaling?.let { floor(it / 12).toInt() }
        )
}