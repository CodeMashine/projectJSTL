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

	public void step(QuestDTO quest, QuestionDTO currentQuestion, UserDTO userDTO) {
		int questId = quest.getQuestId();
		String stepId = currentQuestion.getId();

		if (currentQuestion.isLose()) {
			userService.addLoseGame(userDTO, questId);
		} else if (currentQuestion.isWin()) {
			userService.addWinGame(userDTO, questId);
		} else {
			userService.setGameInProgress(userDTO , questId, stepId);
		}
	}

}
