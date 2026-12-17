package no.nav.helse.spesialist.application.kommando

import io.mockk.mockk
import no.nav.helse.db.MeldingDao.Meldingtype.VEDTAKSPERIODE_FORKASTET
import no.nav.helse.mediator.Kommandofabrikk
import no.nav.helse.mediator.Kommandostarter
import no.nav.helse.modell.kommando.CommandContext
import no.nav.helse.modell.melding.VarselEndret
import no.nav.helse.modell.vedtaksperiode.VedtaksperiodeForkastet
import no.nav.helse.modell.vedtaksperiode.VedtaksperiodeForkastetCommand
import no.nav.helse.spesialist.domain.Opptegnelse
import no.nav.helse.spesialist.domain.Varsel
import no.nav.helse.spesialist.domain.Vedtaksperiode
import no.nav.helse.spesialist.domain.testfixtures.lagBehandling
import no.nav.helse.spesialist.domain.testfixtures.lagOppgave
import no.nav.helse.spesialist.domain.testfixtures.lagVarseldefinisjon
import no.nav.helse.spesialist.domain.testfixtures.lagVedtaksperiode
import no.nav.helse.spesialist.domain.testfixtures.testdata.lagPerson
import java.util.UUID.randomUUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

internal class VedtaksperiodeForkastetCommandTest : ApplicationTest() {
    @Test
    fun `avbryter kommandokjede for godkjenningsbehov når perioden forkastes`() {
        // given
        val commandContextIdForGodkjenningsbehov = randomUUID()
        val person = lagPerson().also(sessionContext.personRepository::lagre)
        val vedtaksperiode =
            lagVedtaksperiode(identitetsnummer = person.id).also(sessionContext.vedtaksperiodeRepository::lagre)
        val behandling = lagBehandling(vedtaksperiodeId = vedtaksperiode.id)

        // when
        val contextForVedtaksperiodeForkastet = CommandContext(randomUUID())
        val hendelseId = randomUUID()
        sessionContext.meldingDao.lagre(hendelseId, "{}", VEDTAKSPERIODE_FORKASTET, vedtaksperiode.id.value)
        sessionContext.commandContextDao.opprett(hendelseId, commandContextIdForGodkjenningsbehov)
        val kommandoFerdig =
            VedtaksperiodeForkastetCommand(
                identitetsnummer = person.id,
                vedtaksperiodeId = vedtaksperiode.id,
                spleisBehandlingId = behandling.spleisBehandlingId!!,
                gjeldendeBehandling = behandling,
            ).execute(contextForVedtaksperiodeForkastet, sessionContext, outbox)

        // then
        assertTrue(kommandoFerdig)
        assertEquals(
            mapOf(commandContextIdForGodkjenningsbehov to hendelseId),
            sessionContext.commandContextDao.avbrutteKommandokjeder,
        )
    }

    @Test
    fun `lager opptegnelse når en vedtaksperiode forkastes`() {
        // given
        val commandContextIdForGodkjenningsbehov = randomUUID()
        val person = lagPerson().also(sessionContext.personRepository::lagre)
        val vedtaksperiode =
            lagVedtaksperiode(identitetsnummer = person.id).also(sessionContext.vedtaksperiodeRepository::lagre)
        val behandling = lagBehandling(vedtaksperiodeId = vedtaksperiode.id)

        // when
        val hendelseId = randomUUID()
        sessionContext.meldingDao.lagre(hendelseId, "{}", VEDTAKSPERIODE_FORKASTET, vedtaksperiode.id.value)
        sessionContext.commandContextDao.opprett(hendelseId, commandContextIdForGodkjenningsbehov)
        val kommandoFerdig =
            VedtaksperiodeForkastetCommand(
                identitetsnummer = person.id,
                vedtaksperiodeId = vedtaksperiode.id,
                spleisBehandlingId = behandling.spleisBehandlingId!!,
                gjeldendeBehandling = behandling,
            ).execute(CommandContext(randomUUID()), sessionContext, outbox)

        // then
        assertTrue(kommandoFerdig)
        assertEquals(
            Opptegnelse.Type.PERSONDATA_OPPDATERT,
            sessionContext.opptegnelseRepository
                .alle()
                .single()
                .type,
        )
    }

    @Test
    fun `sletter også oppgave når perioden forkastes`() {
        // given
        val commandContextIdForGodkjenningsbehov = randomUUID()
        val person = lagPerson().also(sessionContext.personRepository::lagre)
        val vedtaksperiode =
            lagVedtaksperiode(identitetsnummer = person.id).also(sessionContext.vedtaksperiodeRepository::lagre)
        val behandling = lagBehandling(vedtaksperiodeId = vedtaksperiode.id)
        val oppgave =
            lagOppgave(
                vedtaksperiodeId = vedtaksperiode.id,
                behandlingId = behandling.spleisBehandlingId!!,
                godkjenningsbehovId = randomUUID(),
            )
        sessionContext.oppgaveRepository.lagre(oppgave)

        // when
        val contextForVedtaksperiodeForkastet = CommandContext(randomUUID())
        val hendelseId = randomUUID()
        sessionContext.meldingDao.lagre(hendelseId, "{}", VEDTAKSPERIODE_FORKASTET, vedtaksperiode.id.value)
        sessionContext.commandContextDao.opprett(hendelseId, commandContextIdForGodkjenningsbehov)
        val kommandoFerdig =
            VedtaksperiodeForkastetCommand(
                identitetsnummer = person.id,
                vedtaksperiodeId = vedtaksperiode.id,
                spleisBehandlingId = behandling.spleisBehandlingId!!,
                gjeldendeBehandling = behandling,
            ).execute(contextForVedtaksperiodeForkastet, sessionContext, outbox)

        // then
        assertTrue(kommandoFerdig)
        assertEquals(
            mapOf(commandContextIdForGodkjenningsbehov to hendelseId),
            sessionContext.commandContextDao.avbrutteKommandokjeder,
        )
    }

    @Test
    fun `sletter ikke oppgave for en annen vedtaksperiode`() {
        // given
        val person = lagPerson().also(sessionContext.personRepository::lagre)
        val vedtaksperiode =
            lagVedtaksperiode(identitetsnummer = person.id).also(sessionContext.vedtaksperiodeRepository::lagre)
        val behandling = lagBehandling(vedtaksperiodeId = vedtaksperiode.id)
        val oppgave =
            lagOppgave(
                vedtaksperiodeId = vedtaksperiode.id,
                behandlingId = behandling.spleisBehandlingId!!,
                godkjenningsbehovId = randomUUID(),
            )
        sessionContext.oppgaveRepository.lagre(oppgave)

        // when
        val contextForVedtaksperiodeForkastet = CommandContext(randomUUID())
        val hendelseId = randomUUID()
        val vedtaksperiodeIdForkastetVedtaksperiode = randomUUID()
        sessionContext.meldingDao.lagre(hendelseId, "{}", VEDTAKSPERIODE_FORKASTET, vedtaksperiodeIdForkastetVedtaksperiode)
        sessionContext.commandContextDao.opprett(hendelseId, randomUUID())
        val kommandoFerdig =
            VedtaksperiodeForkastetCommand(
                identitetsnummer = person.id,
                vedtaksperiodeId = vedtaksperiode.id,
                spleisBehandlingId = behandling.spleisBehandlingId!!,
                gjeldendeBehandling = behandling,
            ).execute(contextForVedtaksperiodeForkastet, sessionContext, outbox)

        // then
        assertTrue(kommandoFerdig)
        assertEquals(emptyMap(), sessionContext.commandContextDao.avbrutteKommandokjeder)
        assertEquals(vedtaksperiode.id, sessionContext.oppgaveRepository.finnOrNull(behandling.spleisBehandlingId!!)?.vedtaksperiodeId)
    }

    @Test
    fun `avviser aktive og vurderte varsler når perioden forkastes`() {
        // given
        sessionContext.varseldefinisjonRepository.lagre(lagVarseldefinisjon(kode = "RV_IV_10"))
        sessionContext.varseldefinisjonRepository.lagre(lagVarseldefinisjon(kode = "RV_IV_2"))
        behandling1.nyttVarsel("RV_IV_10", Varsel.Status.AKTIV)
        behandling1.nyttVarsel("RV_IV_2", Varsel.Status.VURDERT)

        // when
        forkast(vedtaksperiode1)

        // then
        behandling1.assertHarVarsel("RV_IV_10", Varsel.Status.AVVIST)
        behandling1.assertHarVarsel("RV_IV_2", Varsel.Status.AVVIST)
    }

    @Test
    fun `avviser ikke varsler som er inaktive, godkjente eller avviklet`() {
        // given
        behandling1.nyttVarsel("RV_IV_10", Varsel.Status.INAKTIV)
        behandling1.nyttVarsel("RV_IV_2", Varsel.Status.GODKJENT)
        behandling1.nyttVarsel("RV_SØ_3", Varsel.Status.AVVIKLET)

        // when
        forkast(vedtaksperiode1)

        // then
        behandling1.assertHarVarsel("RV_IV_10", Varsel.Status.INAKTIV)
        behandling1.assertHarVarsel("RV_IV_2", Varsel.Status.GODKJENT)
        behandling1.assertHarVarsel("RV_SØ_3", Varsel.Status.AVVIKLET)
        assertIkkeUtgåendeHendelse<VarselEndret>()
    }

    @Test
    fun `avviser ikke varsler på en annen vedtaksperiode`() {
        // given
        sessionContext.varseldefinisjonRepository.lagre(lagVarseldefinisjon(kode = "RV_IV_10"))
        behandling2.nyttVarsel("RV_IV_10", Varsel.Status.AKTIV)

        // when
        forkast(vedtaksperiode1)

        // then
        behandling2.assertHarVarsel("RV_IV_10", Varsel.Status.AKTIV)
    }

    @Test
    fun `sender varsel_endret for hvert varsel som blir avvist`() {
        // given
        sessionContext.varseldefinisjonRepository.lagre(lagVarseldefinisjon(kode = "RV_IV_10", tittel = "Inntektsmelding er ikke mottatt"))
        behandling1.nyttVarsel("RV_IV_10", Varsel.Status.VURDERT)

        // when
        forkast(vedtaksperiode1)

        // then
        assertUtgåendeHendelse<VarselEndret> {
            assertEquals(vedtaksperiode1.id.value, it.vedtaksperiodeId)
            assertEquals(checkNotNull(behandling1.spleisBehandlingId).value, it.behandlingIdForBehandlingSomBleGodkjent)
            assertEquals("RV_IV_10", it.varselkode)
            assertEquals("Inntektsmelding er ikke mottatt", it.varseltittel)
            assertEquals("VURDERT", it.forrigeStatus)
            assertEquals("AVVIST", it.gjeldendeStatus)
        }
    }

    @Test
    fun `stopper hvis varselet som skal avvises mangler varseldefinisjon`() {
        // given
        behandling1.nyttVarsel("RV_IV_10", Varsel.Status.AKTIV)

        // when
        val feil = assertFailsWith<IllegalStateException> { forkast(vedtaksperiode1) }

        // then
        assertEquals("Varsel mangler varseldefinisjon", feil.message)
    }

    @Test
    fun `stopper hvis varselet som skal avvises mangler spleisBehandlingId`() {
        // given
        sessionContext.varseldefinisjonRepository.lagre(lagVarseldefinisjon(kode = "RV_IV_10"))
        val behandlingUtenSpleisId =
            lagBehandling(spleisBehandlingId = null, vedtaksperiodeId = vedtaksperiode1.id)
                .also(sessionContext.behandlingRepository::lagre)
        behandlingUtenSpleisId.nyttVarsel("RV_IV_10", Varsel.Status.AKTIV)

        // when
        val feil = assertFailsWith<IllegalStateException> { forkast(vedtaksperiode1) }

        // then
        assertEquals("Varsel mangler spleisBehandlingId", feil.message)
    }

    private fun forkast(vedtaksperiode: Vedtaksperiode) {
        val kommandostarter: Kommandostarter = { lagKommando ->
            val kommandoFerdig =
                mockk<Kommandofabrikk>()
                    .lagKommando()
                    ?.execute(CommandContext(randomUUID()), sessionContext, outbox)
            assertEquals(true, kommandoFerdig)
        }
        VedtaksperiodeForkastet(
            id = randomUUID(),
            vedtaksperiodeId = vedtaksperiode.id.value,
            spleisBehandlingId = null,
            fødselsnummer = vedtaksperiode.identitetsnummer.value,
            json = "{}",
        ).behandle(kommandostarter, sessionContext)
    }
}
