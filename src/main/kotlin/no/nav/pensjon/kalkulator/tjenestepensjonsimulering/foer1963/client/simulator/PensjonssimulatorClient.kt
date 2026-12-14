package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.client.simulator

import io.netty.handler.timeout.ReadTimeoutHandler
import no.nav.pensjon.kalkulator.common.client.ExternalServiceClient
import no.nav.pensjon.kalkulator.person.Pid
import no.nav.pensjon.kalkulator.tech.metric.MetricResult
import no.nav.pensjon.kalkulator.tech.security.egress.EgressAccess
import no.nav.pensjon.kalkulator.tech.security.egress.config.EgressService
import no.nav.pensjon.kalkulator.tech.trace.TraceAid
import no.nav.pensjon.kalkulator.tech.web.CustomHttpHeaders
import no.nav.pensjon.kalkulator.tech.web.EgressException
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.OffentligTjenestepensjonSimuleringFoer1963Resultat
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.SimuleringOffentligTjenestepensjonFoer1963Spec
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.client.TjenestepensjonSimuleringFoer1963Client
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.client.simulator.acl.SimulatorTjenestepensjonFoer1963Result
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.client.simulator.map.TpSimuleringFoer1963ClientMapper.toDto
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.http.client.reactive.ReactorClientHttpConnector
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientRequestException
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.reactive.function.client.bodyToMono
import reactor.netty.http.client.HttpClient

@Component
class PensjonssimulatorClient(
    @param:Value($$"${pensjonssimulator.url}") private val baseUrl: String,
    webClientBuilder: WebClient.Builder,
    private val traceAid: TraceAid,
    @Value($$"${web-client.retry-attempts}") retryAttempts: String
) : ExternalServiceClient(retryAttempts), TjenestepensjonSimuleringFoer1963Client {

    private val webClient = webClientBuilder.baseUrl(baseUrl)
        .clientConnector(
            ReactorClientHttpConnector(
                HttpClient
                    .create()
                    .doOnConnected { it.addHandlerLast(ReadTimeoutHandler(ON_CONNECTED_READ_TIMEOUT_SECONDS)) })
        ).build()

    override fun hentTjenestepensjonSimulering(
        spec: SimuleringOffentligTjenestepensjonFoer1963Spec,
        pid: Pid
    ): OffentligTjenestepensjonSimuleringFoer1963Resultat {
        val uri = "/$API_PATH"

        return try {
            webClient.post()
                .uri(uri)
                .bodyValue(toDto(spec, pid))
                .headers { setHeaders(it) }
                .retrieve()
                .bodyToMono<SimulatorTjenestepensjonFoer1963Result>()
                .retryWhen(retryBackoffSpec(uri))
                .block()
                ?.internalValue(spec.foedselsdato)
                .also { countCalls(MetricResult.OK) } ?: throw EgressException("No response body")
        } catch (e: WebClientRequestException) {
            throw EgressException("Failed calling $uri", e)
        } catch (e: WebClientResponseException) {
            throw EgressException(e.responseBodyAsString, e)
        }
    }

    private fun setHeaders(headers: HttpHeaders) {
        headers.setBearerAuth(EgressAccess.token(service).value)
        headers[CustomHttpHeaders.CALL_ID] = traceAid.callId()
    }

    override fun toString(e: EgressException, uri: String) = "Failed calling $uri"

    override fun service(): EgressService = service

    companion object {
        private const val API_PATH = "api/nav/v3/simuler-oftp/pre-2025"
        private const val ON_CONNECTED_READ_TIMEOUT_SECONDS = 45
        private val service = EgressService.PENSJONSSIMULATOR
    }
}