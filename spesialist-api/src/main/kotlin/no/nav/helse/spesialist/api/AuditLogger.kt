package no.nav.helse.spesialist.api

import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.Metrics
import no.nav.helse.spesialist.application.logg.teamLogs
import no.nav.helse.spesialist.domain.Identitetsnummer
import no.nav.helse.spesialist.domain.Saksbehandler
import no.nav.sykepenger.libs.logging.Oppslagslogger

internal object AuditLogger {
    private val oppslagslogger = Oppslagslogger(deviceProduct = "Spesialist", name = "personoppslag")

    private val teller: Counter =
        Counter
            .builder("auditlog_total")
            .description("Teller antall auditlogginnslag")
            .register(Metrics.globalRegistry)

    fun loggOk(
        saksbehandler: Saksbehandler,
        identitetsnummer: Identitetsnummer,
    ) {
        logg(saksbehandler, identitetsnummer.value)
    }

    fun loggManglendeTilgang(
        saksbehandler: Saksbehandler,
        identitetsnummer: Identitetsnummer,
    ) {
        logg(saksbehandler, identitetsnummer.value, "flexString1" to "Deny", severity = Oppslagslogger.Severity.WARN)
    }

    private fun logg(
        saksbehandler: Saksbehandler,
        duid: String,
        vararg ekstra: Pair<String, String>,
        severity: Oppslagslogger.Severity = Oppslagslogger.Severity.INFO,
    ) {
        teller.increment()
        val linje =
            oppslagslogger.logg(
                eventClassId = "audit:access",
                suid = saksbehandler.ident.value,
                duid = duid,
                *ekstra,
                severity = severity,
            )
        teamLogs.debug("audit-logget: $linje")
    }
}
