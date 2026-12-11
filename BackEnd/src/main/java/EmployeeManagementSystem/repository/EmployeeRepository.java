package EmployeeManagementSystem.repository;

import EmployeeManagementSystem.entity.Employee;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for {@link Employee} persistence operations.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmployeeCode(String employeeCode);

    Optional<Employee> findByUserUserId(Long userId);

    boolean existsByEmployeeCode(String employeeCode);
}
