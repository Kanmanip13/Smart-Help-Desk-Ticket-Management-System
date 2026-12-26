package com.helpdesk.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.helpdesk.model.Login;
import com.helpdesk.util.DBConnection;

public class LoginDAOImpl implements LoginDAO {

    @Override
    public Login login(String username, String password) {
        Login login = null;
        String sql = "SELECT * FROM login_users WHERE username = ? AND password = ?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return null;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        login = new Login();
                        login.setLoginId(rs.getInt("login_id"));
                        login.setUserId(rs.getInt("user_id"));
                        login.setUsername(rs.getString("username"));
                        login.setRole(rs.getString("role"));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return login;
    }
}