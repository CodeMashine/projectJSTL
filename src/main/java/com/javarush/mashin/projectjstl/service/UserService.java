package com.javarush.mashin.projectjstl.service;

import com.javarush.mashin.projectjstl.config.MyHibernate;
import com.javarush.mashin.projectjstl.entity.GameInProgressEntity;
import com.javarush.mashin.projectjstl.entity.PlayedGamesEntity;
import com.javarush.mashin.projectjstl.entity.ROLE;
import com.javarush.mashin.projectjstl.dto.UserDTO;
import com.javarush.mashin.projectjstl.entity.UserEntity;
import com.javarush.mashin.projectjstl.entity.UserEntityWithStat;
import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;
import com.javarush.mashin.projectjstl.intefaces.WinLoseCounter;
import com.javarush.mashin.projectjstl.repository.UserRepositoryHibernate;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.MutationQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class UserService {
	private UserRepositoryHibernate userRepository;
	private MyHibernate myHibernate;

	public UserService(UserRepositoryHibernate userRepository, MyHibernate myHibernate) {
		this.userRepository = userRepository;
		this.myHibernate = myHibernate;
	}

	public UserDTO addUser(String username, String password, ROLE role) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				UserEntityWithStat user = userRepository.createUser(session, username, password, role);
				transaction.commit();
				return getDTOFromUserEntityWithStat(user);
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public void addLoseGame(UserDTO userDTO, int questId) {
		addWinLoseGame(userDTO, questId, false);
	}

	public void addWinGame(UserDTO userDTO, int questId) {
		addWinLoseGame(userDTO, questId, true);
	}

	private void addWinLoseGame(UserDTO userDTO, int questId, boolean isWin) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				int userId = userDTO.getId();
				UserEntityWithStat userEntityWithStat = userRepository.getById(session, userId);
				PlayedGamesEntity playedGames = userEntityWithStat.getPlayedGames();
				winLoseGameHandler(playedGames, isWin);
				Map<Integer, GameInProgressEntity> gameInProgressMap = userEntityWithStat.getGameInProgressMap();
				gameInProgressMap.remove(questId);
				transaction.commit();
				winLoseGameHandler(userDTO, isWin);
				userDTO.getGamesInProgress()
						.remove(questId);
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	private void winLoseGameHandler(WinLoseCounter counter, boolean isWin) {
		if (isWin) {
			counter.addWin();
		} else {
			counter.addLose();
		}
	}

	public void setGameInProgress(UserDTO userDTO, int questId, String stepId) {
		int userId = userDTO.getId();
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				int updated = session.createMutationQuery("""
								update GameInProgressEntity g set g.stepId = :stepId where g.user.id = :userId and g
								.questId = :questId 
								""")
						.setParameter("stepId", stepId)
						.setParameter("userId", userId)
						.setParameter("questId", questId)
						.executeUpdate();

				if (updated == 0) {
					UserEntityWithStat userEntityWithStat = session.getReference(UserEntityWithStat.class, userId);
					GameInProgressEntity gameInProgressEntity = GameInProgressEntity.builder()
							.user(userEntityWithStat)
							.questId(questId)
							.stepId(stepId)
							.build();
					session.persist(gameInProgressEntity);
				}
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
		userDTO.addGameInProgress(questId, stepId);
	}

	public Optional<UserDTO> authenticate(String username, String password) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				Optional<UserEntityWithStat> userOpt = userRepository.getByName(session, username);
				Optional<UserDTO> userDto = userOpt.filter(user -> user.getPassword()
								.equals(password))
						.map(user -> getDTOFromUserEntityWithStat(user));
				transaction.commit();
				return userDto;
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public boolean checkUserName(String username) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				Optional<UserEntityWithStat> userOpt = userRepository.getByName(session, username);
				transaction.commit();
				return userOpt.map(user -> user.getName()
								.equals(username))
						.orElse(false);
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public List<UserDTO> getAllUsersDTO() {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				List<UserDTO> userDTOList = new ArrayList<>();
				List<UserEntityWithStat> userEntities = userRepository.getAll(session);
				for (UserEntityWithStat uews : userEntities) {
					userDTOList.add(getDTOFromUserEntityWithStat(uews));
				}
				transaction.commit();
				return userDTOList;
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public UserDTO getUserDTO(int userId) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				UserEntityWithStat user = userRepository.getById(session, userId);
				transaction.commit();
				return getDTOFromUserEntityWithStat(user);
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	private UserDTO getDTOFromUserEntityWithStat(UserEntityWithStat uews) {
		UserDTO userDTO = new UserDTO();
		userDTO.setId(uews.getId());
		userDTO.setRole(uews.getRole());
		userDTO.setName(uews.getName());
		userDTO.setGameLoss(uews.getPlayedGames()
				.getLose());
		userDTO.setGameWin(uews.getPlayedGames()
				.getWin());

		var gips = uews.getGameInProgressMap();

		for (GameInProgressEntity gip : gips.values()) {
			userDTO.addGameInProgress(gip.getQuestId(), gip.getStepId());
		}

		return userDTO;
	}

	public void deleteUser(int userId) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				userRepository.deleteUser(session, userId);
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public Integer updateUser(int id, String username) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				int res = userRepository.updateUser(session, id, username);
				transaction.commit();
				return res;
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}
}
