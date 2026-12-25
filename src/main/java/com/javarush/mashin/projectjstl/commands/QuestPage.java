package com.javarush.mashin.projectjstl.commands;

import com.javarush.mashin.projectjstl.dto.QuestDTO;
import com.javarush.mashin.projectjstl.dto.QuestionDTO;
import com.javarush.mashin.projectjstl.dto.UserDTO;
import com.javarush.mashin.projectjstl.service.GameService;
import com.javarush.mashin.projectjstl.service.QuestService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.hibernate.Session;

import java.util.Objects;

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
		Integer questId = getOrDefaultQuestId(req);
		Integer currentQuestId = (Integer) session.getAttribute("currentQuestId");

		if (Objects.equals(questId, currentQuestId)) {
			doNextStep(questId, req, session);
		} else {
			startNewQuest(questId, req, session);
		}
		return getView();
	}

	private void doNextStep(Integer questId, HttpServletRequest req, HttpSession session) {
		UserDTO user = (UserDTO) session.getAttribute("user");
		String nextStep = getOrDefaultQuestStep(questId, req);
		String previousStep = (String) session.getAttribute("previousStep");

//		QuestDTO quest = questService.getQuest(questId);
		QuestDTO quest = (QuestDTO) session.getAttribute("questDTO");
		QuestionDTO currentQuestion = quest.getQuestion(nextStep);

		if (!nextStep.equals(previousStep)) {
			gameService.step(quest, currentQuestion, user);
			session.setAttribute("previousStep", nextStep);
		}
		saveDataToReq(req, quest, questId, quest.getQuestName(), currentQuestion);
	}

	private void startNewQuest(Integer questId, HttpServletRequest req, HttpSession session) {
		session.setAttribute("currentQuestId", questId);
		session.removeAttribute("previousStep");
		QuestDTO quest = questService.getQuest(questId);
//		String currentQuestionId = getOrDefaultQuestStep(questId,req);
		String currentQuestionId = getOrDefaultQuestStep(quest, req);
		QuestionDTO currentQuestion = quest.getQuestion(currentQuestionId);
		saveDataToReq(req, quest, questId, quest.getQuestName(), currentQuestion);
	}

	private void saveDataToReq(HttpServletRequest req, QuestDTO questDTO, Integer questId, String questName,
							   QuestionDTO currentQuestion) {
		HttpSession session = req.getSession();
		session.setAttribute("questDTO", questDTO);
		req.setAttribute("questId", questId);
		req.setAttribute("questName", questName);
		req.setAttribute("currentQuestion", currentQuestion);
	}

	private String getOrDefaultQuestStep(Integer questId, HttpServletRequest req) {
		String currentStep = req.getParameter("nextStep");
		if (currentStep == null) {
			return getFirstStep(questId);
		}
		return currentStep;
	}

	private String getFirstStep(Integer questId) {
		return questService.getQuestFirstStep(questId);
	}

	private String getOrDefaultQuestStep(QuestDTO quest, HttpServletRequest req) {
		String currentStep = req.getParameter("nextStep");
		if (currentStep == null) {
			return quest.getFirstQuestionId();
		}
		return currentStep;
	}


	private Integer getOrDefaultQuestId(HttpServletRequest req) {
		String rawQuestId = req.getParameter("questId");
		if (rawQuestId == null || rawQuestId.isEmpty()) {
			return questService.getFirstId();
		}
		try {
			return Integer.valueOf(rawQuestId);
		} catch (NumberFormatException e) {
			return questService.getFirstId();
		}
	}
}
