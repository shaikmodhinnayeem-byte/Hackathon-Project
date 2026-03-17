import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

/* ============================================================
   ===================== CUSTOM EXCEPTIONS ====================
   ============================================================ */

class InvalidStudentException extends Exception {
    public InvalidStudentException(String msg) {
        super(msg);
    }
}

class DuplicateStudentException extends Exception {
    public DuplicateStudentException(String msg) {
        super(msg);
    }
}

class RoomNotAvailableException extends Exception {
    public RoomNotAvailableException(String msg) {
        super(msg);
    }
}

class ComplaintQueueEmptyException extends Exception {
    public ComplaintQueueEmptyException(String msg) {
        super(msg);
    }
}

class VisitorNotFoundException extends Exception {
    public VisitorNotFoundException(String msg) {
        super(msg);
    }
}

/* ============================================================
   ============================ PERSON ========================
   ============================================================ */

class Person {
    protected String name;
    protected int age;
    protected String gender;

    public Person(String name, int age, String gender) {
        this.name   = name;
        this.age    = age;
        this.gender = gender;
    }
}

/* ============================================================
   ============================ STUDENT =======================
   ============================================================ */

class Student extends Person {

    private String studentId;
    private String department;
    private int year;
    private String roomId;
    public LocalDate admissionDate;
    private double dues;

    public Student(String studentId,
                   String name,
                   int age,
                   String gender,
                   String department,
                   int year) {

        super(name, age, gender);
        this.studentId     = studentId;
        this.department   = department;
        this.year         = year;
        this.roomId       = "NOT ALLOTTED";
        this.admissionDate= LocalDate.now();
        this.dues         = 0.0;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getDepartment() {
        return department;
    }

    public int getYear() {
        return year;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public void addDues(double amount) {
        dues += amount;
    }

    public double getDues() {
        return dues;
    }

    public long stayDays() {
        return ChronoUnit.DAYS.between(admissionDate, LocalDate.now()) + 1;
    }

    @Override
    public String toString() {
        return "\n--------------------------------------------" +
               "\nStudent ID  : " + studentId +
               "\nName        : " + name +
               "\nAge         : " + age +
               "\nGender      : " + gender +
               "\nDepartment  : " + department +
               "\nYear        : " + year +
               "\nRoom        : " + roomId +
               "\nDues        : ₹" + dues +
               "\n--------------------------------------------";
    }
}

/* ============================================================
   ============================ ROOM ==========================
   ============================================================ */

class Room {

    private String floor;
    private String number;
    private int capacity = 2;
    private int occupied = 0;

    public Room(String floor, String number) {
        this.floor  = floor;
        this.number = number;
    }

    public String getRoomId() {
        return floor + number;
    }

    public boolean isAvailable() {
        return occupied < capacity;
    }

    public void allot() throws RoomNotAvailableException {
        if (!isAvailable()) {
            throw new RoomNotAvailableException("Room is already full");
        }
        occupied++;
    }

    public void release() {
        if (occupied > 0) {
            occupied--;
        }
    }

    public String display() {
        return getRoomId() + " | Beds: " + occupied + "/" + capacity;
    }
}

/* ============================================================
   =========================== COMPLAINT ======================
   ============================================================ */

class Complaint {
    String studentId;
    boolean emergency;
    LocalDateTime time;
    String description;
    String complaintType;

    public Complaint(String studentId, boolean emergency) {
        this.studentId = studentId;
        this.emergency = emergency;
        this.time      = LocalDateTime.now();
        this.description = "";
        this.complaintType = "";
    }

    public Complaint(String studentId, boolean emergency, String complaintType, String description) {
        this.studentId = studentId;
        this.emergency = emergency;
        this.time      = LocalDateTime.now();
        this.description = description;
        this.complaintType = complaintType;
    }

    public String toCSVRecord() {
        return studentId + "," + complaintType + "," + description + "," + emergency + "," + time;
    }
}

/* ============================================================
   ============================ VISITOR =======================
   ============================================================ */

class Visitor {
    String visitorId;
    String studentId;
    LocalDateTime entryTime;

    public Visitor(String visitorId, String studentId) {
        this.visitorId = visitorId;
        this.studentId = studentId;
        this.entryTime = LocalDateTime.now();
    }
}

/* ============================================================
   =========================== UNDO ACTION ====================
   ============================================================ */

class Action {
    String type;        // ROOM or COMPLAINT
    String studentId;
    String roomId;
    boolean emergency;

    public Action(String type,
                  String studentId,
                  String roomId,
                  boolean emergency) {

        this.type       = type;
        this.studentId  = studentId;
        this.roomId     = roomId;
        this.emergency  = emergency;
    }
}

/* ============================================================
   ========================= HOSTEL SERVICE ===================
   ============================================================ */

class HostelService {

    Map<String, Student> students = new HashMap<>();
    Map<String, List<Room>> floors = new LinkedHashMap<>();
    Queue<Complaint> emergencyQ = new LinkedList<>();
    Queue<Complaint> normalQ    = new LinkedList<>();
    Map<String, Visitor> visitors = new HashMap<>();
    Stack<Action> undoStack = new Stack<>();

    public HostelService() {
        initializeRooms();
    }

    /* -------------------- INITIALIZATION -------------------- */

    private void initializeRooms() {
        char floor = 'A';
        for (int i = 0; i < 10; i++) {
            List<Room> roomList = new ArrayList<>();
            for (int r = 1; r <= 50; r++) {
                roomList.add(new Room("" + floor, String.format("%02d", r)));
            }
            floors.put("" + floor, roomList);
            floor++;
        }
    }

    /* -------------------- STUDENT MODULE -------------------- */

    public void addStudent(Student s) throws DuplicateStudentException {
        if (students.containsKey(s.getStudentId())) {
            throw new DuplicateStudentException("Student already exists");
        }
        students.put(s.getStudentId(), s);
    }

    public void removeStudent(String id) throws InvalidStudentException {
        Student s = students.get(id);
        if (s == null) {
            throw new InvalidStudentException("Student not found");
        }
        releaseRoom(s.getRoomId());
        students.remove(id);
    }

    public void listStudents() {
        if (students.isEmpty()) {
            System.out.println("No students available");
            return;
        }
        for (Student s : students.values()) {
            System.out.println(s);
        }
    }

    public void searchStudent(String id) throws InvalidStudentException {
        Student s = students.get(id);
        if (s == null) {
            throw new InvalidStudentException("Student not found");
        }
        System.out.println(s);
    }

    /* -------------------- ROOM MODULE ----------------------- */

    public void showFloors() {
        System.out.println("Available Floors: A B C D E F G H I J");
    }

    public void listRooms(String floor) throws RoomNotAvailableException {
        List<Room> list = floors.get(floor);
        if (list == null) {
            throw new RoomNotAvailableException("Invalid floor");
        }
        for (Room r : list) {
            System.out.println(r.display());
        }
    }

    public void showVacantRooms() {
        for (String f : floors.keySet()) {
            System.out.println("\nFloor " + f);
            for (Room r : floors.get(f)) {
                if (r.isAvailable()) {
                    System.out.println(r.display());
                }
            }
        }
    }

    public void manualAllot(String sid, String floor, String roomNo)
            throws Exception {

        Student s = students.get(sid);
        if (s == null) {
            throw new InvalidStudentException("Student not found");
        }

        String roomId = floor + String.format("%02d", Integer.parseInt(roomNo));

        for (Room r : floors.get(floor)) {
            if (r.getRoomId().equals(roomId)) {
                r.allot();
                s.setRoomId(roomId);
                undoStack.push(new Action("ROOM", sid, roomId, false));
                return;
            }
        }
        throw new RoomNotAvailableException("Room not found");
    }

    public void transferRoom(String sid, String floor, String roomNo)
            throws Exception {

        Student s = students.get(sid);
        if (s == null) {
            throw new InvalidStudentException("Student not found");
        }

        releaseRoom(s.getRoomId());
        manualAllot(sid, floor, roomNo);
    }

    private void releaseRoom(String roomId) {
        if (roomId == null || roomId.equals("NOT ALLOTTED")) return;

        String floor = roomId.substring(0, 1);
        for (Room r : floors.get(floor)) {
            if (r.getRoomId().equals(roomId)) {
                r.release();
                break;
            }
        }
    }

    /* -------------------- COMPLAINT MODULE ------------------ */

    public void registerComplaint(String sid, boolean emergency)
            throws InvalidStudentException {

        if (!students.containsKey(sid)) {
            throw new InvalidStudentException("Student not found");
        }

        if (emergency) {
            emergencyQ.add(new Complaint(sid, true));
        } else {
            normalQ.add(new Complaint(sid, false));
        }

        undoStack.push(new Action("COMPLAINT", sid, null, emergency));
    }

    public void processComplaint() throws ComplaintQueueEmptyException {
        if (!emergencyQ.isEmpty()) {
            Complaint c = emergencyQ.poll();
            System.out.println("Emergency complaint resolved for " + c.studentId);
        }
        else if (!normalQ.isEmpty()) {
            Complaint c = normalQ.poll();
            System.out.println("Normal complaint resolved for " + c.studentId);
        }
        else {
            throw new ComplaintQueueEmptyException("No complaints available");
        }
    }

    /* -------------------- VISITOR MODULE -------------------- */

    public void visitorEntry(String vid, String sid)
            throws InvalidStudentException {

        if (!students.containsKey(sid)) {
            throw new InvalidStudentException("Student not found");
        }
        visitors.put(vid, new Visitor(vid, sid));
    }

    public void visitorExit(String vid)
            throws VisitorNotFoundException {

        if (!visitors.containsKey(vid)) {
            throw new VisitorNotFoundException("Visitor not found");
        }
        visitors.remove(vid);
    }

    /* -------------------- BILLING MODULE -------------------- */

    public void hostelBill(String sid) throws InvalidStudentException {
        Student s = students.get(sid);
        if (s == null) throw new InvalidStudentException("Student not found");

        double bill = s.stayDays() * 100;
        s.addDues(bill);
        System.out.println("Hostel bill added ₹" + bill);
    }

    public void electricityBill(String sid, int units)
            throws InvalidStudentException {

        Student s = students.get(sid);
        if (s == null) throw new InvalidStudentException("Student not found");

        double bill = units * 5;
        s.addDues(bill);
        System.out.println("Electricity bill added ₹" + bill);
    }

    /* -------------------- ANALYTICS ------------------------- */

    public void analytics() {
        System.out.println("Total Students       : " + students.size());
        System.out.println("Emergency Complaints : " + emergencyQ.size());
        System.out.println("Normal Complaints    : " + normalQ.size());
        System.out.println("Visitors Inside      : " + visitors.size());
    }

    /* -------------------- COMPLAINT BY ID MODULE ----------- */

    Map<String, List<Complaint>> complaintHistory = new HashMap<>();

    public void registerComplaintWithDetails(String studentId, String complaintType, 
                                             String description, boolean emergency)
            throws InvalidStudentException {

        if (!students.containsKey(studentId)) {
            throw new InvalidStudentException("Student not found");
        }

        Complaint complaint = new Complaint(studentId, emergency, complaintType, description);
        
        if (!complaintHistory.containsKey(studentId)) {
            complaintHistory.put(studentId, new ArrayList<>());
        }
        complaintHistory.get(studentId).add(complaint);

        if (emergency) {
            emergencyQ.add(complaint);
        } else {
            normalQ.add(complaint);
        }

        saveComplaintsToCSV();
    }

    public void viewComplaintsByStudentId(String studentId) throws InvalidStudentException {
        if (!students.containsKey(studentId)) {
            throw new InvalidStudentException("Student not found");
        }

        if (!complaintHistory.containsKey(studentId) || complaintHistory.get(studentId).isEmpty()) {
            System.out.println("No complaints found for Student ID: " + studentId);
            return;
        }

        System.out.println("\n===== COMPLAINTS FOR STUDENT ID: " + studentId + " =====");
        List<Complaint> complaints = complaintHistory.get(studentId);
        int count = 1;
        for (Complaint c : complaints) {
            System.out.println(count + ". Type: " + c.complaintType);
            System.out.println("   Description: " + c.description);
            System.out.println("   Emergency: " + (c.emergency ? "YES" : "NO"));
            System.out.println("   Date & Time: " + c.time);
            System.out.println("   ---");
            count++;
        }
    }

    public void saveComplaintsToCSV() {
        try {
            String fileName = "complaints.csv";
            FileWriter writer = new FileWriter(fileName);
            
            writer.append("Student ID,Complaint Type,Description,Emergency,Date & Time\n");
            
            for (List<Complaint> complaints : complaintHistory.values()) {
                for (Complaint c : complaints) {
                    writer.append(c.toCSVRecord()).append("\n");
                }
            }
            
            writer.flush();
            writer.close();
            System.out.println("Complaints saved to " + fileName);
        } catch (IOException e) {
            System.out.println("Error saving complaints: " + e.getMessage());
        }
    }

    public void loadComplaintsFromCSV() {
        try {
            String fileName = "complaints.csv";
            Path path = Paths.get(fileName);
            
            if (!Files.exists(path)) {
                System.out.println("No existing complaints file found");
                return;
            }

            List<String> lines = Files.readAllLines(path);
            if (lines.isEmpty()) return;

            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    String studentId = parts[0].trim();
                    String complaintType = parts[1].trim();
                    String description = parts[2].trim();
                    boolean emergency = parts[3].trim().equalsIgnoreCase("true");
                    
                    if (!complaintHistory.containsKey(studentId)) {
                        complaintHistory.put(studentId, new ArrayList<>());
                    }
                    Complaint complaint = new Complaint(studentId, emergency, complaintType, description);
                    complaintHistory.get(studentId).add(complaint);
                }
            }
            System.out.println("Complaints loaded from " + fileName);
        } catch (IOException e) {
            System.out.println("Error loading complaints: " + e.getMessage());
        }
    }

    public void saveStudentDataToCSV() {
        try {
            String fileName = "students.csv";
            FileWriter writer = new FileWriter(fileName);
            
            writer.append("Student ID,Name,Age,Gender,Department,Year,Room,Dues,Admission Date\n");
            
            for (Student s : students.values()) {
                writer.append(s.getStudentId()).append(",");
                writer.append(s.name).append(",");
                writer.append(String.valueOf(s.age)).append(",");
                writer.append(s.gender).append(",");
                writer.append(s.getDepartment()).append(",");
                writer.append(String.valueOf(s.getYear())).append(",");
                writer.append(s.getRoomId()).append(",");
                writer.append(String.valueOf(s.getDues())).append(",");
                writer.append(s.admissionDate.toString()).append("\n");
            }
              
            writer.flush();
            writer.close();
            System.out.println("Student data saved to " + fileName);
        } catch (IOException e) {
            System.out.println("Error saving student data: " + e.getMessage());
        }
    }

    public void saveStudentDataToPDF() {
        try {
            String fileName = "students.pdf";
            FileWriter writer = new FileWriter(fileName);
            
            writer.append("========================================\n");
            writer.append("        HOSTEL MANAGEMENT SYSTEM\n");
            writer.append("          STUDENT DETAILS REPORT\n");
            writer.append("========================================\n\n");
            
            if (students.isEmpty()) {
                writer.append("No students available\n");
            } else {
                for (Student s : students.values()) {
                    writer.append("Student ID  : ").append(s.getStudentId()).append("\n");
                    writer.append("Name        : ").append(s.name).append("\n");
                    writer.append("Age         : ").append(String.valueOf(s.age)).append("\n");
                    writer.append("Gender      : ").append(s.gender).append("\n");
                    writer.append("Department  : ").append(s.getDepartment()).append("\n");
                    writer.append("Year        : ").append(String.valueOf(s.getYear())).append("\n");
                    writer.append("Room        : ").append(s.getRoomId()).append("\n");
                    writer.append("Dues        : ₹").append(String.valueOf(s.getDues())).append("\n");
                    writer.append("Admission Date : ").append(s.admissionDate.toString()).append("\n");
                    writer.append("----------------------------------------\n\n");
                }
            }
            
            writer.append("\n========================================\n");
            writer.append("Report Generated: ").append(LocalDateTime.now().toString()).append("\n");
            writer.append("========================================\n");
            
            writer.flush();
            writer.close();
            System.out.println("Student data saved to PDF: " + fileName);
        } catch (IOException e) {
            System.out.println("Error saving PDF: " + e.getMessage());
        }
    }

    /* -------------------- UNDO MODULE ----------------------- */

    public void undoLastAction() {
        if (undoStack.isEmpty()) {
            System.out.println("Nothing to undo");
            return;
        }

        Action a = undoStack.pop();

        if (a.type.equals("ROOM")) {
            releaseRoom(a.roomId);
            Student s = students.get(a.studentId);
            if (s != null) {
                s.setRoomId("NOT ALLOTTED");
            }
            System.out.println("UNDO SUCCESS: Room allotment reverted");
        }
        else if (a.type.equals("COMPLAINT")) {
            if (a.emergency && !emergencyQ.isEmpty()) {
                emergencyQ.poll();
            }
            else if (!a.emergency && !normalQ.isEmpty()) {
                normalQ.poll();
            }
            System.out.println("UNDO SUCCESS: Complaint removed");
        }
    }
}

/* ============================================================
   ============================== MAIN ========================
   ============================================================ */

public class HostelManagementSystem1 {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        HostelService h = new HostelService();
        h.loadComplaintsFromCSV();

        while (true) {
            try {
                System.out.println("\n===== HOSTEL MENU =====");
                System.out.println("1  Add Student");
                System.out.println("2  Remove Student");
                System.out.println("3  List Students");
                System.out.println("4  Register Complaint");
                System.out.println("5  Process Complaint");
                System.out.println("6  Hostel Bill");
                System.out.println("7  Electricity Bill");
                System.out.println("8  Visitor Entry");
                System.out.println("9  Visitor Exit");
                System.out.println("10 Analytics");
                System.out.println("11 Show Floors");
                System.out.println("12 List Rooms");
                System.out.println("13 Manual Room Allot");
                System.out.println("14 Vacant Rooms");
                System.out.println("15 Search Student");
                System.out.println("16 Room Transfer");
                System.out.println("17 Undo Last Operation");
                System.out.println("18 Check Student Complaints");
                System.out.println("0  Exit");
                System.out.print("Choice: ");

                int ch = Integer.parseInt(sc.nextLine());

                switch (ch) {
                    case 1: {
                        System.out.print("ID: ");
                        String id = sc.nextLine().trim();
                        System.out.print("Name: ");
                        String name = sc.nextLine().trim();
                        System.out.print("Age: ");
                        int age = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Gender: ");
                        String g = sc.nextLine().trim();
                        System.out.print("Dept: ");
                        String d = sc.nextLine().trim();
                        System.out.print("Year: ");
                        int y = Integer.parseInt(sc.nextLine().trim());
                        h.addStudent(new Student(id, name, age, g, d, y));
                        System.out.println("Student added successfully");
                        break;
                    }

                    case 2: {
                        System.out.print("Student ID to remove: ");
                        String id = sc.nextLine().trim();
                        h.removeStudent(id);
                        System.out.println("Student removed successfully");
                        break;
                    }

                    case 3:
                        h.listStudents();
                        break;

                    case 4: {
                        System.out.print("Student ID: ");
                        String sid = sc.nextLine().trim();
                        System.out.print("Is this emergency? (y/n): ");
                        String em = sc.nextLine().trim().toLowerCase();
                        boolean emergency = em.equals("y") || em.equals("yes");
                        h.registerComplaint(sid, emergency);
                        System.out.println("Complaint registered");
                        break;
                    }

                    case 5:
                        h.processComplaint();
                        break;

                    case 6: {
                        System.out.print("Student ID: ");
                        String sid = sc.nextLine().trim();
                        h.hostelBill(sid);
                        break;
                    }

                    case 7: {
                        System.out.print("Student ID: ");
                        String sid = sc.nextLine().trim();
                        System.out.print("Units consumed: ");
                        int units = Integer.parseInt(sc.nextLine().trim());
                        h.electricityBill(sid, units);
                        break;
                    }

                    case 8: {
                        System.out.print("Visitor ID: ");
                        String vid = sc.nextLine().trim();
                        System.out.print("Student ID to visit: ");
                        String sid = sc.nextLine().trim();
                        h.visitorEntry(vid, sid);
                        System.out.println("Visitor entered");
                        break;
                    }

                    case 9: {
                        System.out.print("Visitor ID to exit: ");
                        String vid = sc.nextLine().trim();
                        h.visitorExit(vid);
                        System.out.println("Visitor exited");
                        break;
                    }

                    case 10:
                        h.analytics();
                        break;

                    case 11:
                        h.showFloors();
                        break;

                    case 12: {
                        System.out.print("Floor (A-J): ");
                        String floor = sc.nextLine().trim().toUpperCase();
                        h.listRooms(floor);
                        break;
                    }

                    case 13: {
                        System.out.print("Student ID: ");
                        String sid = sc.nextLine().trim();
                        System.out.print("Floor (A-J): ");
                        String floor = sc.nextLine().trim().toUpperCase();
                        System.out.print("Room No (e.g. 1 or 01): ");
                        String roomNo = sc.nextLine().trim();
                        h.manualAllot(sid, floor, roomNo);
                        System.out.println("Room allotted manually");
                        break;
                    }

                    case 14:
                        h.showVacantRooms();
                        break;

                    case 15: {
                        System.out.print("Student ID to search: ");
                        String sid = sc.nextLine().trim();
                        h.searchStudent(sid);
                        break;
                    }

                    case 16: {
                        System.out.print("Student ID to transfer: ");
                        String sid = sc.nextLine().trim();
                        System.out.print("New Floor (A-J): ");
                        String floor = sc.nextLine().trim().toUpperCase();
                        System.out.print("New Room No: ");
                        String roomNo = sc.nextLine().trim();
                        h.transferRoom(sid, floor, roomNo);
                        System.out.println("Room transferred");
                        break;
                    }

                    case 17:
                        h.undoLastAction();
                        break;

                    case 18: {
                        System.out.print("Enter Student ID to check complaints: ");
                        String sid = sc.nextLine().trim();
                        h.viewComplaintsByStudentId(sid);
                        break;
                    }

                    case 0:
                        System.out.println("Exiting system...");
                        return;

                    default:
                        System.out.println("Select valid option");
                }

            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }
}