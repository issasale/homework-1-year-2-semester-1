package org.example.service;
import java.util.*; import java.sql.*; import org.example.db.Db;
public class AuthService {
 public record Account(int id,boolean manager,String hash,String salt){}
 public static Account login(String login,String password){if(login==null||password==null)return null;var a=Db.query("SELECT u.id,u.manager,a.password_hash,a.password_salt FROM accounts a JOIN users u ON u.id=a.user_id WHERE a.login=? AND u.status='active'",r->new Account(r.getInt(1),r.getBoolean(2),r.getString(3),r.getString(4)),login).stream().findFirst().orElse(null);if(a==null)return null;try{var spec=new javax.crypto.spec.PBEKeySpec(password.toCharArray(),a.salt().getBytes(java.nio.charset.StandardCharsets.UTF_8),210000,256);try{byte[] hash=javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();return java.security.MessageDigest.isEqual(hash,java.util.HexFormat.of().parseHex(a.hash()))?a:null;}finally{spec.clearPassword();}}catch(java.security.GeneralSecurityException e){throw new IllegalStateException(e);}}
 public static boolean authenticate(String l,String p){return login(l,p)!=null;}
}