package it.unicam.hackhub.infrastructure.pagamento;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Simula l'API di un servizio di pagamento di terze parti.
 *
 * E' l'"Adaptee" del pattern Adapter: ha un'interfaccia propria, diversa da
 * quella che serve all'applicazione (lavora con identificativi e segnala
 * l'esito con un booleano invece che con un'eccezione), e non puo' essere
 * modificata. Per questo non dipende da nessuna classe del progetto.
 *
 * Il pagamento e' simulato: viene rifiutato solo se i dati non sono validi.
 */
public class ServizioPagamentoEsterno {

    private static final Logger LOG = LoggerFactory.getLogger(ServizioPagamentoEsterno.class);

    /**
     * Esegue un bonifico verso il beneficiario indicato.
     *
     * @return true se il pagamento e' andato a buon fine, false altrimenti
     */
    public boolean eseguiPagamento(UUID idBeneficiario, BigDecimal importo) {
        if (idBeneficiario == null || importo == null || importo.signum() <= 0) {
            return false;
        }
        LOG.info("Pagamento simulato: {} euro a {}", importo, idBeneficiario);
        return true;
    }
}
