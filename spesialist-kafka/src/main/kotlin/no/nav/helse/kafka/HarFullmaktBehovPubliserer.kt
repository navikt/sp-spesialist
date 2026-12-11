package no.nav.helse.kafka

import no.nav.helse.MeldingPubliserer
import no.nav.helse.bootstrap.EnvironmentToggles
import no.nav.helse.kafka.messagebuilders.behovName
import no.nav.helse.kafka.messagebuilders.somJsonMessage
import no.nav.helse.modell.melding.Behov
import no.nav.helse.spesialist.application.logg.loggInfo
import java.util.UUID

class HarFullmaktBehovPubliserer(
    private val publiserer: MeldingPubliserer,
) : MeldingPubliserer by publiserer {
    override fun publiser(
        hendelseId: UUID,
        commandContextId: UUID,
        fødselsnummer: String,
        behov: List<Behov>,
        sti: List<Int>,
    ) {
        val packet = behov.somJsonMessage(commandContextId, fødselsnummer, hendelseId, sti, brukHarFullmaktBehov = true).toJson()
        val behovNames = behov.map { it.behovName(brukHarFullmaktBehov = true) }
        loggInfo("Publiserer behov for $behovNames", "json" to packet)
        publiserer.publiser(fødselsnummer = fødselsnummer, packet = packet, årsak = "behov for $behovNames")
    }
}

fun MeldingPubliserer.medBehovnavnFraToggles(environmentToggles: EnvironmentToggles): MeldingPubliserer = if (environmentToggles.brukHarFullmaktBehov) HarFullmaktBehovPubliserer(this) else this
