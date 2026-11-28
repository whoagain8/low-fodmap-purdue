import com.google.gson.*;
import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.time.*;
import javax.swing.*;
import java.awt.BorderLayout;

// run: java -cp lib/gson-2.15.0.jar src/Main.java

public void main(String args[]) {
    SwingUtilities.invokeLater(() -> {
        JPanel panel = new JPanel();
        JTextField court = new JTextField("Enter Court");
        JTextField date = new JTextField("Enter Date (YYYY-MM-DD)");

        JTextArea area = new JTextArea();
        area.setEditable(false);
        JScrollPane scroll = new JScrollPane(area);

        JButton check = new JButton("Check");

        check.addActionListener(e -> {
            Brain b = new Brain();
            ArrayList<Item> result = new ArrayList<>();
            area.setText("");
            try {
                result = b.brain(court.getText(), date.getText());
            } catch (MenuException me) {
                area.setText("");
                area.setText(me.getMessage());
            }
            
            for (Item i : result) {
                if (i.label().equals("SAFE") || i.label().equals("INGREDIENTS NOT KNOWN")) {
                    area.append(i.name() + ": " + i.label() + "\n");
                } else {
                    area.append(i.name() + ": " + i.label() + " -> " + String.join(",", i.triggers()) + "\n");

                }
            }
        });

        panel.add(court);
        panel.add(date);
        panel.add(check);
        JFrame frame = new JFrame("Test Window");
        frame.add(panel, BorderLayout.NORTH);
        frame.add(scroll, BorderLayout.CENTER);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 700);
        frame.setVisible(true);
    });
}
