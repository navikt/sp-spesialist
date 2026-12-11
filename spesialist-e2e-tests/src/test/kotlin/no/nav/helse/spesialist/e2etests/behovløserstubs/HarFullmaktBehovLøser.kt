package no.nav.helse.spesialist.e2etests.behovløserstubs

import tools.jackson.databind.JsonNode

class HarFullmaktBehovLøser : AbstractBehovLøser("HarFullmakt") {
    var harFullmakt: Boolean = false

    override fun løsning(behovJson: JsonNode) = mapOf("harFullmakt" to harFullmakt)
}
