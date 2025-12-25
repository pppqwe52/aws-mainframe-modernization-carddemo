package com.carddemo.repository;

import com.carddemo.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * CustomerRepository
 * 
 * JPA Repository for Customer entity
 * Provides CRUD operations and custom queries for customer data
 * 
 * Requirements: 2.1
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {
    
    /**
     * Find customers by last name
     * 
     * @param lastName Customer last name
     * @return List of customers with matching last name
     */
    List<Customer> findByCustLastName(String lastName);
    
    /**
     * Find customers by first and last name
     * 
     * @param firstName Customer first name
     * @param lastName Customer last name
     * @return List of customers with matching name
     */
    List<Customer> findByCustFirstNameAndCustLastName(String firstName, String lastName);
    
    /**
     * Find customer by SSN
     * 
     * @param ssn Social Security Number
     * @return Customer with matching SSN
     */
    Customer findByCustSsn(String ssn);
    
    /**
     * Find customer by government issued ID
     * 
     * @param govtId Government issued ID
     * @return Customer with matching government ID
     */
    Customer findByCustGovtIssuedId(String govtId);
}
