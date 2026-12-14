package it.unicam.hackhub.infrastructure.pagamento;

import it.unicam.hackhub.application.port.PagamentoNonRiuscitoException;
import it.unicam.hackhub.domain.staff.Utente;
import it.unicam.hackhub.domain.team.Team;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica che l'adapter traduca correttamente le richieste verso il
 * servizio di pagamento esterno e il suo esito.
 */
@DisplayName("Adapter del sistema di pagamento")
class SistemaPagamentoAdapterTest {

    private Team team;

    @BeforeEach
    void prepara() {
        team = new Team("I Byte Perduti",
                new Utente("luca@studenti.unicam.it", "password", "Luca Neri"));
    }

    @Test
    @DisplayName("passa al servizio esterno l'identificativo del team e l'importo")
    void traduceLaRichiesta() {
        UUID[] beneficiario = new UUID[1];
        BigDecimal[] importo = new BigDecimal[1];
        ServizioPagamentoEsterno servizio = new ServizioPagamentoEsterno() {
            @Override
            public boolean eseguiPagamento(UUID idBeneficiario, BigDecimal valore) {
                beneficiario[0] = idBeneficiario;
                importo[0] = valore;
                return true;
            }
        };

        new SistemaPagamentoAdapter(servizio).erogaPremio(team, new BigDecimal("1000"));

        assertEquals(team.getId(), beneficiario[0]);
        assertEquals(new BigDecimal("1000"), importo[0]);
    }

    @Test
    @DisplayName("un pagamento rifiutato dal servizio esterno diventa un'eccezione")
    void pagamentoRifiutato() {
        ServizioPagamentoEsterno servizio = new ServizioPagamentoEsterno() {
            @Override
            public boolean eseguiPagamento(UUID idBeneficiario, BigDecimal valore) {
                return false;
            }
        };
        SistemaPagamentoAdapter adapter = new SistemaPagamentoAdapter(servizio);

        assertThrows(PagamentoNonRiuscitoException.class,
                () -> adapter.erogaPremio(team, new BigDecimal("1000")));
    }

    @Test
    @DisplayName("il servizio simulato rifiuta un importo non positivo")
    void servizioSimulatoRifiutaImportoNonValido() {
        assertFalse(new ServizioPagamentoEsterno().eseguiPagamento(team.getId(), BigDecimal.ZERO));
    }
}
