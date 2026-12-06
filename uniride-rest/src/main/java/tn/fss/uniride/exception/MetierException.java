package tn.fss.uniride.exception;

/**
 * Erreur métier portant le code HTTP à renvoyer.
 * Elle est transformée en réponse JSON par MetierExceptionMapper.
 */
public class MetierException extends RuntimeException {

    private final int status;

    public MetierException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() { return status; }

    public static MetierException badRequest(String m)   { return new MetierException(400, m); }
    public static MetierException unauthorized(String m) { return new MetierException(401, m); }
    public static MetierException forbidden(String m)    { return new MetierException(403, m); }
    public static MetierException notFound(String m)     { return new MetierException(404, m); }
    public static MetierException conflict(String m)     { return new MetierException(409, m); }
    public static MetierException unavailable(String m)  { return new MetierException(503, m); }
}
