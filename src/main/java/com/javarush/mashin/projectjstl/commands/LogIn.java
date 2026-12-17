package com.javarush.mashin.projectjstl.commands;

import com.javarush.mashin.projectjstl.dto.UserDTO;
import com.javarush.mashin.projectjstl.service.UserService;
import com.javarush.mashin.projectjstl.util.Urls;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class LogIn implements Command {
	private UserService userService;

	public LogIn(UserService userService) {
		this.userService = userService;
	}




	//какая то странная логика , я сначала делаю проверяю пароль и логин в фильтре и складываю в случае успеха ид юзера ,
	// тут опять иду в базу за ним же....
	@Override
	public String doPost(HttpServletRequest req) {
		HttpSession session = req.getSession();
		Integer userId = (Integer) session.getAttribute("loginId");
		UserDTO userDTO = userService.getUserDTO(userId);
		session.setAttribute("user", userDTO);
		return "redirect:" + Urls.HOME;
	}
}
