package org.example.service;
import java.util.*; import java.sql.*; import org.example.db.Db;
public class CartService {
 public static List<Integer> all(int user){return Db.query("SELECT product_id FROM cart_items CROSS JOIN LATERAL generate_series(1,quantity) WHERE user_id=? ORDER BY product_id",r->r.getInt(1),user);}
 public static boolean add(int user,int id){return Db.transaction(c->{Db.query(c,"SELECT id FROM users WHERE id=? FOR UPDATE",r->r.getInt(1),user);if(!ProductService.exists(id))return false;return Db.update(c,"INSERT INTO cart_items(user_id,product_id,quantity) VALUES (?,?,1) ON CONFLICT(user_id,product_id) DO UPDATE SET quantity=cart_items.quantity+1",user,id)>0;});}
 public static boolean remove(int user,int id){return Db.transaction(c->{Db.query(c,"SELECT id FROM users WHERE id=? FOR UPDATE",r->r.getInt(1),user);return Db.update(c,"DELETE FROM cart_items WHERE user_id=? AND product_id=? AND quantity=1",user,id)>0||Db.update(c,"UPDATE cart_items SET quantity=quantity-1 WHERE user_id=? AND product_id=? AND quantity>1",user,id)>0;});}
}