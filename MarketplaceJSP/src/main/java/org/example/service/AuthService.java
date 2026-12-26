package org.example.service;
import java.util.*;
public class AuthService {public static boolean authenticate(String login,String password){return "admin".equals(login)&&"secret".equals(password);}}
