package com.sts.sevice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sts.entity.User;
import com.sts.repository.MyRepository;
@Service
public class MyServiceImp implements MyService {

	@Autowired
	private MyRepository mr;
	@Override
	public User addUser(User user) {
		return mr.save(user);
	}

}
