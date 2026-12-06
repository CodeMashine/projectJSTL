package com.javarush.mashin.projectjstl.filter;

import com.javarush.mashin.projectjstl.config.BeanFactory;
import com.javarush.mashin.projectjstl.service.UserService;
import com.javarush.mashin.projectjstl.util.Urls;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebFilter({Urls.SIGNUP})
public class CreateUserFilter extends HttpFilter {
	private UserService userService = BeanFactory.getBean(UserService.class);

	@Override
	protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException,
			ServletException {
		if (req.getMethod().equals("GET")) {
			chain.doFilter(req, res);
		} else {
			String username = req.getParameter("name");
			boolean userNameIsAlreadyExist = userService.checkUserName(username);
			if (userNameIsAlreadyExist) {
				res.sendRedirect(Urls.LOGIN);
			} else {
				chain.doFilter(req, res);
			}
		}
	}
}
