package org.example.servlet;
import jakarta.servlet.*;import jakarta.servlet.http.*;import java.io.*;import java.util.*;import org.example.service.*;
public class CartServlet extends BaseServlet {
 protected void get(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException{List<Integer> cart=list(q,"cart");if(ajax(q))json(p,cart.toString());else if(html(q)){q.setAttribute("cart",cart);view(q,p,"cart");}else text(p,200,cart.toString());}
protected void mutate(HttpServletRequest q,HttpServletResponse p,String method)throws ServletException,IOException{List<Integer> cart=list(q,"cart");int id=id(q,"productId");boolean ok;if(method.equals("POST"))ok=CartService.add(cart,id);else if(method.equals("DELETE"))ok=CartService.remove(cart,id);else{p.sendError(405);return;}if(!ok){error(q,p,404,"Product not found");return;}if(ajax(q))json(p,cart.toString());else{flash(q,"Cart updated");redirect(q,p,"/api/cart");}}
}
