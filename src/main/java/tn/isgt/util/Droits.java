package tn.isgt.util;

import tn.isgt.model.Utilisateur;

/**
 * Regles d'acces : quel profil a le droit de lire / modifier quel module.
 * Un utilisateur peut cumuler plusieurs roles (ex : COMMERCIAL,COMPTABLE).
 */
public class Droits {

    public static boolean autorise(Utilisateur u, String module, boolean ecriture) {
        if (u == null) {
            return false;
        }
        switch (module) {
            case "dashboard":
                return true;
            case "utilisateurs":
            case "historique":
                return u.aRole("ADMIN");
            case "clients":
                if (ecriture) {
                    return u.aRole("COMMERCIAL");
                }
                return u.aRole("ADMIN") || u.aRole("COMMERCIAL") || u.aRole("COMPTABLE");
            case "produits":
                if (ecriture) {
                    return u.aRole("COMMERCIAL") || u.aRole("MAGASINIER");
                }
                return true;
            case "commandes":
                return ecriture ? u.aRole("COMMERCIAL") : true;
            case "livraisons":
                return ecriture ? u.aRole("MAGASINIER") : true;
            case "factures":
                return ecriture ? u.aRole("COMPTABLE") : true;
            default:
                return false;
        }
    }
}
