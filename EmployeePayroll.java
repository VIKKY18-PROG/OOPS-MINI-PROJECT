import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class EmployeePayroll extends JFrame {

    JTextField txtName, txtDesig, txtBasic;
    JTable table;
    DefaultTableModel model;

    static final String DB_URL = "jdbc:mysql://localhost:3306/payroll_system";
    static final String USER = "root";
    static final String PASS = "Saicharan@06";  // Change to your DB password

    public EmployeePayroll() {

        setTitle("Employee Payroll System");
        setSize(750, 500);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel l1 = new JLabel("Name:");
        l1.setBounds(20, 20, 100, 25);
        add(l1);

        txtName = new JTextField();
        txtName.setBounds(120, 20, 150, 25);
        add(txtName);

        JLabel l2 = new JLabel("Designation:");
        l2.setBounds(20, 60, 100, 25);
        add(l2);

        txtDesig = new JTextField();
        txtDesig.setBounds(120, 60, 150, 25);
        add(txtDesig);

        JLabel l3 = new JLabel("Basic Salary:");
        l3.setBounds(20, 100, 100, 25);
        add(l3);

        txtBasic = new JTextField();
        txtBasic.setBounds(120, 100, 150, 25);
        add(txtBasic);

        JButton btnAdd = new JButton("Add Employee");
        btnAdd.setBounds(20, 150, 150, 30);
        add(btnAdd);

        JButton btnView = new JButton("View Employees");
        btnView.setBounds(200, 150, 150, 30);
        add(btnView);

        model = new DefaultTableModel(new String[]{"ID", "Name", "Designation", "Basic", "HRA", "DA", "PF", "Net Salary"}, 0);
        table = new JTable(model);

        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 200, 700, 230);
        add(sp);

        btnAdd.addActionListener(e -> addEmployee());
        btnView.addActionListener(e -> loadEmployees());

        setVisible(true);
    }

    private void addEmployee() {
        try (Connection con = DriverManager.getConnection(DB_URL, USER, PASS)) {

            String name = txtName.getText();
            String designation = txtDesig.getText();
            double basic = Double.parseDouble(txtBasic.getText());

            double hra = basic * 0.20;
            double da = basic * 0.10;
            double pf = basic * 0.12;
            double net = basic + hra + da - pf;

            String sql = "INSERT INTO employees(name, designation, basic_salary, hra, da, pf, net_salary) VALUES(?,?,?,?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, designation);
            ps.setDouble(3, basic);
            ps.setDouble(4, hra);
            ps.setDouble(5, da);
            ps.setDouble(6, pf);
            ps.setDouble(7, net);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Employee Added Successfully ✔");

            txtName.setText("");
            txtDesig.setText("");
            txtBasic.setText("");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void loadEmployees() {
        try (Connection con = DriverManager.getConnection(DB_URL, USER, PASS)) {

            model.setRowCount(0);

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM employees");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("designation"),
                        rs.getDouble("basic_salary"),
                        rs.getDouble("hra"),
                        rs.getDouble("da"),
                        rs.getDouble("pf"),
                        rs.getDouble("net_salary")
                });
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new EmployeePayroll();
    }
}
