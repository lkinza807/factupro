package factupro.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Fabrique unique d'EntityManager + gabarit de transaction.
 * Variante du cours : au lieu de répéter begin()/commit()/close() dans chaque méthode du DAO,
 * on les centralise ici (commit si tout va bien, rollback sinon).
 */
public final class JpaUtil {

    private static EntityManagerFactory emf;

    private JpaUtil() {}

    public static synchronized EntityManagerFactory emf() {
        if (emf == null) {
            Map<String, Object> surcharges = new HashMap<>();
            copierEnv(surcharges, "FACTUPRO_DB_URL", "jakarta.persistence.jdbc.url");
            copierEnv(surcharges, "FACTUPRO_DB_USER", "jakarta.persistence.jdbc.user");
            copierEnv(surcharges, "FACTUPRO_DB_PASSWORD", "jakarta.persistence.jdbc.password");
            emf = Persistence.createEntityManagerFactory("FactuProPU", surcharges);
        }
        return emf;
    }

    private static void copierEnv(Map<String, Object> cible, String variable, String propriete) {
        String valeur = System.getenv(variable);
        if (valeur != null) cible.put(propriete, valeur);
    }

    /** Lecture seule (pas de transaction). */
    public static <T> T lire(Function<EntityManager, T> travail) {
        try (EntityManager em = emf().createEntityManager()) {
            return travail.apply(em);
        }
    }

    /** Écriture : begin / commit, ou rollback en cas d'exception. */
    public static <T> T transaction(Function<EntityManager, T> travail) {
        EntityManager em = emf().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T resultat = travail.apply(em);
            tx.commit();
            return resultat;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static synchronized void fermer() {
        if (emf != null && emf.isOpen()) emf.close();
        emf = null;
    }
}
