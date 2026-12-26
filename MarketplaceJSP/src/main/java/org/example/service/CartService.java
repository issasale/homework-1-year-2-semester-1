package org.example.service;
import java.util.*;
public class CartService {
 public static boolean add(List<Integer> cart,int id){if(!ProductService.exists(id))return false;return cart.add(id);}
 public static boolean remove(List<Integer> cart,int id){return cart.remove(Integer.valueOf(id));}
 public static List<Integer> checkout(List<Integer> cart){var items=List.copyOf(cart);cart.clear();return items;}
}
