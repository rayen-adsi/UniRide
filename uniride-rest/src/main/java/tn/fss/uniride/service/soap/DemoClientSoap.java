package tn.fss.uniride.service.soap;

import tn.fss.uniride.exception.MetierException;
import tn.fss.uniride.soapclient.tarification.PrixConseille;
import tn.fss.uniride.soapclient.universite.EtudiantUniversite;

/**
 * Démo console du CLIENT SOAP (utile pour la vidéo et le rapport, partie A3 "consommation par un client").
 * Prérequis : uniride-soap est lancé.
 * Lancement : mvn compile exec:java   (dans uniride-rest)
 */
public class DemoClientSoap {

    public static void main(String[] args) {
        System.out.println("=== Client SOAP UniRide (proxy généré par wsimport) ===\n");

        System.out.println("1) verifierEtudiant(20230007, nour.hammami@fss.usf.tn)");
        EtudiantUniversite e = RegistreClient.verifierEtudiant("20230007", "nour.hammami@fss.usf.tn");
        System.out.println("   -> " + e.getPrenom() + " " + e.getNom() + ", " + e.getNomEtablissement()
                + ", niveau " + e.getNiveau() + ", statut " + e.getStatut());

        System.out.println("\n2) verifierEtudiant(20190010, karim.feki@enis.tn)  [étudiant diplômé]");
        essayer(() -> RegistreClient.verifierEtudiant("20190010", "karim.feki@enis.tn"));

        System.out.println("\n3) verifierEtudiant(99999999, inconnu@fss.usf.tn)  [étudiant inconnu]");
        essayer(() -> RegistreClient.verifierEtudiant("99999999", "inconnu@fss.usf.tn"));

        System.out.println("\n4) listerEtablissements()");
        RegistreClient.listerEtablissements().forEach(et ->
                System.out.println("   - " + et.getCode() + " : " + et.getNom() + " (" + et.getNombreEtudiants() + " inscrits)"));

        System.out.println("\n5) calculerPrixConseille(Sfax, Tunis, 3)");
        PrixConseille p = TarificationClient.calculerPrix("Sfax", "Tunis", 3);
        System.out.println("   -> " + p.getDistanceKm() + " km (" + p.getMethode() + "), carburant "
                + p.getCoutCarburantTotal() + " DT, prix conseillé " + p.getPrixParPlace() + " DT / place");

        System.out.println("\n6) calculerPrixConseille(Sfax, Paris, 2)  [ville inconnue]");
        essayer(() -> TarificationClient.calculerPrix("Sfax", "Paris", 2));
    }

    private static void essayer(Runnable appel) {
        try {
            appel.run();
        } catch (MetierException ex) {
            System.out.println("   -> SOAP Fault reçue, traduite en HTTP " + ex.getStatus() + " : " + ex.getMessage());
        }
    }
}
