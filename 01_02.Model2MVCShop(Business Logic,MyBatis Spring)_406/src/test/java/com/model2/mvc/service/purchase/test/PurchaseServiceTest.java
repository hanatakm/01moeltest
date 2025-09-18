package com.model2.mvc.service.purchase.test;

import static org.junit.Assert.*;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.junit.FixMethodOrder;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.runners.MethodSorters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import com.model2.mvc.common.Search;
import com.model2.mvc.service.domain.Product;
import com.model2.mvc.service.domain.Purchase;
import com.model2.mvc.service.domain.User;
import com.model2.mvc.service.purchase.PurchaseService;

/**
 * PurchaseService 테스트
 * - 트랜잭션 롤백을 활용해 테스트 간 DB 오염 없이 선행 데이터 생성/검증 가능
 * - 콘솔 로그는 "어떤 메서드가 무슨 값을 받았는지"를 짧게 남김
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {
    "classpath:config/context-common.xml",
    "classpath:config/context-aspect.xml",
    "classpath:config/context-mybatis.xml",
    "classpath:config/context-transaction.xml"
})
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class PurchaseServiceTest {

    @Autowired
    @Qualifier("purchaseServiceImpl")
    private PurchaseService purchaseService;

    // 공통 헬퍼 : buyerId / prodNo만 받아서 테스트에 필요한 Purchase를 구성
    private Purchase newPurchase(String buyerId, int prodNo) {
        User buyer = new User(); buyer.setUserId(buyerId);
        Product prod = new Product(); prod.setProdNo(prodNo);

        Purchase pu = new Purchase();
        pu.setBuyer(buyer);
        pu.setPurchaseProd(prod);
        pu.setPaymentOption("CSH"); // CSH/CRD
        pu.setReceiverName("테스터");
        pu.setReceiverPhone("010-1111-2222");
        pu.setDivyAddr("서울시 강남구");
        pu.setDivyRequest("문앞에 두세요");
        pu.setTranCode("ODR");
        pu.setDivyDate(LocalDate.now().plusDays(2).format(DateTimeFormatter.BASIC_ISO_DATE));
        pu.setOrderDate(Date.valueOf(LocalDate.now()));
        return pu;
    }

    // ----------------------------------------------------------------------
    // 01) 최신 거래번호 조회
    //  - 선행 구매 1건 생성 → 동일 buyer+prod 기준 최신 tran_no가 방금 값과 같은지 확인
    //  - 디버깅 포인트: 입력(buyerId/prodNo), 생성된 tranNo, 조회된 latest tranNo
    // ----------------------------------------------------------------------
//    @Test
//    @Transactional @Rollback
//    public void testGetLatestTranNoByBuyerAndProd() throws Exception {
//        String buyerId = "user01";
//        int prodNo = 10102; // 존재하는 상품번호 사용
//
//        System.out.println("\n[DEBUG] method=testGetLatestTranNoByBuyerAndProd | received buyerId=" + buyerId + ", prodNo=" + prodNo);
//
//        // (1) 선행 데이터 생성
//        Purchase created = newPurchase(buyerId, prodNo);
//        purchaseService.addPurchase(created);
//        System.out.println("[DEBUG] method=testGetLatestTranNoByBuyerAndProd | after addPurchase -> createdTranNo=" + created.getTranNo());
//
//        assertTrue("생성된 거래번호는 0보다 커야 함", created.getTranNo() > 0);
//
//        // (2) 최신 거래번호 조회
//        int latest = purchaseService.getLatestTranNoByBuyerAndProd(buyerId, prodNo);
//        System.out.println("[DEBUG] method=testGetLatestTranNoByBuyerAndProd | latestTranNo=" + latest);
//
//        // (3) 검증
//        assertEquals("최신 거래번호는 방금 생성한 거래번호와 같아야 함", created.getTranNo(), latest);
//        System.out.println("[DEBUG] method=testGetLatestTranNoByBuyerAndProd | result=PASS");
//    }
//
//    // ----------------------------------------------------------------------
//    // 02) 단건 조회
//    //  - 선행 구매 생성 → tranNo로 getPurchase() 호출 → null 아님/핵심 필드 확인
//    //  - 디버깅 포인트: 입력(buyerId/prodNo), 생성 tranNo, 단건조회 결과 핵심 필드
//    // ----------------------------------------------------------------------
//    @Test
//    public void test02_getPurchase() throws Exception {
//        String buyerId = "user01";
//        int prodNo = 10145; // ← 존재하는 prod_no 사용
//
//        System.out.println("\n[DEBUG] method=test02_getPurchase | received buyerId=" + buyerId + ", prodNo=" + prodNo);
//
//        // (1) 선행 데이터 생성
//        Purchase created = newPurchase(buyerId, prodNo);
//        purchaseService.addPurchase(created);
//        Integer tranNo = created.getTranNo();
//        System.out.println("[DEBUG] method=test02_getPurchase | after addPurchase -> createdTranNo=" + tranNo);
//
//        // (2) tranNo 보강 (혹시 null이면 최신 거래로 확보)
//        if (tranNo == null) {
//            tranNo = purchaseService.getLatestTranNoByBuyerAndProd(buyerId, prodNo);
//            System.out.println("[DEBUG] method=test02_getPurchase | fallback latestTranNo=" + tranNo);
//        }
//
//        // (3) 단건 조회
//        Purchase got = purchaseService.getPurchase(tranNo);
//        assertNotNull(got);
//
//        // (4) 핵심 필드 요약 출력 (무슨 값을 받았고 결과가 무엇인지)
//        System.out.println("[DEBUG] method=test02_getPurchase | getPurchase(tranNo=" + tranNo + ") ->"
//            + " resultTranNo=" + got.getTranNo()
//            + ", resultBuyerId=" + (got.getBuyer() != null ? got.getBuyer().getUserId() : "null")
//            + ", resultProdNo=" + (got.getPurchaseProd() != null ? got.getPurchaseProd().getProdNo() : "null")
//            + ", resultTranCode=" + got.getTranCode()
//        );
//
//        System.out.println("[DEBUG] method=test02_getPurchase | result=PASS");
//    }

    // ----------------------------------------------------------------------
    // 아래 테스트들은 현재 주석 상태 유지. (요청: "주석은 주석으로 설명 보강, 코드값 변경 X")
    // 필요 시 주석 해제하고 실행하면 됨.
    // ----------------------------------------------------------------------

    // // 01) addPurchase
    // // 목적: 구매 1건 추가 후, 반환 tranNo가 세팅되는지 / 단건 조회가 가능한지 확인
    // // 디버깅 팁: addPurchase 직후 pu.getTranNo() 출력, 이어서 getPurchase(tranNo) 결과 핵심 필드 출력
    // // 트랜잭션 + 롤백이므로 DB 오염 없음
//      @Test
//      @Transactional @Rollback
//      public void test01_addPurchase() throws Exception {
//          // 선행: users.user_id='user01', product.prod_no=10000 존재
//          Purchase pu = newPurchase("user01", 10102);
//          purchaseService.addPurchase(pu);
//          System.out.println("[DEBUG] method=test01_addPurchase | after addPurchase -> tranNo=" + pu.getTranNo());
//          assertTrue(pu.getTranNo() > 0);
//     
//          Purchase got = purchaseService.getPurchase(pu.getTranNo());
//          assertNotNull("방금 추가한 구매가 조회되어야 함", got);
//          assertNotNull(got.getPurchaseProd());
//          assertNotNull(got.getBuyer());
//          System.out.println("[DEBUG] method=test01_addPurchase | getPurchase(tranNo=" + pu.getTranNo() + ") -> OK");
//      }

    // // 03) hasPurchasedProduct
    // // 목적: 특정 사용자/상품에 대해 구매 이력 존재 여부(boolean) 확인
    // // 디버깅 팁: 입력(userId, prodNo), 결과(boolean) 출력
//      @Test
//      public void test03_hasPurchasedProduct() throws Exception {
//          boolean purchased = purchaseService.hasPurchasedProduct("user01", 10145);
//          System.out.println("[DEBUG] method=test03_hasPurchasedProduct | userId=user01, prodNo=10145 -> purchased=" + purchased);
//          assertTrue(purchased);
//      }

     // 04) updateTranCode(tranNo, code)
     // 목적: tranNo 기준으로 거래상태코드 변경(DLV 등) 후 단건 조회값으로 반영 확인
     // 디버깅 팁: 변경 전/후 tranCode 비교 출력
//      @Test
//      @Transactional @Rollback
//      public void test04_updateTranCode() throws Exception {
//          Purchase pu = newPurchase("user01", 10145);
//          purchaseService.addPurchase(pu);
//          int tranNo = pu.getTranNo();
//          System.out.println("[DEBUG] method=test04_updateTranCode | before -> tranNo=" + tranNo + ", code=ODR");
//     
//          purchaseService.updateTranCode(tranNo, "DLV");
//          Purchase after = purchaseService.getPurchase(tranNo);
//          System.out.println("[DEBUG] method=test04_updateTranCode | after  -> tranNo=" + tranNo + ", code=" + after.getTranCode());
//          assertEquals("DLV", after.getTranCode());
//      }

    // // 05) getPurchaseListByBuyer
    // // 목적: 특정 사용자 구매 목록/총건수 페이징 조회
    // // 디버깅 팁: Search(currentPage/pageSize), totalCount, list.size() 등 출력
//      @Test
//      public void test05_getPurchaseListByBuyer() throws Exception {
//          Search s = new Search(); s.setCurrentPage(1); s.setPageSize(5);
//          Map<String,Object> map = purchaseService.getPurchaseListByBuyer("user01", s);
//          System.out.println("[DEBUG] method=test05_getPurchaseListByBuyer | userId=user01, page=1/5 -> total=" + map.get("totalCount"));
//          assertNotNull(map.get("list"));
//          assertNotNull(map.get("totalCount"));
//      }

    // // 06) getSaleList
    // // 목적: 판매자 관점 목록 조회(요구사항에 맞게 구현되어 있는지 확인)
    // // 디버깅 팁: Search 값, totalCount/리스트 사이즈 출력
//      @Test
//      public void test06_getSaleList() throws Exception {
//          Search s = new Search(); s.setCurrentPage(1); s.setPageSize(5);
//          Map<String,Object> map = purchaseService.getSaleList(s);
//          System.out.println("[DEBUG] method=test06_getSaleList | page=1/5 -> total=" + map.get("totalCount"));
//          assertNotNull(map.get("list"));
//          assertNotNull(map.get("totalCount"));
//      }

    // // 07) updateTranCodeByProd(prodNo, code)
    // // 목적: 상품번호 기준으로 상태코드 일괄 변경 후, 직전 생성 건에서 반영 확인
    // // 디버깅 팁: 대상 prodNo, 변경 코드, 단건 조회한 tranNo의 code 비교 출력
      @Test
      @Transactional @Rollback
      public void test07_updateTranCodeByProd() throws Exception {
          Purchase pu = newPurchase("user01", 10140);
          purchaseService.addPurchase(pu);
          int tranNo = pu.getTranNo();
          System.out.println("[DEBUG] method=test07_updateTranCodeByProd | before -> prodNo=10000, tranNo=" + tranNo + ", code=ODR");
     
          purchaseService.updateTranCodeByProd(10140, "CMP");
          Purchase after = purchaseService.getPurchase(tranNo);
          System.out.println("[DEBUG] method=test07_updateTranCodeByProd | after  -> tranNo=" + tranNo + ", code=" + after.getTranCode());
          assertEquals("CMP", after.getTranCode());
      }
}
