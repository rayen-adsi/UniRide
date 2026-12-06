package tn.fss.uniride.soap.metier;

import tn.fss.uniride.soap.dao.VillesXmlDao;
import tn.fss.uniride.soap.exception.FaultInfo;
import tn.fss.uniride.soap.exception.VilleInconnueException;
import tn.fss.uniride.soap.model.PrixConseille;
import tn.fss.uniride.soap.model.Ville;

import java.util.Comparator;
import java.util.List;

/**
 * Calcul d'un prix "juste" pour un trajet : le conducteur partage le coût du carburant
 * avec ses passagers (il paie sa part lui aussi), sans faire de bénéfice.
 */
public class TarificationMetier {

    private final VillesXmlDao dao;

    public TarificationMetier(VillesXmlDao dao) {
        this.dao = dao;
    }

    public PrixConseille calculerPrixConseille(String villeDepart, String destination, int nbPlaces)
            throws VilleInconnueException {

        if (nbPlaces < 1 || nbPlaces > 8) {
            throw new VilleInconnueException("Le nombre de places doit être entre 1 et 8.",
                    new FaultInfo("PLACES_INVALIDES", "Le nombre de places doit être entre 1 et 8."));
        }
        Ville a = trouver(villeDepart);
        Ville b = trouver(destination);
        if (a.getCode().equals(b.getCode())) {
            throw new VilleInconnueException("La ville de départ et la destination doivent être différentes.",
                    new FaultInfo("TRAJET_INVALIDE", "La ville de départ et la destination doivent être différentes."));
        }

        int km = dao.distanceConnue(a.getCode(), b.getCode());
        String methode = "DIRECTE";
        if (km < 0) {                                   // distance absente du XML -> estimation GPS
            km = (int) Math.round(haversineKm(a, b) * dao.parametre("facteurRoute"));
            methode = "ESTIMEE";
        }

        double litres = km * dao.parametre("consommationL100km") / 100.0;
        double cout = litres * dao.parametre("prixCarburantLitre");
        // Le conducteur + les passagers se partagent le coût, arrondi au 0,5 DT supérieur, minimum 1 DT
        double parPlace = Math.max(1.0, Math.ceil(cout / (nbPlaces + 1) * 2) / 2.0);

        PrixConseille p = new PrixConseille();
        p.setVilleDepart(a.getNom());
        p.setDestination(b.getNom());
        p.setDistanceKm(km);
        p.setMethode(methode);
        p.setCoutCarburantTotal(Math.round(cout * 1000) / 1000.0);
        p.setNbPlaces(nbPlaces);
        p.setPrixParPlace(parPlace);
        p.setCo2EconomiseKgParPassager(Math.round(km * dao.parametre("co2KgParKm") * 10) / 10.0);
        return p;
    }

    public List<Ville> listerVilles() {
        List<Ville> villes = dao.listerVilles();
        villes.sort(Comparator.comparing(Ville::getNom));
        return villes;
    }

    private Ville trouver(String nom) throws VilleInconnueException {
        if (nom == null || nom.isBlank()) {
            throw new VilleInconnueException("La ville est obligatoire.");
        }
        Ville v = dao.trouverParNom(nom.trim());
        if (v == null) {
            throw new VilleInconnueException("Ville inconnue du référentiel : " + nom);
        }
        return v;
    }

    /** Distance à vol d'oiseau entre deux points GPS (formule de Haversine). */
    private static double haversineKm(Ville a, Ville b) {
        double r = 6371;
        double dLat = Math.toRadians(b.getLatitude() - a.getLatitude());
        double dLon = Math.toRadians(b.getLongitude() - a.getLongitude());
        double h = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(a.getLatitude())) * Math.cos(Math.toRadians(b.getLatitude()))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * r * Math.asin(Math.sqrt(h));
    }
}
