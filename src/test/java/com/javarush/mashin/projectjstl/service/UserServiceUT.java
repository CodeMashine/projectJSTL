package com.javarush.mashin.projectjstl.service;

import com.javarush.mashin.projectjstl.config.MyHibernate;
import com.javarush.mashin.projectjstl.dto.UserDTO;
import com.javarush.mashin.projectjstl.entity.PlayedGamesEntity;
import com.javarush.mashin.projectjstl.entity.ROLE;
import com.javarush.mashin.projectjstl.entity.UserEntityWithStat;
import com.javarush.mashin.projectjstl.repository.UserRepositoryHibernate;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class UserServiceUT {
	@Mock
	private UserRepositoryHibernate userRepository;
	@Mock
	private MyHibernate myHibernate;
	@Mock
	Session session;
	@Mock
	Transaction transaction;
	@InjectMocks
	private UserService userService;

	private final String USER_NAME = "userName";
	private final String PASSWORD = "userName";
	private final ROLE TEST_ROLE = ROLE.ADMIN;

	@BeforeEach()
	public void init() {
		when(myHibernate.getSession()).thenReturn(session);
		when(session.beginTransaction()).thenReturn(transaction);
	}

	@Test
	public void successAddUser() {
		UserDTO userDTOTest = UserDTO.builder()
				.id(1)
				.name(USER_NAME)
				.role(TEST_ROLE)
				.gameLoss(0)
				.gameWin(0)
				.gamesInProgress(new HashMap<>())
				.build();


		PlayedGamesEntity playedGamesEntity = PlayedGamesEntity.builder()
				.lose(0)
				.win(0)
				.build();


		when(userRepository.createUser(session, USER_NAME, PASSWORD, TEST_ROLE)).thenReturn(UserEntityWithStat.builder()
				.id(1)
				.name(USER_NAME)
				.role(TEST_ROLE)
				.playedGames(playedGamesEntity)
				.gameInProgressMap(new HashMap<>())
				.build());


		UserDTO userDTO = userService.addUser(USER_NAME, PASSWORD, TEST_ROLE);
		assertEquals(userDTOTest.getName(), userDTO.getName());
		assertEquals(userDTOTest.getId(), userDTO.getId());

		verify(transaction).commit();
		verify(transaction, never()).rollback();
		verify(session).close();
	}



}