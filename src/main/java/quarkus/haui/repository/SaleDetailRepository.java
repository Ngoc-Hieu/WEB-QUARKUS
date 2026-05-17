package quarkus.haui.repository;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import quarkus.haui.model.transaction.SaleDetail;

@ApplicationScoped
public class SaleDetailRepository implements PanacheRepositoryBase<SaleDetail, Integer> {

    public List<SaleDetail> findBySaleId(Integer saleId) {
        return list("sale.saleId", saleId);
    }

    @Transactional
    public void persistOrUpdate(SaleDetail entity) {
        if (entity.getDetailId() == null) {
            persist(entity);
        } else {
            getEntityManager().merge(entity);
        }
    }
}
