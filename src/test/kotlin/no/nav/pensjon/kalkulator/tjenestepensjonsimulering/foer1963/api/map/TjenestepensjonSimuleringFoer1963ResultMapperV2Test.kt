package no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.api.map

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import no.nav.pensjon.kalkulator.tjenestepensjonsimulering.foer1963.OffentligTjenestepensjonSimuleringFoer1963Resultat

class TjenestepensjonSimuleringFoer1963ResultMapperV2Test : ShouldSpec({

    context("toDtoV2") {
        context("listen over relevante tjenestepensjonsordninger er tom") {
            should("bruke ordningens navn som default i listen over mulige tjenestepensjonsleverandører") {
                TjenestepensjonSimuleringFoer1963ResultMapperV2.toDtoV2(
                    OffentligTjenestepensjonSimuleringFoer1963Resultat(
                        ordningNavn = "O",
                        relevantTpOrdningListe = emptyList()
                    )
                ).muligeTpLeverandoerListe.first() shouldBe "O"
            }
        }
    }
})