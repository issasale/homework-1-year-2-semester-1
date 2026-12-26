package org.example.service;
import java.util.*;
public class ProductService {
 private static final Map<Integer,String> data=new LinkedHashMap<>(Map.of(1,"Laptop",2,"Phone",3,"Keyboard",4,"Mouse",5,"Monitor"));
 public static synchronized Map<Integer,String> all(){return new TreeMap<>(data);}
 public static synchronized int add(String name){int id=data.size()+1;data.put(id,name);return id;}
 public static synchronized boolean exists(int id){return data.containsKey(id);}
 public static synchronized int count(){return data.size();}
}
