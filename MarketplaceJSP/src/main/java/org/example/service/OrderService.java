package org.example.service;
import java.util.*;
public class OrderService {
 public record Order(int id,List<Integer> products){}
 private static int next=1;
 public static synchronized Order create(List<Integer> cart){if(cart.isEmpty())return null;return new Order(next++,CartService.checkout(cart));}
}
