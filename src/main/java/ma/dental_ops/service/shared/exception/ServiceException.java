package ma.dental_ops.service.shared.exception;

/**
 * Erreur technique remontée par la couche Service (base indisponible,
 * transaction impossible...). Les erreurs métier gardent leur propre type
 * (IllegalArgumentException, AccesRefuseException...).
 */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
