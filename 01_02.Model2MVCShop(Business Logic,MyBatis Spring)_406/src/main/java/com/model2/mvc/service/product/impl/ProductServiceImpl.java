package com.model2.mvc.service.product.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.model2.mvc.common.Search;
import com.model2.mvc.service.domain.Product;
import com.model2.mvc.service.product.ProductService;
import com.model2.mvc.service.product.dao.ProductDao;

@Service("productServiceImpl")
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductDao productDao;

    @Override
    public void addProduct(Product product) throws Exception {
        productDao.insertProduct(product);
    }

    @Override
    public Product getProduct(int prodNo) throws Exception {
        return productDao.findProduct(prodNo);
    }

    @Override
    public List<Product> findProduct(String prodNoKeyword) throws Exception {
        return productDao.findProduct(prodNoKeyword);
    }

    @Override
    public void updateProduct(Product product) throws Exception {
        productDao.updateProduct(product);
    }

    @Override
    public Map<String, Object> getProductList(Search search) throws Exception {
        List<Product> list = productDao.getProductList(search);
        int total = productDao.getTotalCount(search);
        Map<String,Object> map = new HashMap<>();
        map.put("list", list);
        map.put("totalCount", total);
        return map;
    }
    
 // ProductServiceImpl.java
    @Override
    public void removeProduct(int prodNo) throws Exception {
        productDao.removeProduct(prodNo);
    }

}
