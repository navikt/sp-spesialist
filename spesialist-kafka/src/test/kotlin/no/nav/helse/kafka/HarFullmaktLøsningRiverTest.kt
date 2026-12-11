package no.nav.helse.kafka

import com.github.navikt.tbd_libs.rapids_and_rivers.test_support.TestRapid
import no.nav.helse.MeldingPubliserer
import no.nav.helse.mediator.Løsningsmottaker
import no.nav.helse.mediator.meldinger.løsninger.Fullmaktløsning
import no.nav.helse.spesialist.domain.testfixtures.testdata.lagFødselsnummer
import no.nav.helse.spesialist.kafka.medRivers
import no.nav.helse.spesialist.kafka.testfixtures.Testmeldingfabrikk
import org.junit.jupiter.api.Test
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class HarFullmaktLøsningRiverTest {
    private data class MottattLøsning(
        val hendelseId: UUID,
        val contextId: UUID,
        val behovId: UUID,
        val løsning: Any,
        val sti: List<Int>,
    )

    private val mottatteLøsninger = mutableListOf<MottattLøsning>()
    private val løsningsmottaker =
        object : Løsningsmottaker {
            override fun løsning(
                hendelseId: UUID,
                contextId: UUID,
                behovId: UUID,
                løsning: Any,
                sti: List<Int>,
                kontekstbasertPubliserer: MeldingPubliserer,
            ) {
                mottatteLøsninger.add(MottattLøsning(hendelseId, contextId, behovId, løsning, sti))
            }
        }
    private val testRapid = TestRapid().medRivers(HarFullmaktLøsningRiver(løsningsmottaker))
    private val fødselsnummer = lagFødselsnummer()

    @Test
    fun `lager Fullmaktløsning med fullmakt`() {
        testRapid.sendTestMessage(Testmeldingfabrikk.lagHarFullmaktløsning(fødselsnummer, harFullmakt = true))

        assertTrue(assertIs<Fullmaktløsning>(mottatteLøsninger.single().løsning).harFullmakt)
    }

    @Test
    fun `lager Fullmaktløsning uten fullmakt`() {
        testRapid.sendTestMessage(Testmeldingfabrikk.lagHarFullmaktløsning(fødselsnummer, harFullmakt = false))

        assertFalse(assertIs<Fullmaktløsning>(mottatteLøsninger.single().løsning).harFullmakt)
    }

    @Test
    fun `sender med id-ene og stien fra løsningen`() {
        val id = UUID.randomUUID()
        val hendelseId = UUID.randomUUID()
        val contextId = UUID.randomUUID()

        testRapid.sendTestMessage(
            Testmeldingfabrikk.lagHarFullmaktløsning(
                fødselsnummer = fødselsnummer,
                harFullmakt = true,
                id = id,
                hendelseId = hendelseId,
                contextId = contextId,
                sti = listOf(1, 2),
            ),
        )

        val mottatt = mottatteLøsninger.single()
        assertEquals(id, mottatt.behovId)
        assertEquals(hendelseId, mottatt.hendelseId)
        assertEquals(contextId, mottatt.contextId)
        assertEquals(listOf(1, 2), mottatt.sti)
    }

    @Test
    fun `tar ikke imot løsning på Fullmakt-behovet`() {
        testRapid.sendTestMessage(Testmeldingfabrikk.lagFullmaktløsningUtenFullmakter(fødselsnummer))

        assertTrue(mottatteLøsninger.isEmpty())
    }
}
