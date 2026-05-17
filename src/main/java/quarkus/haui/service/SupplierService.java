package quarkus.haui.service;

import java.time.LocalDate;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import quarkus.haui.dto.SupplierDto;
import quarkus.haui.model.master_data.Supplier;
import quarkus.haui.repository.SupplierRepository;

@ApplicationScoped
public class SupplierService {
    private final SupplierRepository srp;

    public SupplierService(SupplierRepository srp) {
        this.srp = srp;
    }

    public List<Supplier> listAll() {
        return srp.listAll();
    }

    public List<Supplier> searchSupplier(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return listAll();
        }
        return srp.findByKeyword(keyword);
    }

    @Transactional
    public void inactive(Integer supplierId) {
        Supplier supplier = srp.findById(supplierId);
        if (supplier == null)
            return;

        supplier.setStatus("0");
        srp.persistOrUpdate(supplier);
    }

    @Transactional
    public void addSupplier(SupplierDto supplierDto) {
        Supplier supplier = new Supplier();
        supplier.setSupplierName(supplierDto.getSupplierName());
        supplier.setAddress(supplierDto.getAddress());
        supplier.setPhone(supplierDto.getPhone());
        supplier.setEmail(supplierDto.getEmail());
        supplier.setContactPerson(supplierDto.getContactPerson());
        supplier.setStatus(supplierDto.isStatus() ? "1" : "0");
        supplier.setCreatedAt(LocalDate.now());
        supplier.setUpdatedAt(null);

        srp.persistOrUpdate(supplier);
    }

    public Supplier findById(Integer supplierId) {
       return srp.findById(supplierId);
    }

    @Transactional
    public void updateSupplier(Integer supplierId, SupplierDto supplierDto) {
        Supplier supplier = srp.findById(supplierId);
        if(supplier == null) return;

        supplier.setSupplierName(supplierDto.getSupplierName());
        supplier.setAddress(supplierDto.getAddress());
        supplier.setPhone(supplierDto.getPhone());
        supplier.setEmail(supplierDto.getEmail());
        supplier.setContactPerson(supplierDto.getContactPerson());
        supplier.setStatus(supplierDto.isStatus() ? "1" : "0");
        supplier.setUpdatedAt(LocalDate.now());

        srp.persistOrUpdate(supplier);
    }
}
