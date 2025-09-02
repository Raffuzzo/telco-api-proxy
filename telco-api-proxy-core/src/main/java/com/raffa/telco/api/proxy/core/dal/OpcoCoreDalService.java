package com.raffa.telco.api.proxy.core.dal;

import java.util.List;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.query.Query;

import com.accenture.opco.api.proxy.dao.OpcoApiConfiguration;
import com.raffa.telco.api.proxy.core.exceptions.DataAccessException;

@Stateless(name = "OpcoCoreDalService")
public class OpcoCoreDalService {
	private static final Logger logger = LogManager.getLogger(OpcoCoreDalService.class);

    @PersistenceContext(unitName = "OPCO_API_PROXY_PU")
    protected EntityManager entityManager;

    @PostConstruct
    public void init() {
        logger.debug("Starting OpcoCoreDalService");
    }

    @PreDestroy
    public void destroy() {
        logger.debug("Destroying OpcoCoreDalService");
    }

    protected Session getSession() {
        try {
            return (Session) entityManager.getDelegate();
        } catch (Exception ex) {
            logger.error("Could not locate Session", ex);
            throw new IllegalStateException("Unable to locate Session");
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void persist(Object transientInstance) throws DataAccessException {
        try {
            getSession().persist(transientInstance);
        } catch (Exception e) {
            logger.error("persist [{}] failed", transientInstance.getClass().getName(), e);
            throw new DataAccessException(e);
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public <E> E merge(E detachedInstance) throws DataAccessException {
        try {
            E result = entityManager.merge(detachedInstance);
            return result;
        } catch (RuntimeException re) {
            logger.error("merge failed", re);
            throw new DataAccessException(re);
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void remove(Object persistentInstance) throws DataAccessException {
        try {
            entityManager.remove(persistentInstance);
        } catch (RuntimeException re) {
            logger.debug("remove failed", re);
            throw new DataAccessException(re);
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public <E> E findById(Class<E> clazz, Object id) throws DataAccessException {
        try {
            E instance = entityManager.find(clazz, id);
            return instance;
        } catch (RuntimeException re) {
            logger.error("findById failed", re);
            throw new DataAccessException(re);
        }
    }

    @SuppressWarnings("unchecked")
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public <E> List<E> findAll(Class<E> clazz) throws DataAccessException {
        try {
            Query<E> query = getSession().createQuery("from " + clazz.getSimpleName());
            return query.list();
        } catch (RuntimeException re) {
            logger.error("findAll failed", re);
            throw new DataAccessException(re);
        }
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public OpcoApiConfiguration findApiConfigByOpcoIdAndApiId(Integer opcoId, String apiId) throws DataAccessException {
        try {
            logger.info("FindApiConfigByOpcoIdAndApiId opcoId [{}] apiId [{}]", opcoId, apiId);

            CriteriaBuilder cb = getSession().getCriteriaBuilder();
            CriteriaQuery<OpcoApiConfiguration> cq = cb.createQuery(OpcoApiConfiguration.class);
            Root<OpcoApiConfiguration> root = cq.from(OpcoApiConfiguration.class);

            Predicate opcoIdPred = cb.equal(root.get("opcoId"), opcoId);
            Predicate apiIdPred = cb.equal(root.get("apiId"), apiId);
            Predicate isActivePred = cb.equal(root.get("isActive"), true);
            cq.where(cb.and(opcoIdPred, apiIdPred, isActivePred));

            return entityManager.createQuery(cq).getSingleResult();
        } catch (NoResultException e) {
            logger.info("API configuration not found for opcoId [{}] apiId [{}]", opcoId, apiId);
            return null;
        } catch (Exception e) {
            logger.error("findApiConfigByOpcoIdAndApiId failed", e);
            throw new DataAccessException(e);
        }
    }
}