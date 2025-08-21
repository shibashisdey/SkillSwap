package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.model.Skill;

import java.util.List;

public interface AdminService {

    List<User> getAllUsers();

    User updateUserStatus(Long id, boolean enabled);

    void deleteUser(Long id);

    List<Skill> getAllSkills();

    Skill verifySkill(Long id, boolean verified);

    Skill setSkillCreditCost(Long id, int creditCost);
}
