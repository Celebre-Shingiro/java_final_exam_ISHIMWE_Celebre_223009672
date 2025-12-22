package sentinel.general;

import javax.swing.*;
import java.awt.*;

public class SentinelOptions extends JFrame{
    JTabbedPane tabs = new JTabbedPane();
    public SentinelOptions(String role, int userId){
        setTitle("===SENTINEL==");
        setSize(1200,600);
        setLayout(new BorderLayout());

        if (role.equalsIgnoreCase("admin")){
            //tabs.add("users", new DashboardPanel());
            tabs.add("Dashboard", new CustomerPanel(userId));
            tabs.add("Users", new UserPanel());
            tabs.add("Devices", new DevicesPanel());
            tabs.add("Sensor Readings", new SensorReadingsPanel());
            tabs.add("Alerts", new AlertsPanel());

        }
        else {
            System.out.println("Null");
            tabs.add("Dashboard", new CustomerPanel(userId));
        }
        setVisible(true);
        add(tabs,BorderLayout.CENTER);
    }
}
