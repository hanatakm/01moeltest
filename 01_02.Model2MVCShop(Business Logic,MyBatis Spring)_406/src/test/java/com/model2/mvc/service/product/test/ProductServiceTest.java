package com.model2.mvc.service.product.test;

import static org.junit.Assert.*;

import java.util.List;
import java.util.Map;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import com.model2.mvc.common.Search;
import com.model2.mvc.service.domain.Product;
import com.model2.mvc.service.product.ProductService;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration	(locations = {	"classpath:config/context-common.xml",
		"classpath:config/context-aspect.xml",
		"classpath:config/context-mybatis.xml",
		"classpath:config/context-transaction.xml" })
//@ContextConfiguration(locations = { "classpath:config/context-common.xml" })


@FixMethodOrder(MethodSorters.NAME_ASCENDING) // 메서드명 순서로 실행(가독성용)


public class ProductServiceTest {

    @Autowired
    @Qualifier("productServiceImpl") // <-- 프로젝트의 실제 빈 이름에 맞춰주세요.
    private ProductService productService;

    // 공통: 테스트용 상품 생성 헬퍼
    private Product newTempProduct(String nameSuffix) {
        Product p = new Product();
        p.setProdName("테스트-" + nameSuffix);
        p.setProdDetail("JUnit 통합 테스트");
        p.setManufactureDay("20250910");   // YYYYMMDD
        p.setPrice(123456);
        p.setImageFile("note.txt");
        return p;
    }

    /**
     * 1) CRUD 한 번에 검증 (트랜잭션 롤백으로 DB 오염 방지)
     * - 트랜잭션/롤백 설정이 없다면 @Transactional / @Rollback 주석 처리하세요.
     */
//    @Test
//    @Transactional
//    @Rollback
//    public void test01_fullCrudFlow() throws Exception {
//////        // INSERT
//        Product p = newTempProduct("비포상품");
//        System.out.println("[DEBUG-INSERT] Before adding product: " + p);
//        productService.addProduct(p);
//        
//        System.out.println("[INSERT] new productNo=" + p.getProdNo() + ", name=" + p.getProdName() + ", price=" + p.getPrice());
//        
//        assertTrue("시퀀스로 prodNo가 부여되어야 함", p.getProdNo() > 0);
//
//        // SELECT
//        Product got = productService.getProduct(p.getProdNo());
//        System.out.println("[-SELECT] got=" + got);
//       
//        assertNotNull(got);
//        assertEquals(p.getProdName(), got.getProdName());
////
////        // UPDATE
//        Product updated = productService.getProduct(got.getProdNo());
//        System.out.println("[DEBUG-UPDATE] Before updating: " + got);
//        got.setProdName("테스트-수정완료");
//        got.setPrice(999000);
//       
//        productService.updateProduct(got);
//
//        System.out.println("[DEBUG-UPDATE] updated name=" + got.getProdName() + ", price=" + got.getPrice());
//
// 
//        assertEquals("테스트-수정완료", updated.getProdName());
//        assertEquals(999000, updated.getPrice());
//    	
//	        // LIST(이름 LIKE)
//    	// LIST(이름 LIKE)
//    	Search s = new Search();
//    	s.setCurrentPage(1);
//    	s.setPageSize(5);
//    	s.setSearchCondition("1");  // 이름 LIKE
//    	s.setSearchKeyword("자전거");  // %자전거%
//    	
//    	
//   	// Search 객체의 값 확인하기
//    	System.out.println("[DEBUG] currentPage: " + s.getCurrentPage());
//    	System.out.println("[DEBUG] pageSize: " + s.getPageSize());
//    	System.out.println("[DEBUG] searchCondition: " + s.getSearchCondition());
//    	System.out.println("[DEBUG] searchKeyword: " + s.getSearchKeyword());
//
//  	// endRowNum, startRowNum 값 확인
//    	System.out.println("[DEBUG] startRowNum: " + s.getStartRowNum());
//    	System.out.println("[DEBUG] endRowNum: " + s.getEndRowNum());
//
//    	Map<String, Object> map = productService.getProductList(s);
//
//    	// 디버그로 검색된 리스트와 총 개수 확인
//    	System.out.println("[DEBUG-LIST] condition=" + s + ", resultCount=" + map.get("totalCount"));
//
//    	// 전체 리스트의 개수
//    	assertNotNull(map.get("list"));
//    	assertNotNull(map.get("totalCount"));
//
//    	// 검색된 리스트 출력
//    	@SuppressWarnings("unchecked")
//    	List<Product> list = (List<Product>) map.get("list");
//    	System.out.println("[DEBUG] 검색된 리스트 개수: " + list.size());  // 검색된 개수
//
//    	// 검색된 제품 정보 출력
//    	list.forEach(product -> {
//    	    System.out.println("[DEBUG-LIST-PRODUCT] prodNo=" + product.getProdNo() + ", prodName=" + product.getProdName() + ", price=" + product.getPrice());
//    	});
//    }

    /**
     * 2) 번호 부분검색만 단독으로 검증
     * - 별도의 트랜잭션이 없어도 되는 읽기 위주 케이스
     * - 필요시 롤백을 위해 트랜잭션을 추가해도 됩니다.ㄴ
     */
    @Test
    @Transactional
    @Rollback
    public void test02_findProductByNoLike() throws Exception {
        // 미리 한 건 만들어 두고
        Product p = newTempProduct("번호LIKE");
        System.out.println("[DEBUG-INSERT] Before adding product for LIKE search: \n" + p); // 줄바꿈 추가
        productService.addProduct(p); // 상품 추가
        int no = p.getProdNo(); // 상품 번호 저장
        String likeKey = String.valueOf(no).substring(0, Math.min(3, String.valueOf(no).length())); // 앞 3자리 추출

        // 실행
        List<Product> found = productService.findProduct(likeKey); // LIKE 검색 실행
        
        System.out.println("\n[DEBUG-LIKE] Searching for like-key: " + likeKey); // 검색 키워드 출력
        // 검색된 상품 출력
        found.forEach(product -> {
            System.out.println("[DEBUG-LIKE-PRODUCT] prodNo=" + product.getProdNo() + 
                               ", prodName=" + product.getProdName() + 
                               ", price=" + product.getPrice() + 
                               "\n-----------------------------"); // 각 상품 출력 후 구분선 추가
        });

        // 검증
        assertNotNull(found); // 검색 결과가 null이 아님을 확인
        boolean contains = found.stream().anyMatch(x -> x.getProdNo() == no); // 방금 추가한 상품 번호가 포함되었는지 확인
        assertTrue("LIKE 검색 결과에 방금 추가한 상품 번호가 포함되어야 함", contains); // 결과 검증
    }

    @Test
    public void test03_listPagingByName() throws Exception {
        Search s = new Search();
        s.setCurrentPage(1);
        s.setPageSize(5);
        s.setSearchCondition("1"); // 이름 LIKE
        s.setSearchKeyword("vaio"); // 검색 키워드

        // 검색 전 Search 객체 값 출력
        System.out.println("[DEBUG] searchCondition: " + s.getSearchCondition());
        System.out.println("[DEBUG] searchKeyword: " + s.getSearchKeyword());

        Map<String, Object> map = productService.getProductList(s);
        assertNotNull(map.get("list"));
        assertNotNull(map.get("totalCount"));

        @SuppressWarnings("unchecked")
        List<Product> list = (List<Product>) map.get("list");
        int total = (Integer) map.get("totalCount");

        // 최소한 형식적으로 유효한 값들인지 확인
        assertTrue(total >= list.size());

        System.out.println("\n[DEBUG-LIST-PAGING] Total products count: " + total);

        list.forEach(product -> {
            System.out.println("[DEBUG-LIST-PAGING] prodNo=" + product.getProdNo() + 
                               ", prodName=" + product.getProdName() + 
                               ", price=" + product.getPrice() + 
                               "\n-----------------------------");
        });
    }
    
//    @Test
//    @Transactional
//    @Rollback
//    public void test04_removeProduct() throws Exception {
//        // 1) 미리 상품 하나 추가
//        Product p = newTempProduct("삭제대상");
//        productService.addProduct(p);
//        int no = p.getProdNo();
//        assertTrue(no > 0);
//
//        // 2) 존재 확인
//        Product before = productService.getProduct(no);
//        assertNotNull(before);
//        System.out.println("[DEBUG-REMOVE] Before delete: " + before);
//
//        // 3) 삭제 실행
//        productService.removeProduct(no);
//
//        // 4) 삭제 확인 → getProduct 하면 null 이어야 함
//        Product after = productService.getProduct(no);
//        assertNull("[삭제 후] getProduct 결과는 null 이어야 함", after);
//
//        System.out.println("[DEBUG-REMOVE] Deleted productNo=" + no + " 확인 완료");
//    }


}