package com.javarush.mashin.projectjstl.commands;

import com.javarush.mashin.projectjstl.entity.ROLE;
import com.javarush.mashin.projectjstl.dto.UserDTO;
import com.javarush.mashin.projectjstl.service.UserService;
import com.javarush.mashin.projectjstl.util.Urls;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class SignUp implements Command {

	private UserService userService;

	public SignUp(UserService userService) {
		this.userService = userService;
	}

	@Override
	public String doPost(HttpServletRequest req) {
		String username = req.getParameter("name");
		boolean userNameIsAlreadyExist = userService.checkUserName(username);
		if (userNameIsAlreadyExist) {
			req.setAttribute("sigUpError", "Username is already taken");
			return getView();
		}

		HttpSession session = req.getSession();
		String password = req.getParameter("password");
		String rawRole = req.getParameter("role");
		ROLE role = ROLE.valueOf(rawRole.toUpperCase());
		UserDTO userDTO = userService.addUser(username, password, role);
		session.setAttribute("user", userDTO);
		return "redirect:" + Urls.HOME;
	}
}
