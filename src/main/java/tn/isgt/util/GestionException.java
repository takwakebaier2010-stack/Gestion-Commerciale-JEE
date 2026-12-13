package tn.isgt.util;

/**
 * Exception levee quand une regle de gestion n'est pas respectee
 * (ex : livraison superieure a la quantite commandee).
 * Le message est affiche tel quel a l'utilisateur.
 */
public class GestionException extends Exception {

    public GestionException(String message) {
        super(message);
    }
}
