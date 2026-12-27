package org.example.servlet;
import jakarta.servlet.*;import jakarta.servlet.http.*;import java.io.*;import java.util.*;import org.example.service.*;
public class UserServlet extends BaseServlet {
 protected void get(HttpServletRequest q,HttpServletResponse p)throws ServletException,IOException{int id=id(q,"id");var user=UserService.get(id);if(user==null){error(q,p,404,"User not found");return;}q.setAttribute("user",user);q.setAttribute("id",id);if(html(q))view(q,p,"user-profile");else text(p,200,user.toString());}
protected void mutate(HttpServletRequest q,HttpServletResponse p,String method)throws ServletException,IOException{int id=id(q,"id");boolean ok;if(method.equals("PUT"))ok=UserService.update(id,required(q,"name"),required(q,"email"),null);else if(method.equals("PATCH")){String status=required(q,"status");if(!Set.of("active","blocked").contains(status))throw new IllegalArgumentException();ok=UserService.update(id,null,null,status);}else{p.sendError(405);return;}if(!ok){error(q,p,404,"User not found");return;}flash(q,"Profile updated");redirect(q,p,"/api/users?id="+id);}
}
