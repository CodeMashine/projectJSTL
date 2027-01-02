package com.javarush.mashin.projectjstl.config;

import com.javarush.mashin.projectjstl.entity.GameInProgressEntity;
import com.javarush.mashin.projectjstl.entity.PlayedGamesEntity;
import com.javarush.mashin.projectjstl.entity.QuestEntity;
import com.javarush.mashin.projectjstl.entity.UserEntity;
import com.javarush.mashin.projectjstl.entity.UserEntityWithStat;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class MyHibernate {
	private final SessionFactory sessionFactory;
	private ApplicationProperties applicationProperties;

	public MyHibernate() {
		this.applicationProperties = BeanFactory.getBean(ApplicationProperties.class);
		Configuration configuration = new Configuration();
		configuration.addProperties(applicationProperties);
		configuration.addAnnotatedClass(UserEntity.class);
		configuration.addAnnotatedClass(UserEntityWithStat.class);
		configuration.addAnnotatedClass(QuestEntity.class);
		configuration.addAnnotatedClass(PlayedGamesEntity.class);
		configuration.addAnnotatedClass(GameInProgressEntity.class);
		sessionFactory = configuration.buildSessionFactory();
	}

	public Session getSession() {
		Session session = sessionFactory.openSession();
		return session;
	}

	public void close() {
		sessionFactory.close();
	}
}
