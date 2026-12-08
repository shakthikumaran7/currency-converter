package com.shakthi.converter.filter;

import com.shakthi.converter.entity.AppUser;
import com.shakthi.converter.repository.AppUserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
@Order(1)
public class ApiKeyFilter extends OncePerRequestFilter {
    private final AppUserRepository userRepository;

    public ApiKeyFilter(AppUserRepository userRepository){
        this.userRepository = userRepository;
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException{
        //System.out.println("Filter hit: " + request.getRequestURI());

        String key = request.getHeader("X-API-Key");
        Optional<AppUser> user = (key == null) ? Optional.empty() : userRepository.findByApiKey(key);
        if(key == null || user.isEmpty()){
            response.setStatus(401);
            response.getWriter().write("Invalid or missing API key");
        }else{
            request.setAttribute("userId", user.get().getId());
            chain.doFilter(request, response);
        }

    }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request){
        return request.getRequestURI().startsWith("/h2-console");
    }
}
