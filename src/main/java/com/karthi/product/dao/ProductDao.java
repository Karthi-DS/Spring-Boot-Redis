package com.karthi.product.dao;

import com.karthi.product.model.ProductModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductDao extends JpaRepository<ProductModel,Integer> {

}
