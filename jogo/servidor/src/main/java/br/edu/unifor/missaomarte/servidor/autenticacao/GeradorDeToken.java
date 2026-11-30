package br.edu.unifor.missaomarte.servidor.autenticacao;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.stereotype.Component;

/**
 * Gera tokens opacos (256 bits aleatórios) e calcula o hash guardado no banco.
 *
 * <p>Token opaco em vez de JWT: não precisa de segredo de assinatura no
 * servidor, e sair da conta é só apagar a linha do token.</p>
 */
@Component
public class GeradorDeToken {
    private static final int BYTES_DO_TOKEN = 32;

    private final SecureRandom aleatorio = new SecureRandom();

    public String novoToken() {
        byte[] bytes = new byte[BYTES_DO_TOKEN];
        aleatorio.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String hash(String token) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha256.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível na JVM", e);
        }
    }
}
