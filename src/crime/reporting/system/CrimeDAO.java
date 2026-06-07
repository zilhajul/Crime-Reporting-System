package crime.reporting.system;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CrimeDAO {

    private Crime fromRS(ResultSet rs) throws SQLException {
        return new Crime(rs.getInt("id"), rs.getString("crime_type"),
            rs.getString("location"), rs.getString("description"),
            rs.getString("suspect_name"), rs.getString("reporter_name"),
            rs.getString("reporter_contact"), rs.getInt("reported_by"),
            rs.getString("status"), rs.getString("report_date"));
    }

    public boolean addCrime(Crime c) {
        String sql = "INSERT INTO crimes (crime_type, location, description, suspect_name, reporter_name, reporter_contact, reported_by) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCrimeType()); ps.setString(2, c.getLocation());
            ps.setString(3, c.getDescription()); ps.setString(4, c.getSuspectName());
            ps.setString(5, c.getReporterName()); ps.setString(6, c.getReporterContact());
            ps.setInt(7, c.getReportedBy());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Crime> getAllCrimes() {
        List<Crime> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM crimes ORDER BY report_date DESC")) {
            while (rs.next()) list.add(fromRS(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Crime> getCrimesByUser(int userId) {
        List<Crime> list = new ArrayList<>();
        String sql = "SELECT * FROM crimes WHERE reported_by=? ORDER BY report_date DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(fromRS(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE crimes SET status=? WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status); ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteCrime(int id) {
        String sql = "DELETE FROM crimes WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Crime> searchCrimes(String keyword) {
        List<Crime> list = new ArrayList<>();
        String sql = "SELECT * FROM crimes WHERE crime_type LIKE ? OR location LIKE ? OR reporter_name LIKE ? OR status LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1,kw); ps.setString(2,kw); ps.setString(3,kw); ps.setString(4,kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(fromRS(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int countByStatus(String status) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM crimes WHERE status=?")) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int countAll() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM crimes")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
