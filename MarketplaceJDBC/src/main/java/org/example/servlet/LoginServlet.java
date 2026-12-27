package org.example.servlet;
import jakarta.servlet.*;import jakarta.servlet.http.*;import java.io.*;import java.util.*;import org.example.service.*;
public class LoginServlet extends BaseServlet {
 protected void get(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException{if(q.getServletPath().equals("/logout")){q.getSession().invalidate();redirect(q,p,"/login");}else view(q,p,"login");}
protected void mutate(HttpServletRequest q,HttpServletResponse p,String method)throws ServletException,IOException{if(!method.equals("POST")){p.sendError(405);return;}if(q.getServletPath().equals("/logout")){q.getSession().invalidate();redirect(q,p,"/login");return;}var account=AuthService.login(param(q,"login"),param(q,"password"));if(account!=null){q.changeSessionId();q.getSession().setAttribute("admin",account.manager());q.getSession().setAttribute("userId",account.id());redirect(q,p,account.manager()?"/api/admin/stats":"/api/products");}else{p.setStatus(401);q.setAttribute("message","Invalid credentials");view(q,p,"login");}}
}
