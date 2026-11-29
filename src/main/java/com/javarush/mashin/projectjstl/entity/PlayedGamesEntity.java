package com.javarush.mashin.projectjstl.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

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

	public int getGamesPlayed() {
		return getLose() + getWin();
	}
}
