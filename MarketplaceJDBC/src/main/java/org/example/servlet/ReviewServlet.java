package org.example.servlet;
import jakarta.servlet.*;import jakarta.servlet.http.*;import java.io.*;import java.util.*;import org.example.service.*;
public class ReviewServlet extends BaseServlet {
 protected void get(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException{q.setAttribute("reviews",ReviewService.all());view(q,p,"reviews");}
protected void mutate(HttpServletRequest q,HttpServletResponse p,String method)throws ServletException,IOException{if(method.equals("POST")){int id=ReviewService.add(user(q),id(q,"productId"),required(q,"text"),param(q,"rating")==null?5:id(q,"rating"));if(id<0){error(q,p,404,"Product not found");return;}flash(q,"Review added");redirect(q,p,"/api/reviews#review-"+id);}else if(method.equals("DELETE")){if(!admin(q)){error(q,p,403,"Moderator login required");return;}if(!ReviewService.remove(id(q,"id"))){error(q,p,404,"Review not found");return;}flash(q,"Review deleted");redirect(q,p,"/api/reviews");}else p.sendError(405);}
}
