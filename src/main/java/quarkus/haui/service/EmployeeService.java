package quarkus.haui.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import quarkus.haui.model.Relationship.Employee;
import quarkus.haui.repository.EmployeeRepository;

@ApplicationScoped
public class EmployeeService {

    @Inject
    private EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public Employee findByUserId(Integer userId) {
        return employeeRepository.findByUserId(userId);
    }
}
