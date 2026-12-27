package org.example.servlet;
import jakarta.servlet.*;import jakarta.servlet.http.*;import java.io.*;import java.util.*;import java.net.URLDecoder;import java.nio.charset.StandardCharsets;import org.slf4j.*;import org.example.service.*;
public abstract class BaseServlet extends HttpServlet {
 protected final Logger log=LoggerFactory.getLogger(getClass());
 protected void service(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException{
 q.setCharacterEncoding("UTF-8");p.setCharacterEncoding("UTF-8");boolean existed=q.getSession(false)!=null;var session=q.getSession();log.info("{} {} session={}",q.getMethod(),q.getRequestURI(),existed);
 Map<String,String> params=new HashMap<>();q.getParameterMap().forEach((k,v)->params.put(k,v[0]));
 try{if(Set.of("PUT","PATCH").contains(q.getMethod())){String body=q.getReader().lines().reduce("",(a,b)->a+b);for(String pair:body.split("&")){String[] x=pair.split("=",2);if(x.length==2)params.put(URLDecoder.decode(x[0],StandardCharsets.UTF_8),URLDecoder.decode(x[1],StandardCharsets.UTF_8));}}q.setAttribute("params",params);
 synchronized(session){if(Set.of("/api/cart","/api/orders","/api/reviews").contains(q.getServletPath()) && session.getAttribute("userId")==null && !q.getMethod().equals("GET")){if(html(q))redirect(q,p,"/login");else text(p,401,"Login required");return;}String method=q.getMethod();if(method.equals("POST")&&params.containsKey("_method"))method=params.get("_method");switch(method){case "GET"->get(q,p);case "POST","PUT","PATCH","DELETE"->mutate(q,p,method);default->p.sendError(405);}}}catch(IllegalStateException e){log.error("Database operation failed",e);error(q,p,500,"Database operation failed");}catch(IllegalArgumentException e){error(q,p,400,e.getMessage()==null?"Invalid parameters":e.getMessage());}
 }
 protected abstract void get(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException;
 protected void mutate(HttpServletRequest q,HttpServletResponse p,String method)throws ServletException,IOException{p.sendError(405);}
 @SuppressWarnings("unchecked") protected String param(HttpServletRequest q,String k){return ((Map<String,String>)q.getAttribute("params")).get(k);}
 protected int id(HttpServletRequest q,String k){return Integer.parseInt(param(q,k));}
 protected String required(HttpServletRequest q,String k){String s=param(q,k);if(s==null||s.isBlank())throw new IllegalArgumentException();return s;}
 protected boolean html(HttpServletRequest q){String a=q.getHeader("Accept");return a!=null&&a.contains("text/html");}
 protected boolean ajax(HttpServletRequest q){return "XMLHttpRequest".equals(q.getHeader("X-Requested-With"));}
 protected int user(HttpServletRequest q){Object id=q.getSession().getAttribute("userId");if(id instanceof Integer i)return i;throw new IllegalArgumentException("Login required");}
 protected boolean admin(HttpServletRequest q){return Boolean.TRUE.equals(q.getSession().getAttribute("admin"));}
 protected void text(HttpServletResponse p,int code,String s)throws IOException{log.info("response=text status={}",code);p.setStatus(code);p.setContentType("text/plain;charset=UTF-8");p.getWriter().println(s);}
 protected void json(HttpServletResponse p,String s)throws IOException{log.info("response=json");p.setContentType("application/json;charset=UTF-8");p.getWriter().print(s);}
 protected void view(HttpServletRequest q,HttpServletResponse p,String page)throws ServletException,IOException{log.info("response=forward {}",page);q.getRequestDispatcher("/WEB-INF/jsp/"+page+".jsp").forward(q,p);}
 protected void redirect(HttpServletRequest q,HttpServletResponse p,String path)throws IOException{log.info("response=redirect {}",path);p.sendRedirect(q.getContextPath()+path);}
 protected void flash(HttpServletRequest q,String s){q.getSession().setAttribute("flash",s);}
 protected void error(HttpServletRequest q,HttpServletResponse p,int code,String s)throws ServletException,IOException{if(html(q)){p.setStatus(code);q.setAttribute("message",s);view(q,p,"error");}else text(p,code,s);}
 @SuppressWarnings("unchecked") protected <T> List<T> list(HttpServletRequest q,String key){var session=q.getSession();if(session.getAttribute(key)==null)session.setAttribute(key,new ArrayList<T>());return (List<T>)session.getAttribute(key);}
}
