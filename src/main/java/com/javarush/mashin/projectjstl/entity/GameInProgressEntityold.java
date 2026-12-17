package com.javarush.mashin.projectjstl.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "game_in_progress")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter

public class GameInProgressEntityold
{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "user_id")
	private int userId;

	@Column(name = "quest_id")
	private int questId;

	@Column(name = "step_id")
	private String stepId;
}
