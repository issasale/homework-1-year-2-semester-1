package org.example.service;
import java.util.*;
public class UserService {
 private static final Map<Integer,Map<String,String>> users=new HashMap<>();
 static {users.put(1,Map.of("name","Alex","email","alex@test.com","status","active"));users.put(2,Map.of("name","Anna","email","anna@test.com","status","active"));}
 public static synchronized Map<String,String> get(int id){return users.get(id);}
 public static synchronized boolean update(int id,String name,String email,String status){var old=users.get(id);if(old==null)return false;users.put(id,Map.of("name",name==null?old.get("name"):name,"email",email==null?old.get("email"):email,"status",status==null?old.get("status"):status));return true;}
 public static synchronized int count(){return users.size();}
}
