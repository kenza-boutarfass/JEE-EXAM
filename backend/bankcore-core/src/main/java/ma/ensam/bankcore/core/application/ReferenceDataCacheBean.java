package ma.ensam.bankcore.core.application;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.ConcurrencyManagement;
import jakarta.ejb.ConcurrencyManagementType;
import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.ensam.bankcore.core.domain.entity.Agency;
import ma.ensam.bankcore.core.domain.entity.BankProduct;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Cache référentiel métier (@Singleton @Startup) pour les agences et produits bancaires.
 */
@Singleton
@Startup
@ConcurrencyManagement(ConcurrencyManagementType.CONTAINER)
public class ReferenceDataCacheBean {
    private static final Logger LOGGER = Logger.getLogger(ReferenceDataCacheBean.class.getName());

    @PersistenceContext(unitName = "bankcore")
    private EntityManager entityManager;

    private final Map<String, Agency> agenciesByCode = new ConcurrentHashMap<>();
    private final Map<String, BankProduct> productsByCode = new ConcurrentHashMap<>();

    public ReferenceDataCacheBean() {
    }

    ReferenceDataCacheBean(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @PostConstruct
    @Lock(LockType.WRITE)
    public void refresh() {
        if (entityManager == null) {
            return;
        }
        try {
            List<Agency> agencies = entityManager
                    .createQuery("SELECT a FROM Agency a WHERE a.active = true ORDER BY a.code ASC", Agency.class)
                    .getResultList();
            List<BankProduct> products = entityManager
                    .createQuery("SELECT p FROM BankProduct p WHERE p.active = true ORDER BY p.code ASC", BankProduct.class)
                    .getResultList();

            agenciesByCode.clear();
            for (Agency agency : agencies) {
                agenciesByCode.put(agency.getCode(), agency);
            }
            productsByCode.clear();
            for (BankProduct product : products) {
                productsByCode.put(product.getCode(), product);
            }
            LOGGER.info("ReferenceDataCacheBean loaded: " + agenciesByCode.size()
                    + " agencies, " + productsByCode.size() + " products.");
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Unable to preload reference cache at startup (migrations may be pending)", e);
        }
    }

    @Lock(LockType.READ)
    public List<Agency> getAgencies() {
        return List.copyOf(agenciesByCode.values());
    }

    @Lock(LockType.READ)
    public List<BankProduct> getProducts() {
        return List.copyOf(productsByCode.values());
    }

    @Lock(LockType.READ)
    public Optional<BankProduct> findProductByCode(String code) {
        return code == null ? Optional.empty() : Optional.ofNullable(productsByCode.get(code.trim().toUpperCase()));
    }
}
