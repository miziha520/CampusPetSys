package com.campus.campuspetsys.service.impl;

import com.campus.campuspetsys.constant.UserRole;
import com.campus.campuspetsys.entity.User;
import com.campus.campuspetsys.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Collections;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userService.findByUsername(username);
        if (user == null || user.getStatus() != 1) {
            throw new UsernameNotFoundException("用户不存在或已被禁用");
        }
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(UserRole.ROLE_PREFIX + user.getRole().toUpperCase());
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(authority)
        );
    }
}