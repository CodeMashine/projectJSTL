package com.javarush.mashin.projectjstl.controllers;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class MyHibernate {
	private final SessionFactory sessionFactory;

	public MyHibernate() {
		sessionFactory = new Configuration().configure().buildSessionFactory();
	}

	public Session getSession() {
		Session session = sessionFactory.openSession();
		return session;
	}

	public void close() {
		sessionFactory.close();
	}

}
