package org.example.service;
import java.util.*; import java.sql.*; import org.example.db.Db;
public class ReviewService {
 public static List<Map<String,Object>> all(){return Db.query("SELECT id,product_id,text,rating FROM reviews ORDER BY id",r->Map.<String,Object>of("id",r.getInt(1),"productId",r.getInt(2),"text",r.getString(3),"rating",r.getInt(4)));}
 public static int add(int user,int product,String text,int rating){if(!ProductService.exists(product))return -1;return Db.transaction(c->Db.insert(c,"INSERT INTO reviews(user_id,product_id,text,rating) VALUES (?,?,?,?)",user,product,text,rating));}
 public static boolean remove(int id){return Db.update("DELETE FROM reviews WHERE id=?",id)>0;}
}