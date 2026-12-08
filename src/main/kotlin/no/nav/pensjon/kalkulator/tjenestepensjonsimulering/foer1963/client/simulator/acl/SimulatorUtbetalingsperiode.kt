package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.client.simulator.acl

import no.nav.pensjon.kalkulator.general.Alder
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.UtbetalingsperiodeResultat
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId

data class SimulatorUtbetalingsperiode(
    val datoFom: Long,
    val datoTom: Long?, // Date as milliseconds since epoch
    val grad: Int?,
    val arligUtbetaling: Double?,
    val ytelsekode: String?, // SimulatorYtelsestype.externalValue
    val mangelfullSimuleringkode: String?
) {
    fun internalValue(foedselsdato: LocalDate): UtbetalingsperiodeResultat {
        val datoFom = datoFom.let(::epochMillisToLocalDate)
        val alderFom = Alder.from(foedselsdato, datoFom)

        return UtbetalingsperiodeResultat(
            alderFom = alderFom,
            alderTom = datoTom?.let(::epochMillisToLocalDate)?.let {
                alderFom.plussMaaneder(Period.between(datoFom, it).toTotalMonths().toInt())
            },
            grad = grad,
            aarligUtbetaling = arligUtbetaling,
            ytelsestype = SimulatorYtelsestype.fromExternalValue(ytelsekode),
            mangelfullSimuleringkode = mangelfullSimuleringkode
        )
    }

    private fun epochMillisToLocalDate(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(ZoneId.of("Europe/Oslo")).toLocalDate()
}