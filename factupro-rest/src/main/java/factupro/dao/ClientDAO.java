package factupro.dao;

import factupro.model.Client;

import java.util.List;

/** Couche DAO : accès aux données des clients (CRUD via JPA). */
public class ClientDAO {

    // CREATE
    public Client save(Client c) {
        return JpaUtil.transaction(em -> { em.persist(c); return c; });
    }

    // READ (par id)
    public Client findById(Long id) {
        return JpaUtil.lire(em -> em.find(Client.class, id));
    }

    // READ (tous, avec recherche optionnelle)
    public List<Client> findAll(String recherche) {
        return JpaUtil.lire(em -> {
            if (recherche == null || recherche.isBlank()) {
                return em.createQuery("SELECT c FROM Client c ORDER BY c.nom", Client.class).getResultList();
            }
            return em.createQuery("SELECT c FROM Client c WHERE LOWER(c.nom) LIKE :q "
                            + "OR LOWER(c.matriculeFiscal) LIKE :q ORDER BY c.nom", Client.class)
                    .setParameter("q", "%" + recherche.trim().toLowerCase() + "%")
                    .getResultList();
        });
    }

    // UPDATE (l'objet doit porter son id)
    public Client update(Client c) {
        return JpaUtil.transaction(em -> em.merge(c));
    }

    // DELETE
    public boolean delete(Long id) {
        return JpaUtil.transaction(em -> {
            Client c = em.find(Client.class, id);
            if (c == null) return false;
            em.remove(c);
            return true;
        });
    }

    /** Unicité du matricule fiscal (en excluant éventuellement le client en cours de modification). */
    public boolean existsByMatricule(String matricule, Long exclureId) {
        return JpaUtil.lire(em -> {
            String jpql = "SELECT COUNT(c) FROM Client c WHERE c.matriculeFiscal = :m"
                    + (exclureId != null ? " AND c.id <> :id" : "");
            var q = em.createQuery(jpql, Long.class).setParameter("m", matricule);
            if (exclureId != null) q.setParameter("id", exclureId);
            return q.getSingleResult() > 0;
        });
    }

    /** Nombre de factures rattachées : un client facturé ne peut pas être supprimé. */
    public long countFactures(Long clientId) {
        return JpaUtil.lire(em -> em.createQuery(
                        "SELECT COUNT(f) FROM Facture f WHERE f.client.id = :id", Long.class)
                .setParameter("id", clientId)
                .getSingleResult());
    }
}
