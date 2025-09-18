package com.model2.mvc.service.product;

import java.util.List;
import java.util.Map;

import com.model2.mvc.common.Search;
import com.model2.mvc.service.domain.Product;

public interface ProductService {

    // C
    void addProduct(Product product) throws Exception;

    // R
    Product getProduct(int prodNo) throws Exception;

    // 번호 부분검색
    List<Product> findProduct(String prodNoKeyword) throws Exception;

    // U
    void updateProduct(Product product) throws Exception;

    // 목록+페이징( totalCount 함께 반환 )
    Map<String, Object> getProductList(Search search) throws Exception;

    // (선택) D 필요하면 인터페이스에 추가:
     void removeProduct(int prodNo) throws Exception;
}
