package com.javarush.mashin.projectjstl.commands;

import com.javarush.mashin.projectjstl.dto.QuestDTO;
import com.javarush.mashin.projectjstl.dto.QuestionDTO;
import com.javarush.mashin.projectjstl.dto.UserDTO;
import com.javarush.mashin.projectjstl.service.GameService;
import com.javarush.mashin.projectjstl.service.QuestService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class QuestPage implements Command {
	private QuestService questService;
	private GameService gameService;

	public QuestPage(QuestService questService, GameService gameService) {
		this.questService = questService;
		this.gameService = gameService;
	}

	@Override
	public String doGet(HttpServletRequest req) {
		HttpSession session = req.getSession();
		UserDTO user = (UserDTO) session.getAttribute("user");

		Integer questId = getOrDefaultQuestId(req);
		Integer currentQuestId = (Integer) session.getAttribute("currentQuestId");
		if (questId != currentQuestId) {

		}

		String nextStep = getOrDefaultQuestStep(req);
		String previousStep = (String) session.getAttribute("previousStep");

		QuestDTO quest = questService.getQuest(questId);
		QuestionDTO currentQuestion = quest.getQuestion(nextStep);

		if (!nextStep.equals(previousStep)) {
			gameService.step(quest, currentQuestion, user);
			session.setAttribute("previousStep", nextStep);
		}

		req.setAttribute("questId", questId);
		req.setAttribute("questName", quest.getQuestName());
		req.setAttribute("currentQuestion", currentQuestion);

		return getView();
	}

	private String getOrDefaultQuestStep(HttpServletRequest req) {
		String currentStep = req.getParameter("nextStep");
		if (currentStep == null) {
			currentStep = "2";
		}
		return currentStep;
	}

	private Integer getOrDefaultQuestId(HttpServletRequest req) {
		String rawQuestId = req.getParameter("questId");
		if (rawQuestId == null || rawQuestId.isEmpty()) {
			return 1;
		}
		try {
			Integer questName = Integer.valueOf(rawQuestId);
			return questName;
		} catch (NumberFormatException e) {
			return 1;
		}

	}
}
