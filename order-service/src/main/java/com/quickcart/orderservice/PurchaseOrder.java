package com.quickcart.orderservice;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant;
@Entity @Table(name="purchase_orders")
public class PurchaseOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private Long customerId; private Long productId; private Integer quantity; private BigDecimal total; private String status; private Instant createdAt;
 protected PurchaseOrder(){}
 public PurchaseOrder(Long c,Long p,Integer q,BigDecimal t){customerId=c;productId=p;quantity=q;total=t;status="CONFIRMED";createdAt=Instant.now();}
 public Long getId(){return id;} public Long getCustomerId(){return customerId;} public Long getProductId(){return productId;} public Integer getQuantity(){return quantity;} public BigDecimal getTotal(){return total;} public String getStatus(){return status;} public Instant getCreatedAt(){return createdAt;}
}
