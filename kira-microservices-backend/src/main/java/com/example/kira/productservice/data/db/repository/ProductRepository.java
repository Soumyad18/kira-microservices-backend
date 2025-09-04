package com.example.kira.productservice.data.db.repository;

import com.example.kira.productservice.data.db.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {
    // MongoRepository gives you CRUD methods: save, findAll, findById, deleteById
}
