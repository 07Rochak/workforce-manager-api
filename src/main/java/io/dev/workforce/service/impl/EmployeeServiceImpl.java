package io.dev.workforce.service.impl;

import io.dev.workforce.dto.EmployeeDto;
import io.dev.workforce.entity.Employee;
import io.dev.workforce.exception.DuplicateResourceException;
import io.dev.workforce.exception.ResourceNotFoundException;
import io.dev.workforce.mapper.EmployeeMapper;
import io.dev.workforce.repository.EmployeeRepository;
import io.dev.workforce.service.EmployeeService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private EmployeeRepository employeeRepository;

    @Override
    public EmployeeDto createEmployee(EmployeeDto employeeDto) {
        if(employeeRepository.existsByEmail(employeeDto.getEmail()))
        {
            throw new DuplicateResourceException("Employee with this email exists");
        }
        Employee employee = EmployeeMapper.mapToEmployee(employeeDto);
        Employee savedEmployee = employeeRepository.save(employee);
        EmployeeDto savedEmployeeDto = EmployeeMapper.mapToEmployeeDto(savedEmployee);
        return savedEmployeeDto;
    }

    @Override
    public EmployeeDto getEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(
                        ()->new ResourceNotFoundException("Employee not found with id: "+id)
                );
        return EmployeeMapper.mapToEmployeeDto(employee);
    }

    @Override
    public List<EmployeeDto> getAllEmployees() {
        List<Employee> allEmployees = employeeRepository.findAll();
        List<EmployeeDto> allEmployeesDto = allEmployees.stream()
                .map((employee) -> EmployeeMapper.mapToEmployeeDto(employee))
                .collect(Collectors.toList());
        return allEmployeesDto;
    }

    @Override
    public EmployeeDto updateEmployee(EmployeeDto employeeDto, Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(
                        ()->new ResourceNotFoundException("Employee not found with id: "+id)
                );
        employee.setFirstName(employeeDto.getFirstName());
        employee.setLastName(employeeDto.getLastName());
        employee.setEmail(employeeDto.getEmail());

        Employee savedEmployee = employeeRepository.save(employee);
        return EmployeeMapper.mapToEmployeeDto(savedEmployee);
    }

    @Override
    public void deleteEmployee(long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(
                        ()->new ResourceNotFoundException("Employee not found with id: "+id)
                );
        employeeRepository.delete(employee);
    }
}
