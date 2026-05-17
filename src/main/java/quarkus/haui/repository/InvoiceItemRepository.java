package quarkus.haui.repository;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import quarkus.haui.model.transaction.InvoiceItem;

@ApplicationScoped
public class InvoiceItemRepository implements PanacheRepositoryBase<InvoiceItem, Integer> {

    public List<InvoiceItem> findByInvoiceId(Integer invoiceId) {
        return list("invoice.invoiceId", invoiceId);
    }
}
