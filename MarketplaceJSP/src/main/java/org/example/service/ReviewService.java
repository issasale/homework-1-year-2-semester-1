package org.example.service;
import java.util.*;
public class ReviewService {
 private static final Map<Integer,Map<String,Object>> reviews=new LinkedHashMap<>();private static int next=1;
 public static synchronized List<Map<String,Object>> all(){return new ArrayList<>(reviews.values());}
 public static synchronized int add(int product,String text){if(!ProductService.exists(product))return -1;int id=next++;reviews.put(id,Map.of("id",id,"productId",product,"text",text));return id;}
 public static synchronized boolean remove(int id){return reviews.remove(id)!=null;}
}
