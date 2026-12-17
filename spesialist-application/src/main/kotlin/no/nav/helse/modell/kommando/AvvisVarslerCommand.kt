package no.nav.helse.modell.kommando

import no.nav.helse.db.SessionContext
import no.nav.helse.modell.melding.VarselEndret
import no.nav.helse.spesialist.application.Outbox
import no.nav.helse.spesialist.domain.Behandling
import no.nav.helse.spesialist.domain.Identitetsnummer
import no.nav.helse.spesialist.domain.VedtaksperiodeId

internal class AvvisVarslerCommand(
    private val identitetsnummer: Identitetsnummer,
    private val vedtaksperiodeId: VedtaksperiodeId,
    private val behandling: Behandling?,
) : Command {
    override fun execute(
        commandContext: CommandContext,
        sessionContext: SessionContext,
        outbox: Outbox,
    ): Boolean {
        if (behandling == null) return true
        val avvisteVarsler =
            sessionContext.varselRepository
                .finnVarslerFor(behandling.id)
                .filter { it.kanAvvises() }
                .onEach { varsel ->
                    val forrigeStatus = varsel.status
                    varsel.avvis()
                    val varseldefinisjon =
                        sessionContext.varseldefinisjonRepository.finnGjeldendeForOrNull(varsel.kode)
                            ?: error("Varsel mangler varseldefinisjon")
                    outbox.leggTil(
                        identitetsnummer = identitetsnummer,
                        hendelse =
                            VarselEndret(
                                vedtaksperiodeId = vedtaksperiodeId.value,
                                behandlingIdForBehandlingSomBleGodkjent =
                                    checkNotNull(varsel.spleisBehandlingId) { "Varsel mangler spleisBehandlingId" }.value,
                                varselId = varsel.id.value,
                                varseltittel = varseldefinisjon.tittel,
                                varselkode = varsel.kode,
                                forrigeStatus = forrigeStatus.name,
                                gjeldendeStatus = varsel.status.name,
                            ),
                        årsak = "varsel avvist",
                    )
                }
        sessionContext.varselRepository.lagre(avvisteVarsler)
        return true
    }
}
