package com.helpdesk.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.helpdesk.model.Ticket;
import com.helpdesk.util.DBConnection;

public class TicketDAOImpl implements TicketDAO {

    // Create Ticket
    @Override
    public void createTicket(Ticket ticket) {
        String sql = "INSERT INTO tickets "
                   + "(title, description, priority, status, assigned_to, created_by) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, ticket.getTitle());
                ps.setString(2, ticket.getDescription());
                ps.setString(3, ticket.getPriority());
                ps.setString(4, ticket.getStatus());

                if (ticket.getAssignedTo() > 0) {
                    ps.setInt(5, ticket.getAssignedTo());
                } else {
                    ps.setNull(5, Types.INTEGER);
                }

                if (ticket.getCreatedBy() > 0) {
                    ps.setInt(6, ticket.getCreatedBy());
                } else {
                    ps.setNull(6, Types.INTEGER);
                }

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("Ticket Created Successfully");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // View All Tickets
    @Override
    public List<Ticket> viewTickets() {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return tickets;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ticket ticket = new Ticket();
                    ticket.setTicketId(rs.getInt("ticket_id"));
                    ticket.setTitle(rs.getString("title"));
                    ticket.setDescription(rs.getString("description"));
                    ticket.setPriority(rs.getString("priority"));
                    ticket.setStatus(rs.getString("status"));
                    ticket.setAssignedTo(rs.getInt("assigned_to"));
                    ticket.setCreatedBy(rs.getInt("created_by"));
                    tickets.add(ticket);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return tickets;
    }

    // View Tickets Assigned to Agent
    @Override
    public List<Ticket> viewTicketsByUser(int userId) {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE assigned_to = ?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return tickets;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Ticket ticket = new Ticket();
                        ticket.setTicketId(rs.getInt("ticket_id"));
                        ticket.setTitle(rs.getString("title"));
                        ticket.setDescription(rs.getString("description"));
                        ticket.setPriority(rs.getString("priority"));
                        ticket.setStatus(rs.getString("status"));
                        ticket.setAssignedTo(rs.getInt("assigned_to"));
                        ticket.setCreatedBy(rs.getInt("created_by"));
                        tickets.add(ticket);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return tickets;
    }

    // View Tickets Created by User
    @Override
    public List<Ticket> viewTicketsCreatedByUser(int userId) {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE created_by = ?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return tickets;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Ticket ticket = new Ticket();
                        ticket.setTicketId(rs.getInt("ticket_id"));
                        ticket.setTitle(rs.getString("title"));
                        ticket.setDescription(rs.getString("description"));
                        ticket.setPriority(rs.getString("priority"));
                        ticket.setStatus(rs.getString("status"));
                        ticket.setAssignedTo(rs.getInt("assigned_to"));
                        ticket.setCreatedBy(rs.getInt("created_by"));
                        tickets.add(ticket);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return tickets;
    }

    // Update Ticket Status
    @Override
    public void updateTicketStatus(int ticketId, String status) {
        String sql = "UPDATE tickets SET status = ? WHERE ticket_id = ?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, status);
                ps.setInt(2, ticketId);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("Ticket Status Updated Successfully");
                } else {
                    System.out.println("Ticket Not Found");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Delete Ticket
    @Override
    public void deleteTicket(int ticketId) {
        String sql = "DELETE FROM tickets WHERE ticket_id = ?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, ticketId);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("Ticket Deleted Successfully");
                } else {
                    System.out.println("Ticket Not Found");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Get Total Tickets
    @Override
    public int getTotalTickets() {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM tickets";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return count;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return count;
    }

    // Assign Ticket to Agent
    @Override
    public void assignTicket(int ticketId, int assignedTo) {
        String sql = "UPDATE tickets SET assigned_to = ? WHERE ticket_id = ?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                if (assignedTo > 0) {
                    ps.setInt(1, assignedTo);
                } else {
                    ps.setNull(1, Types.INTEGER);
                }
                ps.setInt(2, ticketId);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("Ticket Assigned Successfully");
                } else {
                    System.out.println("Ticket Not Found");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Check whether ticket is assigned to a particular user
    @Override
    public boolean isTicketAssignedToUser(int ticketId, int userId) {
        boolean assigned = false;
        String sql = "SELECT ticket_id FROM tickets WHERE ticket_id = ? AND assigned_to = ?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, ticketId);
                ps.setInt(2, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        assigned = true;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return assigned;
    }

    @Override
    public int getTicketsByStatus(String status) {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM tickets WHERE status = ?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return count;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, status);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        count = rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return count;
    }
}