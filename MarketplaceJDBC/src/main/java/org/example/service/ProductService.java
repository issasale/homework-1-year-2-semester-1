package org.example.service;
import java.util.*; import java.sql.*; import org.example.db.Db;
public class ProductService {
 public record Product(int id,String name){}
 public static Map<Integer,String> all(){Map<Integer,String> out=new TreeMap<>();for(var x:Db.query("SELECT id,name FROM products",r->new Product(r.getInt(1),r.getString(2))))out.put(x.id(),x.name());return out;}
 public static int add(String name){return Db.transaction(c->Db.insert(c,"INSERT INTO products(name) VALUES (?)",name));}
 public static boolean exists(int id){return !Db.query("SELECT id FROM products WHERE id=?",r->r.getInt(1),id).isEmpty();}
 public static int count(){return Db.query("SELECT count(*) FROM products",r->r.getInt(1)).get(0);}
}