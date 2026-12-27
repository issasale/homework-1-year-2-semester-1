package org.example.servlet;
import jakarta.servlet.*;import jakarta.servlet.http.*;import java.io.*;import java.util.*;import org.example.service.*;
public class OrderServlet extends BaseServlet {
 protected void get(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException{if(q.getSession().getAttribute("userId")==null){redirect(q,p,"/login");return;}List<OrderService.Order> orders=OrderService.all(user(q));q.setAttribute("orders",orders);if(html(q))view(q,p,"orders");else text(p,200,orders.toString());}
protected void mutate(HttpServletRequest q,HttpServletResponse p,String method)throws ServletException,IOException{if(!method.equals("POST")){p.sendError(405);return;}var order=OrderService.create(user(q));if(order==null){error(q,p,400,"Cart is empty");return;}q.getSession().setAttribute("cart",CartService.all(user(q)));q.getSession().setAttribute("lastOrder",order);if(ajax(q))json(p,"{\"id\":"+order.id()+"}");else{flash(q,"Order created: "+order.id());redirect(q,p,"/api/orders");}}
}
