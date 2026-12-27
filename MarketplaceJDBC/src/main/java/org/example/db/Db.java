
package org.example.db;

import java.sql.*;
import java.util.*;
import org.slf4j.*;

public final class Db {

 static final Logger log = LoggerFactory.getLogger(Db.class);
 static final Properties cfg = new Properties();

 static {
  try (var in = Db.class.getResourceAsStream("/db.properties")) {
   cfg.load(in);
   Class.forName("org.postgresql.Driver");
  } catch (Exception e) {
   throw new ExceptionInInitializerError(e);
  }
 }

 static String setting(String k) {
  return System.getenv().getOrDefault(
          "DB_" + k.toUpperCase(Locale.ROOT),
          cfg.getProperty(k)
  );
 }

 public static Connection open() throws SQLException {
  return DriverManager.getConnection(
          setting("url"),
          setting("user"),
          setting("password")
  );
 }

 public interface Mapper<T> {
  T map(ResultSet r) throws SQLException;
 }

 public interface Work<T> {
  T run(Connection c) throws SQLException;
 }

 public static PreparedStatement prepare(
         Connection c, String sql, Object... args
 ) throws SQLException {

  var s = c.prepareStatement(sql);

  try {
   for (int i = 0; i < args.length; i++) {
    s.setObject(i + 1, args[i]);
   }
   return s;
  } catch (SQLException e) {
   s.close();
   throw e;
  }
 }

 public static <T> List<T> query(
         Connection c, String sql,
         Mapper<T> m, Object... a
 ) throws SQLException {

  long t = System.nanoTime();

  try (var s = prepare(c, sql, a);
       var r = s.executeQuery()) {

   List<T> out = new ArrayList<>();

   while (r.next()) {
    out.add(m.map(r));
   }

   return out;

  } finally {
   log.info("SQL {} durationMs={}",
           sql, (System.nanoTime() - t) / 1000000);
  }
 }

 public static <T> List<T> query(
         String sql, Mapper<T> m, Object... a
 ) {
  try (var c = open()) {
   return query(c, sql, m, a);
  } catch (SQLException e) {
   throw new IllegalStateException(
           "Database query failed", e);
  }
 }

 public static int update(
         Connection c, String sql, Object... a
 ) throws SQLException {

  long t = System.nanoTime();

  try (var s = prepare(c, sql, a)) {
   return s.executeUpdate();
  } finally {
   log.info("SQL {} durationMs={}",
           sql, (System.nanoTime() - t) / 1000000);
  }
 }

 public static int update(String sql, Object... a) {
  try (var c = open()) {
   return update(c, sql, a);
  } catch (SQLException e) {
   throw new IllegalStateException(
           "Database update failed", e);
  }
 }

 public static int insert(
         Connection c, String sql, Object... a
 ) throws SQLException {

  long t = System.nanoTime();

  try (var s = c.prepareStatement(
          sql, Statement.RETURN_GENERATED_KEYS)) {

   for (int i = 0; i < a.length; i++) {
    s.setObject(i + 1, a[i]);
   }

   s.executeUpdate();

   try (var r = s.getGeneratedKeys()) {
    if (r.next()) {
     return r.getInt(1);
    }

    throw new SQLException("Missing key");
   }

  } finally {
   log.info("SQL {} durationMs={}",
           sql, (System.nanoTime() - t) / 1000000);
  }
 }

 public static <T> T transaction(Work<T> work) {

  try (var c = open()) {

   c.setAutoCommit(false);

   try {
    T result = work.run(c);

    c.commit();
    log.info("commit");

    return result;

   } catch (SQLException | RuntimeException e) {

    try {
     c.rollback();
    } catch (SQLException x) {
     e.addSuppressed(x);
    }

    log.warn("rollback");
    throw e;
   }

  } catch (SQLException e) {
   throw new IllegalStateException(
           "Transaction failed", e);
  }
 }
}
