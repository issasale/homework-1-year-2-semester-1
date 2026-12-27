package org.example.service;
import java.util.*; import java.sql.*; import org.example.db.Db;
public class UserService {
 public static Map<String,String> get(int id){return Db.query("SELECT name,email,status FROM users WHERE id=?",r->Map.of("name",r.getString(1),"email",r.getString(2),"status",r.getString(3)),id).stream().findFirst().orElse(null);}
 public static boolean update(int id,String name,String email,String status){return Db.update("UPDATE users SET name=coalesce(?,name),email=coalesce(?,email),status=coalesce(?,status) WHERE id=?",name,email,status,id)>0;}
 public static int count(){return Db.query("SELECT count(*) FROM users",r->r.getInt(1)).get(0);}
}