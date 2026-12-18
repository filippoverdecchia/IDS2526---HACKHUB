package it.unicam.hackhub.domain.staff;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Radice della gerarchia degli account.
 * Raccoglie i dati comuni a partecipanti e staff, evitando di duplicare
 * le credenziali in ogni sottoclasse.
 *
 * La password non e' mai conservata in chiaro: l'account ne tiene solo
 * l'impronta SHA-256 e non la espone con nessun getter.
 */
public abstract class Account {

    private final UUID id;
    private final String email;
    /** Impronta SHA-256 della password, mai la password in chiaro. */
    private final String password;
    private final String nome;

    protected Account(String email, String password, String nome) {
        this.id = UUID.randomUUID();
        this.email = email;
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("La password e' obbligatoria");
        }
        this.password = impronta(password);
        this.nome = nome;
    }

    /**
     * Verifica che la password indicata corrisponda a quella dell'account.
     * E' l'account a conoscere le proprie credenziali, quindi e' lui a
     * confrontarle (Information Expert): il service non legge la password.
     */
    public boolean verificaPassword(String password) {
        if (password == null) {
            return false;
        }
        return MessageDigest.isEqual(
                this.password.getBytes(StandardCharsets.UTF_8),
                impronta(password).getBytes(StandardCharsets.UTF_8));
    }

    private static String impronta(String testo) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(testo.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 non disponibile", e);
        }
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getNome() { return nome; }
}
