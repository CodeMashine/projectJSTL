package com.javarush.mashin.projectjstl.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="played_games")
@NoArgsConstructor
@Getter
@Setter

public class PlayedGamesEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

//	@JoinColumn(name = "user")
//	@ManyToOne()
//	private UserEntity user;
//
	@Column(name = "user_id")
	private int userId;

	@Column(name="game_win")
	private int win = 0;

	@Column(name="game_lose")
	private int lose = 0;

	@Column(name="game_played")
	private int gamePlayed;

}
