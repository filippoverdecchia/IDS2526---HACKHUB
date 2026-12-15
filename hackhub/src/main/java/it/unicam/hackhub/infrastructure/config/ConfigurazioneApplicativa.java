package it.unicam.hackhub.infrastructure.config;

import it.unicam.hackhub.application.account.AccountService;
import it.unicam.hackhub.application.hackathon.HackathonService;
import it.unicam.hackhub.application.invito.InvitoService;
import it.unicam.hackhub.application.port.HackathonRepository;
import it.unicam.hackhub.application.port.InvitoRepository;
import it.unicam.hackhub.application.port.SistemaPagamento;
import it.unicam.hackhub.application.port.StaffRepository;
import it.unicam.hackhub.application.port.TeamRepository;
import it.unicam.hackhub.application.port.UtenteRepository;
import it.unicam.hackhub.application.sottomissione.SottomissioneService;
import it.unicam.hackhub.application.supporto.SupportoService;
import it.unicam.hackhub.application.team.TeamService;
import it.unicam.hackhub.infrastructure.pagamento.ServizioPagamentoEsterno;
import it.unicam.hackhub.infrastructure.pagamento.SistemaPagamentoAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra i service come componenti Spring.
 *
 * I service non sono annotati con @Service perche' il livello applicativo,
 * come il dominio, resta Java puro: le classi non conoscono il framework e
 * funzionerebbero anche senza. E' questa configurazione, che appartiene
 * all'infrastruttura, a costruirle iniettando gli adapter di persistenza.
 *
 * E' cosi' che il progetto soddisfa il vincolo "sviluppo in Java e
 * successiva portabilita' su Spring Boot": il framework sta al bordo,
 * non dentro la logica.
 */
@Configuration
public class ConfigurazioneApplicativa {

    /** Il servizio esterno simulato: e' di terze parti, quindi non ha annotazioni Spring. */
    @Bean
    public ServizioPagamentoEsterno servizioPagamentoEsterno() {
        return new ServizioPagamentoEsterno();
    }

    /** La porta SistemaPagamento e' soddisfatta dall'adapter verso il servizio esterno. */
    @Bean
    public SistemaPagamento sistemaPagamento(ServizioPagamentoEsterno servizioPagamentoEsterno) {
        return new SistemaPagamentoAdapter(servizioPagamentoEsterno);
    }

    @Bean
    public TeamService teamService(TeamRepository teamRepository,
                                   UtenteRepository utenteRepository) {
        return new TeamService(teamRepository, utenteRepository);
    }

    @Bean
    public HackathonService hackathonService(HackathonRepository hackathonRepository,
                                             StaffRepository staffRepository,
                                             TeamRepository teamRepository,
                                             SistemaPagamento sistemaPagamento) {
        return new HackathonService(hackathonRepository, staffRepository, teamRepository,
                sistemaPagamento);
    }

    @Bean
    public SottomissioneService sottomissioneService(HackathonRepository hackathonRepository,
                                                     TeamRepository teamRepository,
                                                     StaffRepository staffRepository) {
        return new SottomissioneService(hackathonRepository, teamRepository, staffRepository);
    }

    @Bean
    public InvitoService invitoService(InvitoRepository invitoRepository,
                                       TeamRepository teamRepository,
                                       UtenteRepository utenteRepository) {
        return new InvitoService(invitoRepository, teamRepository, utenteRepository);
    }

    @Bean
    public AccountService accountService(UtenteRepository utenteRepository,
                                         StaffRepository staffRepository) {
        return new AccountService(utenteRepository, staffRepository);
    }

    @Bean
    public SupportoService supportoService(HackathonRepository hackathonRepository,
                                           UtenteRepository utenteRepository,
                                           TeamRepository teamRepository) {
        return new SupportoService(hackathonRepository, utenteRepository, teamRepository);
    }
}
