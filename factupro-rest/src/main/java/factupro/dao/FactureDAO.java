package factupro.dao;

import factupro.model.Client;
import factupro.model.Facture;
import factupro.model.Statut;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

/** Couche DAO : accès aux données des factures (CRUD via JPA). */
public class FactureDAO {

    // CREATE : numérotation et insertion dans la MÊME transaction
    public Facture creer(Facture f, Long clientId) {
        return JpaUtil.transaction(em -> {
            f.setClient(em.find(Client.class, clientId));
            f.setNumero(prochainNumero(em, f.getDateEmission().getYear()));
            em.persist(f);
            return f;
        });
    }

    // READ (par id)
    public Facture findById(Long id) {
        return JpaUtil.lire(em -> em.find(Facture.class, id));
    }

    // READ (liste filtrable)
    public List<Facture> findAll(Statut statut, Long clientId) {
        return JpaUtil.lire(em -> {
            StringBuilder jpql = new StringBuilder("SELECT f FROM Facture f WHERE 1 = 1");
            if (statut != null) jpql.append(" AND f.statut = :statut");
            if (clientId != null) jpql.append(" AND f.client.id = :clientId");
            jpql.append(" ORDER BY f.dateEmission DESC, f.id DESC");
            TypedQuery<Facture> q = em.createQuery(jpql.toString(), Facture.class);
            if (statut != null) q.setParameter("statut", statut);
            if (clientId != null) q.setParameter("clientId", clientId);
            return q.getResultList();
        });
    }

    // UPDATE (l'objet doit porter son id) : les lignes retirées sont supprimées (orphanRemoval)
    public Facture update(Facture f) {
        return JpaUtil.transaction(em -> em.merge(f));
    }

    // DELETE : les lignes sont supprimées en cascade
    public boolean delete(Long id) {
        return JpaUtil.transaction(em -> {
            Facture f = em.find(Facture.class, id);
            if (f == null) return false;
            em.remove(f);
            return true;
        });
    }

    /** FAC-AAAA-NNNN : plus grand numéro de l'année + 1 (le zéro-padding permet le tri alphabétique). */
    private String prochainNumero(EntityManager em, int annee) {
        String prefixe = "FAC-" + annee + "-";
        String max = em.createQuery(
                        "SELECT MAX(f.numero) FROM Facture f WHERE f.numero LIKE :p", String.class)
                .setParameter("p", prefixe + "%")
                .getSingleResult();
        int dernier = (max == null) ? 0 : Integer.parseInt(max.substring(prefixe.length()));
        return prefixe + String.format("%04d", dernier + 1);
    }
}
