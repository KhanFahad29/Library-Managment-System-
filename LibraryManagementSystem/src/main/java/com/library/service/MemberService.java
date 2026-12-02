package com.library.service;

import com.library.dao.MemberDAO;
import com.library.model.Member;

import java.util.ArrayList;

public class MemberService {

    private final MemberDAO memberDAO;

    public MemberService() {
        memberDAO = new MemberDAO();
    }

    public boolean addMember(Member member) {
        if (member.getName() == null || member.getName().isBlank()
                || member.getEmail() == null || member.getEmail().isBlank()
                || member.getPhone() == null || member.getPhone().isBlank()) {
            return false;
        }

        return memberDAO.addMember(member);
    }

    public ArrayList<Member> getAllMembers() {
        return memberDAO.getAllMembers();
    }

    public ArrayList<Member> searchMember(String keyword) {
        return memberDAO.searchMember(keyword);
    }

    public boolean updateMember(Member member) {
        return memberDAO.updateMember(member);
    }

    public boolean deleteMember(int id) {
        return memberDAO.deleteMember(id);
    }
}