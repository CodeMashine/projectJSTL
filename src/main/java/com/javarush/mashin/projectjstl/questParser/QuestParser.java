package com.javarush.mashin.projectjstl.questParser;

import com.javarush.mashin.projectjstl.dto.QuestionDTO;

import java.util.Map;

public interface QuestParser {
	Map<String, QuestionDTO> getQuest(String questName);
}
