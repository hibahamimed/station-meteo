package fr.epi.stationmeteo.service;

import fr.epi.stationmeteo.domain.Capteur;
import fr.epi.stationmeteo.domain.Emplacement;
import fr.epi.stationmeteo.repository.CapteurRepository;
import fr.epi.stationmeteo.repository.EmplacementRepository;
import fr.epi.stationmeteo.repository.MesureRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CapteurService {

    private final CapteurRepository capteurRepository;
    private final EmplacementRepository emplacementRepository;
    private final MesureRepository mesureRepository;

    public CapteurService(CapteurRepository capteurRepository,
                          EmplacementRepository emplacementRepository,
                          MesureRepository mesureRepository) {
        this.capteurRepository = capteurRepository;
        this.emplacementRepository = emplacementRepository;
        this.mesureRepository = mesureRepository;
    }

    @Transactional(readOnly = true)
    public List<Capteur> listerTous() {
        return capteurRepository.findAll(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public Capteur obtenir(String id) {
        return capteurRepository.findById(id).orElseThrow(() -> new CapteurIntrouvableException(id));
    }

    @Transactional(readOnly = true)
    public long compter() {
        return capteurRepository.count();
    }

    @Transactional(readOnly = true)
    public long compterActifs() {
        return capteurRepository.countByActifTrue();
    }

    public Capteur creer(String id, String nom, String type, String nomEmplacement, boolean actif) {
        String idPropre = id.trim();
        if (capteurRepository.existsById(idPropre)) {
            throw new IdentifiantDejaUtiliseException(idPropre);
        }
        Emplacement emplacement = trouverOuCreerEmplacement(nomEmplacement);
        return capteurRepository.save(new Capteur(idPropre, nom.trim(), type.trim(), actif, emplacement));
    }

    public Capteur modifier(String id, String nom, String type, String nomEmplacement, boolean actif) {
        Capteur capteur = obtenir(id);
        capteur.setNom(nom.trim());
        capteur.setType(type.trim());
        capteur.setActif(actif);
        capteur.setEmplacement(trouverOuCreerEmplacement(nomEmplacement));
        return capteurRepository.save(capteur);
    }

    /** Supprime le capteur ET son historique de mesures (sinon la cle etrangere bloquerait). */
    public void supprimer(String id) {
        if (!capteurRepository.existsById(id)) {
            throw new CapteurIntrouvableException(id);
        }
        mesureRepository.deleteByCapteurId(id);
        capteurRepository.deleteById(id);
    }

    private Emplacement trouverOuCreerEmplacement(String nom) {
        String nomPropre = nom.trim();
        return emplacementRepository.findByNomIgnoreCase(nomPropre)
                .orElseGet(() -> emplacementRepository.save(new Emplacement(nomPropre)));
    }
}
