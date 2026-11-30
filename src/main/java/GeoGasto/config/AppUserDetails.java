package GeoGasto.config;

import GeoGasto.persistence.entity.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collections;

/**
 * Extiende el UserDetails de Spring para llevar la versión del token del
 * usuario. Así el filtro JWT puede rechazar tokens emitidos antes de un
 * cambio o restablecimiento de contraseña.
 */
public class AppUserDetails extends org.springframework.security.core.userdetails.User {

    @Serial
    private static final long serialVersionUID = 1L;

    private final int tokenVersion;

    public AppUserDetails(User user) {
        super(user.getEmail(), user.getPassword(), Collections.emptyList());
        this.tokenVersion = user.getTokenVersion();
    }

    public int getTokenVersion() {
        return tokenVersion;
    }
}
