package com.javarush.mashin.projectjstl.commands;

import com.javarush.mashin.projectjstl.config.BeanFactory;
import com.javarush.mashin.projectjstl.dto.UserDTO;
import com.javarush.mashin.projectjstl.service.QuestService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.Map;

public class Home implements Command {
	private QuestService questService;

	public Home(QuestService questService) {
		this.questService = questService;
	}

	@Override
	public String doGet(HttpServletRequest req) {
		HttpSession session = req.getSession();
		UserDTO userDTO = (UserDTO)session.getAttribute("user");

		if (userDTO != null) {
			Map<Integer, String[]> quests = questService.getAllQuests();
			req.setAttribute("quests", quests);
		}
		return getView();
	}
}
