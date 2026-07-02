package com.f6car.service;

import com.f6car.dto.EmployeeLoginDTO;
import com.f6car.entity.Employee;

public interface EmployeeService {
    /**
     * 员工登录
     * @param employeeLoginDTO
     * @return
     */
    Employee login(EmployeeLoginDTO employeeLoginDTO);
}
