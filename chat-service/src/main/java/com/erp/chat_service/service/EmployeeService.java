package com.erp.chat_service.service;

import com.erp.chat_service.client.EmployeeClient;
import com.erp.chat_service.dto.EmployeeDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmployeeService {

    @Autowired
    private EmployeeClient employeeClient;

    public EmployeeDTO getEmployeeMeta(String employeeId) {
        try {
            log.debug("Fetching employee meta for ID: {}", employeeId);
            EmployeeDTO employee = employeeClient.getMeta(employeeId);
            log.debug("Successfully fetched employee: {}", employee.getName());
            return employee;

        } catch (Exception e) {
            log.error("Error fetching employee meta for ID: {}. Error: {}", employeeId, e.getMessage());

            // Return a safe default employee object if service is down
            return createDefaultEmployee(employeeId);
        }
    }

    public EmployeeDTO getEmployeeMeta(Long employeeId) {
        return getEmployeeMeta(String.valueOf(employeeId));
    }

    private EmployeeDTO createDefaultEmployee(String employeeId) {
        EmployeeDTO defaultEmployee = new EmployeeDTO();
        defaultEmployee.setEmployeeId(employeeId);
        defaultEmployee.setName("Unknown User");
        defaultEmployee.setProfileUrl(null);
        defaultEmployee.setDesignation("Unknown");
        defaultEmployee.setDepartment("Unknown");
        return defaultEmployee;
    }
}