package dao;

import jakarta.persistence.EntityManager;
import utils.JPAUtil;

import java.util.List;
import java.util.function.Consumer;

public abstract class GenericDAO<T> {

    private final Class<T> clazz;

    protected GenericDAO(Class<T> clazz) {
        this.clazz = clazz;
    }

    public void create(T entity) {
        executeInsideTransaction(em -> em.persist(entity));
    }

    public T update(T entity) {
        EntityManager em = JPAUtil.getEntityManager();
        em.getTransaction().begin();
        T merged = em.merge(entity);
        em.getTransaction().commit();
        em.close();
        return merged;
    }

    public void delete(T entity) {
        executeInsideTransaction(em -> {
            T managed = em.merge(entity);
            em.remove(managed);
        });
    }

    public T findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        T entity = em.find(clazz, id);
        em.close();
        return entity;
    }

    public List<T> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        List<T> result = em.createQuery("from " + clazz.getSimpleName(), clazz).getResultList();
        em.close();
        return result;
    }

    private void executeInsideTransaction(Consumer<EntityManager> action) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            action.accept(em);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
