package org.example.servlet;
import jakarta.servlet.*;import jakarta.servlet.http.*;import java.io.*;import java.util.*;import org.example.service.*;
public class CartServlet extends BaseServlet {
 protected void get(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException{if(q.getSession().getAttribute("userId")==null){redirect(q,p,"/login");return;}List<Integer> cart=CartService.all(user(q));q.getSession().setAttribute("cart",cart);if(ajax(q))json(p,cart.toString());else if(html(q)){q.setAttribute("cart",cart);view(q,p,"cart");}else text(p,200,cart.toString());}
protected void mutate(HttpServletRequest q,HttpServletResponse p,String method)throws ServletException,IOException{List<Integer> cart;int id=id(q,"productId");boolean ok;if(method.equals("POST"))ok=CartService.add(user(q),id);else if(method.equals("DELETE"))ok=CartService.remove(user(q),id);else{p.sendError(405);return;}cart=CartService.all(user(q));q.getSession().setAttribute("cart",cart);if(!ok){error(q,p,404,"Product not found");return;}if(ajax(q))json(p,cart.toString());else{flash(q,"Cart updated");redirect(q,p,"/api/cart");}}
}
