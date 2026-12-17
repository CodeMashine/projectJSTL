package com.javarush.mashin.projectjstl.commands;

import com.javarush.mashin.projectjstl.dto.UserDTO;
import com.javarush.mashin.projectjstl.service.UserService;
import com.javarush.mashin.projectjstl.util.Urls;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.Optional;

public class LogIn implements Command {
	private UserService userService;

	public LogIn(UserService userService) {
		this.userService = userService;
	}

	@Override
	public String doPost(HttpServletRequest req) {
		HttpSession session = req.getSession();
		String username = req.getParameter("name");
		String password = req.getParameter("password");

		Optional<UserDTO> userDtoOpt = userService.authenticate(username, password);

		if (userDtoOpt.isEmpty()) {
			req.setAttribute("logInError", "Invalid username or password");
			return getView();
		}
		session.setAttribute("user", userDtoOpt.get());
		return "redirect:" + Urls.HOME;

	}
}
