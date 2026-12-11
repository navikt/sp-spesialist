package no.nav.helse.kafka

import com.github.navikt.tbd_libs.rapids_and_rivers.JsonMessage
import com.github.navikt.tbd_libs.rapids_and_rivers.River
import com.github.navikt.tbd_libs.rapids_and_rivers.asLocalDateTime
import com.github.navikt.tbd_libs.rapids_and_rivers_api.MessageContext
import com.github.navikt.tbd_libs.rapids_and_rivers_api.MessageMetadata
import io.micrometer.core.instrument.MeterRegistry
import no.nav.helse.mediator.Løsningsmottaker
import no.nav.helse.mediator.asUUID
import no.nav.helse.mediator.meldinger.løsninger.Fullmaktløsning
import no.nav.helse.spesialist.application.logg.loggInfo

class HarFullmaktLøsningRiver(
    private val løsningsmottaker: Løsningsmottaker,
) : SpesialistRiver {
    override fun preconditions(): River.PacketValidation =
        River.PacketValidation {
            it.requireValue("@event_name", "behov")
            it.requireValue("@final", true)
            it.requireAll("@behov", listOf("HarFullmakt"))
            it.requireKey("fødselsnummer", "contextId", "hendelseId")
        }

    override fun validations() =
        River.PacketValidation {
            it.requireKey("@id")
            it.require("@opprettet") { node -> node.asLocalDateTime() }
            it.require("@løsning.HarFullmakt.harFullmakt") { node -> require(node.isBoolean) }
            it.requireKey("sti")
        }

    override fun onPacket(
        packet: JsonMessage,
        context: MessageContext,
        metadata: MessageMetadata,
        meterRegistry: MeterRegistry,
    ) {
        loggInfo("Mottok løsning på HarFullmakt-behov")
        løsningsmottaker.løsning(
            hendelseId = packet["hendelseId"].asUUID(),
            contextId = packet["contextId"].asUUID(),
            behovId = packet["@id"].asUUID(),
            løsning = Fullmaktløsning(harFullmakt = packet["@løsning.HarFullmakt.harFullmakt"].asBoolean()),
            kontekstbasertPubliserer = MessageContextMeldingPubliserer(context = context),
            sti = packet["sti"].toList().map { it.asInt() },
        )
    }
}
