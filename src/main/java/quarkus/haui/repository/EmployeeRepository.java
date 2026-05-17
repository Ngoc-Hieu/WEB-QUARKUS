package quarkus.haui.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import quarkus.haui.model.Relationship.Employee;

@ApplicationScoped
public class EmployeeRepository implements PanacheRepository<Employee> {

    
    public Employee findByEmployeeId(Integer employeeId) {
        return find("employeeId", employeeId).firstResult();
    }

    
    public Employee findByUsername(String username) {
        return find("user.username", username).firstResult();
    }

   
    public Employee findByUserId(Integer userId) {
        return find("user.userId", userId).firstResult();
    }
}