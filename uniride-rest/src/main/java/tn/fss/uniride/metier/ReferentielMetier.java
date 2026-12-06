package tn.fss.uniride.metier;

import tn.fss.uniride.dto.EtablissementDTO;
import tn.fss.uniride.dto.PrixDTO;
import tn.fss.uniride.dto.VilleDTO;
import tn.fss.uniride.service.soap.RegistreClient;
import tn.fss.uniride.service.soap.TarificationClient;
import tn.fss.uniride.soapclient.tarification.PrixConseille;
import tn.fss.uniride.util.Verif;

import java.util.ArrayList;
import java.util.List;

/**
 * Référentiels exposés en REST/JSON mais fournis par les services SOAP.
 * Le service REST joue ici le rôle de "passerelle" : le navigateur parle JSON, l'université parle SOAP.
 */
public class ReferentielMetier {

    public List<EtablissementDTO> etablissements() {
        List<EtablissementDTO> liste = new ArrayList<>();
        RegistreClient.listerEtablissements().forEach(e -> {
            EtablissementDTO dto = new EtablissementDTO();
            dto.setCode(e.getCode());
            dto.setNom(e.getNom());
            dto.setDomaineEmail(e.getDomaineEmail());
            dto.setNombreEtudiants(e.getNombreEtudiants());
            liste.add(dto);
        });
        return liste;
    }

    public List<VilleDTO> villes() {
        List<VilleDTO> liste = new ArrayList<>();
        TarificationClient.listerVilles().forEach(v -> {
            VilleDTO dto = new VilleDTO();
            dto.setCode(v.getCode());
            dto.setNom(v.getNom());
            dto.setPointsRdv(new ArrayList<>(v.getPointRdv()));
            liste.add(dto);
        });
        return liste;
    }

    public PrixDTO prix(String depart, String destination, int places) {
        Verif.requis(depart, "départ");
        Verif.requis(destination, "destination");
        Verif.entre(places, 1, 8, "nombre de places");
        PrixConseille p = TarificationClient.calculerPrix(depart, destination, places);
        PrixDTO dto = new PrixDTO();
        dto.setVilleDepart(p.getVilleDepart());
        dto.setDestination(p.getDestination());
        dto.setDistanceKm(p.getDistanceKm());
        dto.setMethode(p.getMethode());
        dto.setCoutCarburantTotal(p.getCoutCarburantTotal());
        dto.setNbPlaces(p.getNbPlaces());
        dto.setPrixParPlace(p.getPrixParPlace());
        dto.setCo2EconomiseKgParPassager(p.getCo2EconomiseKgParPassager());
        return dto;
    }
}
