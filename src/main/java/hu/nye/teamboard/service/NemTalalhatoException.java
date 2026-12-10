package hu.nye.teamboard.service;

/**
 * Nem létező projekt, felhasználó vagy feladat. A controller ebből 404-es választ ad.
 */
public class NemTalalhatoException extends RuntimeException {

    public NemTalalhatoException(String uzenet) {
        super(uzenet);
    }
}
