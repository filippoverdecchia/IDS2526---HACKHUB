package it.unicam.hackhub.infrastructure.pagamento;

import it.unicam.hackhub.application.port.PagamentoNonRiuscitoException;
import it.unicam.hackhub.application.port.SistemaPagamento;
import it.unicam.hackhub.domain.team.Team;

import java.math.BigDecimal;

/**
 * "Adapter" del pattern Adapter (variante a oggetti, per composizione).
 *
 * Implementa la porta SistemaPagamento usata dal livello applicativo e
 * traduce ogni richiesta nell'API del servizio esterno:
 * - dal team ricava l'identificativo del beneficiario;
 * - trasforma l'esito booleano in un'eccezione, come si aspetta il service.
 */
public class SistemaPagamentoAdapter implements SistemaPagamento {

    private final ServizioPagamentoEsterno servizioEsterno;

    public SistemaPagamentoAdapter(ServizioPagamentoEsterno servizioEsterno) {
        this.servizioEsterno = servizioEsterno;
    }

    @Override
    public void erogaPremio(Team team, BigDecimal premio) {
        boolean eseguito = servizioEsterno.eseguiPagamento(team.getId(), premio);
        if (!eseguito) {
            throw new PagamentoNonRiuscitoException(
                    "Il sistema di pagamento non ha erogato il premio al team " + team.getNome());
        }
    }
}
