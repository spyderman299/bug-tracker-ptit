package com.example.demo.model.mapper;

import com.example.demo.entity.User;
import com.example.demo.entity.Member;
import com.example.demo.model.dto.UserDto;
import com.example.demo.model.request.CreateUserReq;

public class UserMapper {

    public static UserDto toUserDto(User user, Member member) {
        UserDto tmp = new UserDto();
        tmp.setId(user.getId());
        tmp.setEmail(user.getEmail());
        tmp.setRole(user.getRole()); // vai trò hệ thống: ADMIN | USER
        if (member != null) {
            tmp.setName(member.getFullName());
            tmp.setPhone(member.getPhone());
            tmp.setAvatar(member.getAvatar());
        }
        return tmp;
    }

    // Mật khẩu sẽ được hash ở tầng service (PasswordEncoder), không hash ở đây.
    public static User toUser(CreateUserReq req) {
        User user = new User();
        user.setEmail(req.getEmail());
        user.setRole("USER"); // đăng ký mới luôn là USER
        return user;
    }

    public static Member toMember(CreateUserReq req, Integer userId) {
        Member member = new Member();
        member.setUserId(userId);
        member.setFullName(req.getName());
        member.setPhone(req.getPhone());
        return member;
    }
}