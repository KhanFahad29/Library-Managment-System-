
package com.library.service;

import com.library.dao.MemberDAO;
import com.library.model.Member;

import java.util.ArrayList;

public class MemberService {

    private MemberDAO memberDAO;

    public MemberService() {
        memberDAO = new MemberDAO();
    }

    // Add new member
    public boolean addMember(Member member) {

        if (member.getName() == null || member.getName().trim().isEmpty()) {
            System.out.println("Member name is required!");
            return false;
        }

        if (member.getEmail() == null || member.getEmail().trim().isEmpty()) {
            System.out.println("Email is required!");
            return false;
        }

        if (member.getPhone() == null || member.getPhone().trim().isEmpty()) {
            System.out.println("Phone number is required!");
            return false;
        }

        return memberDAO.addMember(member);
    }

    // Get all members
    public ArrayList<Member> getAllMembers() {
        return memberDAO.getAllMembers();
    }

    // Search member
    public ArrayList<Member> searchMember(String keyword) {
        return memberDAO.searchMember(keyword);
    }

    // Update member
    public boolean updateMember(Member member) {
        return memberDAO.updateMember(member);
    }

    // Delete member
    public boolean deleteMember(int id) {
        return memberDAO.deleteMember(id);
    }
}

