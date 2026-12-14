package it.unicam.hackhub.application.port;

import it.unicam.hackhub.domain.team.Team;

import java.math.BigDecimal;

/**
 * Porta verso il sistema di pagamento esterno che eroga il premio al team
 * vincitore.
 *
 * E' l'interfaccia "Target" del pattern Adapter: il livello applicativo la
 * usa con i concetti del dominio (team e premio) e non conosce l'API del
 * servizio esterno, che e' adattata in infrastructure da
 * SistemaPagamentoAdapter. Cambiare fornitore di pagamento significa
 * scrivere un nuovo adapter, senza toccare il service.
 */
public interface SistemaPagamento {

    /**
     * Eroga il premio al team indicato.
     *
     * @throws PagamentoNonRiuscitoException se il sistema esterno rifiuta il pagamento
     */
    void erogaPremio(Team team, BigDecimal premio);
}
