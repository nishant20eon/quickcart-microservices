package com.quickcart.productservice;
import jakarta.persistence.*; import java.math.BigDecimal;
@Entity public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String name; private BigDecimal price; private Integer stock;
 protected Product(){}
 public Product(String name,BigDecimal price,Integer stock){this.name=name;this.price=price;this.stock=stock;}
 public Long getId(){return id;} public String getName(){return name;} public BigDecimal getPrice(){return price;} public Integer getStock(){return stock;}
 public void setName(String v){name=v;} public void setPrice(BigDecimal v){price=v;} public void setStock(Integer v){stock=v;}
}
