package it.unicam.hackhub.api.controller;

import it.unicam.hackhub.api.dto.AccediRequest;
import it.unicam.hackhub.api.dto.AccountResponse;
import it.unicam.hackhub.api.dto.RegistratiRequest;
import it.unicam.hackhub.application.account.AccountService;
import it.unicam.hackhub.domain.staff.Account;
import it.unicam.hackhub.domain.staff.Utente;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Punto di ingresso REST per registrazione e accesso. */
@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /** Caso d'uso "Registrati". */
    @PostMapping("/registrazione")
    public ResponseEntity<AccountResponse> registrati(@Valid @RequestBody RegistratiRequest richiesta) {
        Utente utente = accountService.registra(
                richiesta.nome(), richiesta.email(), richiesta.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(AccountResponse.da(utente));
    }

    /** Caso d'uso "Accedi": restituisce identificativo e tipo dell'account. */
    @PostMapping("/accesso")
    public AccountResponse accedi(@Valid @RequestBody AccediRequest richiesta) {
        Account account = accountService.accedi(richiesta.email(), richiesta.password());
        return AccountResponse.da(account);
    }
}
