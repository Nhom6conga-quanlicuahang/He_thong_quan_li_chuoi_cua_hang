package com.nhom6conga.foodchain.modules.warehouse.repository;

import com.nhom6conga.foodchain.modules.warehouse.entity.Kho;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KhoRepository extends JpaRepository<Kho, Long> {

}