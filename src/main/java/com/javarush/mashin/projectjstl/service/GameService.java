package com.javarush.mashin.projectjstl.service;

import com.javarush.mashin.projectjstl.dto.QuestDTO;
import com.javarush.mashin.projectjstl.dto.QuestionDTO;
import com.javarush.mashin.projectjstl.dto.UserDTO;

import java.util.Map;

public class GameService {
	private UserService userService;

	public GameService(UserService userService) {
		this.userService = userService;
	}

	public void step(QuestDTO quest, QuestionDTO currentQuestion, UserDTO user) {
		int userId = user.getId();
		int questID = quest.getQuestId();
		Map<Integer, String> gip = user.getGamesInProgress();
		userService.setGameInProgress(userId, questID, currentQuestion.getId());
		gip.put(questID, currentQuestion.getId());
		if (currentQuestion.isLose()) {
			userService.addLoseGame(user, questID);
			gip.remove(questID);
		} else if (currentQuestion.isWin()) {
			userService.addWinGame(user, questID);
			gip.remove(questID);
		}
	}

}
