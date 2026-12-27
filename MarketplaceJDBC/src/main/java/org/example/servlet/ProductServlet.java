package org.example.servlet;
import jakarta.servlet.*;import jakarta.servlet.http.*;import java.io.*;import java.util.*;import org.example.service.*;
public class ProductServlet extends BaseServlet {
 protected void get(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException{var products=ProductService.all();if(html(q)){q.setAttribute("products",products);view(q,p,"products");}else{StringBuilder b=new StringBuilder();products.forEach((id,name)->b.append(id).append(": ").append(name).append("\n"));text(p,200,b.toString());}}
protected void mutate(HttpServletRequest q,HttpServletResponse p,String method)throws ServletException,IOException{if(!method.equals("POST")){p.sendError(405);return;}int id=ProductService.add(required(q,"name"));flash(q,"Product added: "+id);redirect(q,p,"/api/products");}
}
