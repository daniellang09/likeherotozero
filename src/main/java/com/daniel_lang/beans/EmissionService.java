package com.daniel_lang.beans;

import com.daniel_lang.model.Emission;
import com.daniel_lang.model.EmissionChangeRequest;
import com.daniel_lang.model.ChangeRequestType;
import com.daniel_lang.model.Country;
import com.daniel_lang.model.User;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class EmissionService {

    @PersistenceContext(unitName = "myPU")
    private EntityManager em;

    // ========== Emission Queries ==========

    public List<Emission> findLatestApprovedPerCountry() {
        return em.createNamedQuery("Emission.findLatestApprovedPerCountry", Emission.class)
                .getResultList();
    }

    public List<Emission> findLatestApprovedByCountryCode(String code) {
        return em.createNamedQuery("Emission.findLatestApprovedByCountryCode", Emission.class)
                .setParameter("code", code)
                .setMaxResults(1)
                .getResultList();
    }

    public List<Emission> findAllApprovedByCountryCode(String code) {
        return em.createNamedQuery("Emission.findAllApprovedByCountryCode", Emission.class)
                .setParameter("code", code)
                .getResultList();
    }

    public List<Emission> findAll() {
        return em.createNamedQuery("Emission.findAll", Emission.class)
                .getResultList();
    }

    public Emission findById(Long id) {
        List<Emission> results = em.createNamedQuery("Emission.findByIdWithRelations", Emission.class)
                .setParameter("id", id)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public void save(Emission emission) {
        em.persist(emission);
    }

    public void directEdit(Long id, Integer year, Double co2Amount, Country country) {
        Emission e = findById(id);
        if (e != null) {
            e.setYear(year);
            e.setCo2Amount(co2Amount);
            e.setCountry(country);
            // em.merge(e) is redundant due to JPA dirty checking
        }
    }

    public void directDelete(Long id) {
        Emission e = findById(id);
        if (e != null) {
            em.createNamedQuery("EmissionChangeRequest.deleteByEmission")
                    .setParameter("e", e)
                    .executeUpdate();
            em.remove(e);
        }
    }

    // ========== Country Queries ==========

    public List<Country> findAllCountries() {
        return em.createNamedQuery("Country.findAll", Country.class).getResultList();
    }

    public void saveCountry(Country country) {
        em.persist(country);
    }

    public Country findCountryByCode(String code) {
        return em.find(Country.class, code);
    }

    // ========== Change Request Queries ==========

    public List<EmissionChangeRequest> findRequestsForOwner(User owner) {
        return em.createNamedQuery("EmissionChangeRequest.findRequestsForOwner", EmissionChangeRequest.class)
                .setParameter("owner", owner)
                .getResultList();
    }

    public long countRequestsForOwner(User owner) {
        return em.createNamedQuery("EmissionChangeRequest.countRequestsForOwner", Long.class)
                .setParameter("owner", owner)
                .getSingleResult();
    }

    public void submitEditRequest(Emission emission, User requestedBy,
            Integer newYear, Double newCo2Amount, Country newCountry) {
        em.persist(EmissionChangeRequest.editRequest(emission, requestedBy, newYear, newCo2Amount, newCountry));
    }

    public void submitDeleteRequest(Emission emission, User requestedBy) {
        em.persist(EmissionChangeRequest.deleteRequest(emission, requestedBy));
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void approveRequest(Long requestId) {
        EmissionChangeRequest r = em.find(EmissionChangeRequest.class, requestId);
        if (r == null)
            return;

        if (r.getType() == ChangeRequestType.DELETE) {
            Emission target = r.getEmission();
            em.remove(r);
            em.remove(target);
        } else if (r.getType() == ChangeRequestType.EDIT) {
            Emission target = r.getEmission();
            target.setYear(r.getNewYear());
            target.setCo2Amount(r.getNewCo2Amount());
            target.setCountry(r.getNewCountry());
            // em.merge(target) is redundant due to JPA dirty checking
            em.remove(r);
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void rejectRequest(Long requestId) {
        EmissionChangeRequest r = em.find(EmissionChangeRequest.class, requestId);
        if (r != null) {
            em.remove(r);
        }
    }
}
