package com.javarush.mashin.projectjstl.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Formula;

@Entity
@Table(name = "played_games")
@NoArgsConstructor
@Getter
@Setter

public class PlayedGamesEntity {
	@Id
	@Column(name = "user_id")
	private Integer userId;

	@Column(name = "game_win")
	private int win = 0;

	@Column(name = "game_lose")
	private int lose = 0;

	// variant
//	@Formula("game_win + game_lose")
//	private int playedGames;

	// llm says this work faster then formula
	public int getGamesPlayed() {
		return getLose() + getWin();
	}
}
