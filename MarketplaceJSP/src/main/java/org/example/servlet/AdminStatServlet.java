package org.example.servlet;
import jakarta.servlet.*;import jakarta.servlet.http.*;import java.io.*;import java.util.*;import org.example.service.*;
public class AdminStatServlet extends BaseServlet {
 protected void get(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException{if(!admin(q)){redirect(q,p,"/login");return;}int users=UserService.count(),products=ProductService.count();if(ajax(q))json(p,"{\"users\":"+users+",\"products\":"+products+"}");else{q.setAttribute("users",users);q.setAttribute("products",products);view(q,p,"admin-stats");}}

}
