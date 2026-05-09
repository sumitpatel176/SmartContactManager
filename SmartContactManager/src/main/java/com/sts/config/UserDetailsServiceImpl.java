package com.sts.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.sts.entity.User;
import com.sts.repository.MyRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	@Autowired
	private MyRepository mr;
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		User user = mr.getUserByUserName(username);
		if(user == null) {
			throw new UsernameNotFoundException("could not found user !!");
		}
		
		CustomUserDetails customUserDetails  = new CustomUserDetails (user);
		return customUserDetails ;
	}

}
