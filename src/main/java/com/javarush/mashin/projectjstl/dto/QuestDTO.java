package com.javarush.mashin.projectjstl.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class QuestDTO {
	private int questId;
	private String authorName;
	private String questName;
	private Map<String, QuestionDTO> quest = new LinkedHashMap<>();

	public QuestionDTO getQuestion(String stepId) {
		if (stepId == null) {
			stepId = getFirstQuestionId();
		}

		QuestionDTO question = quest.get(stepId);
		return question;
	}

	public String getFirstQuestionId() {
		return quest.keySet().iterator().next();
	}

	public QuestionDTO getFirstQuestion() {
		return getQuestion(getFirstQuestionId());
	}
}
