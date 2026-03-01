import java.sql.*;
import java.util.Scanner;

public class SmartCampusAppFull {
    private static Scanner sc = new Scanner(System.in);
    private static Connection conn = DBConnection.getConnection(); // Make sure DBConnection returns a valid Connection

    public static void main(String[] args) {
        if (conn == null) {
            System.out.println("Database connection failed!");
            return;
        }

        int choice;
        do {
            System.out.println("\n=== Smart Campus Resource System ===");
            System.out.println("1. Add Department");
            System.out.println("2. Add User");
            System.out.println("3. Add Resource Type");
            System.out.println("4. Add Resource");
            System.out.println("5. Add Time Slot");
            System.out.println("6. Make Booking");
            System.out.println("7. Approve Booking");
            System.out.println("8. Add Feedback");
            System.out.println("9. Add Recurring Booking");
            System.out.println("10. Add Resource Maintenance");
            System.out.println("11. Add Notification");
            System.out.println("12. View Resources");
            System.out.println("13. Update Department/User/Resource/ResourceType");
            System.out.println("14. Delete Record");
            System.out.println("15. View Users");
            System.out.println("16. View Bookings");
            System.out.println("17. View Feedbacks");
            System.out.println("18. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt(); sc.nextLine();

            switch (choice) {
                case 1 -> addDepartment();
                case 2 -> addUser();
                case 3 -> addResourceType();
                case 4 -> addResource();
                case 5 -> addTimeSlot();
                case 6 -> makeBooking();
                case 7 -> approveBooking();
                case 8 -> addFeedback();
                case 9 -> addRecurringBooking();
                case 10 -> addResourceMaintenance();
                case 11 -> addNotification();
                case 12 -> viewResources();
                case 13 -> updateMenu();
                case 14 -> deleteMenu();
                case 15 -> viewUsers();
                case 16 -> viewBookings();
                case 17 -> viewFeedbacks();
                case 18 -> System.out.println("Exiting...");
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 18);
    }

    // ---------------- Helper Methods ----------------
    private static boolean exists(String table, String col, int id) throws SQLException {
        PreparedStatement pst = conn.prepareStatement("SELECT 1 FROM " + table + " WHERE " + col + "=?");
        pst.setInt(1, id);
        ResultSet rs = pst.executeQuery();
        return rs.next();
    }

    private static boolean isAdmin(int userId) throws SQLException {
        PreparedStatement pst = conn.prepareStatement("SELECT role FROM users WHERE user_id=?");
        pst.setInt(1, userId);
        ResultSet rs = pst.executeQuery();
        return rs.next() && rs.getString("role").equalsIgnoreCase("admin");
    }

    private static boolean canBook(int userId) throws SQLException {
        PreparedStatement pst = conn.prepareStatement("SELECT role FROM users WHERE user_id=?");
        pst.setInt(1, userId);
        ResultSet rs = pst.executeQuery();
        return rs.next() && (rs.getString("role").equalsIgnoreCase("student") || rs.getString("role").equalsIgnoreCase("faculty"));
    }

    // ---------------- Add Methods ----------------
    private static void addDepartment() {
        try {
            System.out.print("Enter department name: ");
            String name = sc.nextLine();
            PreparedStatement pst = conn.prepareStatement("INSERT INTO department(department_name) VALUES(?)");
            pst.setString(1, name);
            pst.executeUpdate();
            System.out.println("Department added successfully!");
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    private static void addUser() {
        try {
            System.out.print("Enter name: "); String name = sc.nextLine();
            System.out.print("Enter email: "); String email = sc.nextLine();
            System.out.print("Enter role (student/faculty/admin): "); String role = sc.nextLine();
            System.out.print("Enter department id: "); int deptId = sc.nextInt(); sc.nextLine();

            if (!exists("department","department_id",deptId)) {
                System.out.println("Department ID does not exist!"); return;
            }

            PreparedStatement pst = conn.prepareStatement("INSERT INTO users(name,email,role,department_id) VALUES(?,?,?,?)");
            pst.setString(1,name); pst.setString(2,email); pst.setString(3,role); pst.setInt(4,deptId);
            pst.executeUpdate();
            System.out.println("User added successfully!");
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    private static void addResourceType() {
        try {
            System.out.print("Enter resource type name: "); String typeName = sc.nextLine();
            System.out.print("Enter description: "); String desc = sc.nextLine();
            PreparedStatement pst = conn.prepareStatement("INSERT INTO resourcetype(type_name,description) VALUES(?,?)");
            pst.setString(1,typeName); pst.setString(2,desc);
            pst.executeUpdate();
            System.out.println("Resource Type added successfully!");
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    private static void addResource() {
        try {
            System.out.print("Enter resource name: "); String name = sc.nextLine();
            System.out.print("Enter type id: "); int typeId = sc.nextInt(); sc.nextLine();
            System.out.print("Enter location: "); String location = sc.nextLine();
            System.out.print("Enter capacity: "); int capacity = sc.nextInt(); sc.nextLine();

            if (!exists("resourcetype","type_id",typeId)) {
                System.out.println("Resource Type ID does not exist!"); return;
            }

            PreparedStatement pst = conn.prepareStatement("INSERT INTO resource(name,type_id,location,capacity) VALUES(?,?,?,?)");
            pst.setString(1,name); pst.setInt(2,typeId); pst.setString(3,location); pst.setInt(4,capacity);
            pst.executeUpdate();
            System.out.println("Resource added successfully!");
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    private static void addTimeSlot() {
        try {
            System.out.print("Enter start time (HH:MM:SS): "); String start = sc.nextLine();
            System.out.print("Enter end time (HH:MM:SS): "); String end = sc.nextLine();
            PreparedStatement pst = conn.prepareStatement("INSERT INTO timeslot(start_time,end_time) VALUES(?,?)");
            pst.setTime(1, Time.valueOf(start));
            pst.setTime(2, Time.valueOf(end));
            pst.executeUpdate();
            System.out.println("Time Slot added successfully!");
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    private static void makeBooking() {
        try {
            System.out.print("Enter user id: "); int userId = sc.nextInt();
            System.out.print("Enter resource id: "); int resId = sc.nextInt();
            System.out.print("Enter slot id: "); int slotId = sc.nextInt(); sc.nextLine();
            System.out.print("Enter booking date (yyyy-mm-dd): "); String date = sc.nextLine();
            System.out.print("Enter purpose: "); String purpose = sc.nextLine();

            if(!exists("users","user_id",userId) || !exists("resource","resource_id",resId) || !exists("timeslot","slot_id",slotId)){
                System.out.println("Invalid IDs!"); return;
            }

            if(!canBook(userId)) { System.out.println("Only students/faculty can make bookings!"); return; }

            PreparedStatement pstCheck = conn.prepareStatement(
                "SELECT * FROM booking WHERE resource_id=? AND slot_id=? AND booking_date=?");
            pstCheck.setInt(1,resId); pstCheck.setInt(2,slotId); pstCheck.setDate(3, Date.valueOf(date));
            ResultSet rs = pstCheck.executeQuery();
            if(rs.next()) { System.out.println("Conflict! Resource already booked for this slot."); return; }

            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO booking(user_id,resource_id,slot_id,booking_date,purpose,status) VALUES(?,?,?,?,?,?)");
            pst.setInt(1,userId); pst.setInt(2,resId); pst.setInt(3,slotId);
            pst.setDate(4,Date.valueOf(date)); pst.setString(5,purpose); pst.setString(6,"pending");
            pst.executeUpdate();
            System.out.println("Booking made successfully! Status: pending");
        } catch(SQLException e) { System.out.println("Error: "+e.getMessage()); }
    }

    private static void approveBooking() {
        try {
            System.out.print("Enter booking id: "); int bookingId = sc.nextInt();
            System.out.print("Enter admin id: "); int adminId = sc.nextInt(); sc.nextLine();
            System.out.print("Approve? (true/false): "); boolean approved = sc.nextBoolean(); sc.nextLine();
            System.out.print("Remarks: "); String remarks = sc.nextLine();

            if(!exists("booking","booking_id",bookingId) || !exists("users","user_id",adminId)){
                System.out.println("Invalid IDs!"); return;
            }

            if(!isAdmin(adminId)) { System.out.println("Only admins can approve bookings!"); return; }

            PreparedStatement pst = conn.prepareStatement(
                    "INSERT INTO approval(booking_id,admin_id,approved,remarks) VALUES(?,?,?,?)");
            pst.setInt(1,bookingId); pst.setInt(2,adminId); pst.setBoolean(3,approved); pst.setString(4,remarks);
            pst.executeUpdate();

            String status = approved ? "approved":"rejected";
            pst = conn.prepareStatement("UPDATE booking SET status=? WHERE booking_id=?");
            pst.setString(1,status); pst.setInt(2,bookingId); pst.executeUpdate();
            System.out.println("Booking approval updated!");
        } catch(SQLException e) { System.out.println("Error: "+e.getMessage()); }
    }

    private static void addFeedback() {
        try {
            System.out.print("Enter booking id: "); int bookingId = sc.nextInt(); sc.nextLine();
            System.out.print("Enter rating (1-5): "); int rating = sc.nextInt(); sc.nextLine();
            System.out.print("Enter comments: "); String comments = sc.nextLine();

            if(!exists("booking","booking_id",bookingId)){
                System.out.println("Booking ID does not exist!"); return;
            }

            PreparedStatement pst = conn.prepareStatement("INSERT INTO feedback(booking_id,rating,comments) VALUES(?,?,?)");
            pst.setInt(1,bookingId); pst.setInt(2,rating); pst.setString(3,comments);
            pst.executeUpdate();
            System.out.println("Feedback added!");
        } catch(SQLException e){ System.out.println("Error: "+e.getMessage()); }
    }

    private static void addRecurringBooking() {
        try {
            System.out.print("Enter user id: "); int userId = sc.nextInt();
            System.out.print("Enter resource id: "); int resId = sc.nextInt(); sc.nextLine();
            System.out.print("Enter day of week (Mon/Tue/...): "); String day = sc.nextLine();
            System.out.print("Enter start time (HH:MM:SS): "); String start = sc.nextLine();
            System.out.print("Enter end time (HH:MM:SS): "); String end = sc.nextLine();
            System.out.print("Enter start date (yyyy-mm-dd): "); String sDate = sc.nextLine();
            System.out.print("Enter end date (yyyy-mm-dd): "); String eDate = sc.nextLine();

            if(!exists("users","user_id",userId) || !exists("resource","resource_id",resId)){
                System.out.println("Invalid IDs!"); return;
            }

            PreparedStatement pst = conn.prepareStatement(
                    "INSERT INTO recurringbooking(user_id,resource_id,day_of_week,start_time,end_time,start_date,end_date) VALUES(?,?,?,?,?,?,?)");
            pst.setInt(1,userId); pst.setInt(2,resId); pst.setString(3,day);
            pst.setTime(4,Time.valueOf(start)); pst.setTime(5,Time.valueOf(end));
            pst.setDate(6,Date.valueOf(sDate)); pst.setDate(7,Date.valueOf(eDate));
            pst.executeUpdate();
            System.out.println("Recurring booking added!");
        } catch(SQLException e){ System.out.println("Error: "+e.getMessage()); }
    }

    private static void addResourceMaintenance() {
        try {
            System.out.print("Enter resource id: "); int resId = sc.nextInt(); sc.nextLine();
            System.out.print("Enter start date (yyyy-mm-dd): "); String sDate = sc.nextLine();
            System.out.print("Enter end date (yyyy-mm-dd): "); String eDate = sc.nextLine();
            System.out.print("Enter description: "); String desc = sc.nextLine();

            if(!exists("resource","resource_id",resId)){ System.out.println("Resource ID invalid!"); return; }

            PreparedStatement pst = conn.prepareStatement(
                    "INSERT INTO resourcemaintenance(resource_id,start_date,end_date,description) VALUES(?,?,?,?)");
            pst.setInt(1,resId); pst.setDate(2,Date.valueOf(sDate)); pst.setDate(3,Date.valueOf(eDate)); pst.setString(4,desc);
            pst.executeUpdate();
            System.out.println("Resource maintenance added!");
        } catch(SQLException e){ System.out.println("Error: "+e.getMessage()); }
    }

    private static void addNotification() {
        try {
            System.out.print("Enter user id: "); int userId = sc.nextInt(); sc.nextLine();
            System.out.print("Enter message: "); String msg = sc.nextLine();

            if(!exists("users","user_id",userId)){ System.out.println("User ID invalid!"); return; }

            PreparedStatement pst = conn.prepareStatement("INSERT INTO notification(user_id,message) VALUES(?,?)");
            pst.setInt(1,userId); pst.setString(2,msg);
            pst.executeUpdate();
            System.out.println("Notification added!");
        } catch(SQLException e){ System.out.println("Error: "+e.getMessage()); }
    }

    // ---------------- View Methods ----------------
    private static void viewResources() {
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT r.resource_id, r.name, rt.type_name, r.location, r.capacity " +
                "FROM resource r JOIN resourcetype rt ON r.type_id = rt.type_id");
            System.out.println("\nResources:");
            while(rs.next()){
                System.out.println("ID: "+rs.getInt("resource_id")+
                                   ", Name: "+rs.getString("name")+
                                   ", Type: "+rs.getString("type_name")+
                                   ", Location: "+rs.getString("location")+
                                   ", Capacity: "+rs.getInt("capacity"));
            }
        } catch(SQLException e){ System.out.println("Error: "+e.getMessage()); }
    }

    private static void viewUsers() {
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                    "SELECT u.user_id,u.name,u.email,u.role,d.department_name " +
                    "FROM users u JOIN department d ON u.department_id=d.department_id");
            System.out.println("\nUsers:");
            while(rs.next()){
                System.out.println("ID:"+rs.getInt("user_id")+", Name:"+rs.getString("name")+
                        ", Email:"+rs.getString("email")+", Role:"+rs.getString("role")+
                        ", Department:"+rs.getString("department_name"));
            }
        } catch(SQLException e){ System.out.println("Error: "+e.getMessage()); }
    }

    private static void viewBookings() {
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                    "SELECT b.booking_id,u.name,r.name AS resource_name,ts.start_time,ts.end_time,b.booking_date,b.status " +
                    "FROM booking b " +
                    "JOIN users u ON b.user_id=u.user_id " +
                    "JOIN resource r ON b.resource_id=r.resource_id " +
                    "JOIN timeslot ts ON b.slot_id=ts.slot_id");
            System.out.println("\nBookings:");
            while(rs.next()){
                System.out.println("BookingID:"+rs.getInt("booking_id")+", User:"+rs.getString("name")+
                        ", Resource:"+rs.getString("resource_name")+", Slot:"+rs.getTime("start_time")+"-"+rs.getTime("end_time")+
                        ", Date:"+rs.getDate("booking_date")+", Status:"+rs.getString("status"));
            }
        } catch(SQLException e){ System.out.println("Error: "+e.getMessage()); }
    }

    private static void viewFeedbacks() {
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                    "SELECT f.feedback_id,b.booking_id,f.rating,f.comments " +
                    "FROM feedback f JOIN booking b ON f.booking_id=b.booking_id");
            System.out.println("\nFeedbacks:");
            while(rs.next()){
                System.out.println("FeedbackID:"+rs.getInt("feedback_id")+", BookingID:"+rs.getInt("booking_id")+
                        ", Rating:"+rs.getInt("rating")+", Comments:"+rs.getString("comments"));
            }
        } catch(SQLException e){ System.out.println("Error: "+e.getMessage()); }
    }

    // ---------------- Update Menu ----------------
    private static void updateMenu() {
        System.out.println("\n--- Update Menu ---");
        System.out.println("1. Update Department");
        System.out.println("2. Update User");
        System.out.println("3. Update Resource Type");
        System.out.println("4. Update Resource");
        System.out.print("Enter choice: "); int choice = sc.nextInt(); sc.nextLine();

        switch(choice) {
            case 1 -> updateDepartment();
            case 2 -> updateUser();
            case 3 -> updateResourceType();
            case 4 -> updateResource();
            default -> System.out.println("Invalid choice!");
        }
    }

    private static void updateDepartment() {
        try {
            System.out.print("Enter department id to update: "); int id = sc.nextInt(); sc.nextLine();
            if(!exists("department","department_id",id)){ System.out.println("Department not found!"); return; }
            System.out.print("Enter new name: "); String name = sc.nextLine();
            PreparedStatement pst = conn.prepareStatement("UPDATE department SET department_name=? WHERE department_id=?");
            pst.setString(1,name); pst.setInt(2,id); pst.executeUpdate();
            System.out.println("Department updated!");
        } catch(SQLException e){ System.out.println("Error:"+e.getMessage()); }
    }

    private static void updateUser() {
        try {
            System.out.print("Enter user id to update: "); int id = sc.nextInt(); sc.nextLine();
            if(!exists("users","user_id",id)){ System.out.println("User not found!"); return; }
            System.out.print("Enter new name: "); String name = sc.nextLine();
            System.out.print("Enter new email: "); String email = sc.nextLine();
            System.out.print("Enter new role: "); String role = sc.nextLine();
            PreparedStatement pst = conn.prepareStatement("UPDATE users SET name=?,email=?,role=? WHERE user_id=?");
            pst.setString(1,name); pst.setString(2,email); pst.setString(3,role); pst.setInt(4,id);
            pst.executeUpdate();
            System.out.println("User updated!");
        } catch(SQLException e){ System.out.println("Error:"+e.getMessage()); }
    }

    private static void updateResourceType() {
        try {
            System.out.print("Enter resource type id: "); int id = sc.nextInt(); sc.nextLine();
            if(!exists("resourcetype","type_id",id)){ System.out.println("Not found!"); return; }
            System.out.print("Enter new type name: "); String name = sc.nextLine();
            System.out.print("Enter new description: "); String desc = sc.nextLine();
            PreparedStatement pst = conn.prepareStatement("UPDATE resourcetype SET type_name=?,description=? WHERE type_id=?");
            pst.setString(1,name); pst.setString(2,desc); pst.setInt(3,id); pst.executeUpdate();
            System.out.println("Resource Type updated!");
        } catch(SQLException e){ System.out.println("Error:"+e.getMessage()); }
    }

    private static void updateResource() {
        try {
            System.out.print("Enter resource id: "); int id = sc.nextInt(); sc.nextLine();
            if(!exists("resource","resource_id",id)){ System.out.println("Not found!"); return; }
            System.out.print("Enter new name: "); String name = sc.nextLine();
            System.out.print("Enter new type id: "); int typeId = sc.nextInt(); sc.nextLine();
            System.out.print("Enter new location: "); String loc = sc.nextLine();
            System.out.print("Enter new capacity: "); int cap = sc.nextInt(); sc.nextLine();
            PreparedStatement pst = conn.prepareStatement("UPDATE resource SET name=?,type_id=?,location=?,capacity=? WHERE resource_id=?");
            pst.setString(1,name); pst.setInt(2,typeId); pst.setString(3,loc); pst.setInt(4,cap); pst.setInt(5,id); pst.executeUpdate();
            System.out.println("Resource updated!");
        } catch(SQLException e){ System.out.println("Error:"+e.getMessage()); }
    }

    // ---------------- Delete Menu ----------------
    private static void deleteMenu() {
        System.out.println("\n--- Delete Menu ---");
        System.out.println("1. Delete Department");
        System.out.println("2. Delete User");
        System.out.println("3. Delete Resource Type");
        System.out.println("4. Delete Resource");
        System.out.print("Enter choice: "); int choice = sc.nextInt(); sc.nextLine();

        switch(choice) {
            case 1 -> deleteRecord("department","department_id");
            case 2 -> deleteRecord("users","user_id");
            case 3 -> deleteRecord("resourcetype","type_id");
            case 4 -> deleteRecord("resource","resource_id");
            default -> System.out.println("Invalid choice!");
        }
    }

    private static void deleteRecord(String table, String col) {
        try {
            System.out.print("Enter id to delete: "); int id = sc.nextInt(); sc.nextLine();
            if(!exists(table,col,id)){ System.out.println("Record not found!"); return; }
            PreparedStatement pst = conn.prepareStatement("DELETE FROM "+table+" WHERE "+col+"=?");
            pst.setInt(1,id); pst.executeUpdate();
            System.out.println("Record deleted!");
        } catch(SQLException e){ System.out.println("Error:"+e.getMessage()); }
    }
}
