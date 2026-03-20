package br.com.openlabs.todolist.filter;

import java.io.IOException;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import at.favre.lib.crypto.bcrypt.BCrypt;
import br.com.openlabs.todolist.user.IUserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class FilterTaskAuth extends OncePerRequestFilter {
    
    @Autowired
    private IUserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
    throws ServletException, IOException {


        var servletPath = request.getServletPath();

        // Pegar as informações de user e senha
        if(servletPath.contains("/tasks/")){

            var auth = request.getHeader("Authorization").substring(5).trim();

            // Converter auth
            String[] authDecoded = new String(Base64.getDecoder().decode(auth)).split(":");
            String userName = authDecoded[0];
            String password = authDecoded[1];
            
            // Validar se o user e senha estão validos
            var user = this.userRepository.findByUsername(userName);
            if(user == null){
                response.sendError(401);
            }else{
                var passwordVerify = BCrypt.verifyer().verify(password.toCharArray(), user.getPassword());
                if(passwordVerify.verified){
                    request.setAttribute("userId", user.getId());
                    filterChain.doFilter(request, response);
                }else{
                    response.sendError(401);
                }
            }
        } else {
            filterChain.doFilter(request, response);
        }
    } 
}
