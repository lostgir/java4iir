package ma.dental_ops.dto;

/**
 * Réponse renvoyée par un service : succès ou échec, un message pour l'écran,
 * et les données (null en cas d'échec).
 */
public record ResponseDTO<T>(boolean succes, String message, T data) {

    public static <T> ResponseDTO<T> succes(T data, String message) {
        return new ResponseDTO<>(true, message, data);
    }

    public static <T> ResponseDTO<T> echec(String message) {
        return new ResponseDTO<>(false, message, null);
    }
}
