package com.javarush.mashin.projectjstl.config;

import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BeanFactory {
	private BeanFactory() {
		throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
	}

	private static final Map<Class<?>, Object> BEAN_MAP = new ConcurrentHashMap<>();

	public static <T> T getBean(Class<T> clazz) {

		if (!BEAN_MAP.containsKey(clazz)) {
			createBean(clazz);
		}
		return clazz.cast(BEAN_MAP.get(clazz));
	}

	private static synchronized void createBean(Class<?> clazz) {
		if (BEAN_MAP.containsKey(clazz)) {
			return;
		}
		Constructor<?> constructor = clazz.getConstructors()[0];
		constructor.setAccessible(true);
		Class<?>[] parameterTypes = constructor.getParameterTypes();
		Object[] parameters = new Object[parameterTypes.length];
		for (int i = 0; i < parameterTypes.length; i++) {
			parameters[i] = getBean(parameterTypes[i]);
		}
		try {
			BEAN_MAP.put(clazz, constructor.newInstance(parameters));
		} catch (InvocationTargetException | InstantiationException | IllegalAccessException e) {
			throw new ProjectJSTLException("Create bean exception", e);
		}
	}


}
