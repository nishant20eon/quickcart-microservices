package com.quickcart.customerservice;
import jakarta.persistence.*;
@Entity public class Customer {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String name; @Column(unique=true) private String email;
 protected Customer() {}
 public Customer(String name,String email){this.name=name;this.email=email;}
 public Long getId(){return id;} public String getName(){return name;} public String getEmail(){return email;}
 public void setName(String v){name=v;} public void setEmail(String v){email=v;}
}
