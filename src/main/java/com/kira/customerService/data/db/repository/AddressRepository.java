package com.kira.customerService.data.db.repository;


import com.kira.customerService.data.db.model.Address;
import com.kira.customerService.data.db.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByCustomer(Customer customer);
}
