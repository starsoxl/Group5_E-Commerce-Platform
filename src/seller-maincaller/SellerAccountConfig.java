import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

//Seller profile tab; the form edits one structured Seller object.
public class SellerAccountConfig extends JPanel implements ActionListener {
    private final JTextField txtStoreName = new JTextField(22);
    private final JTextField txtOwnerName = new JTextField(22);
    private final JTextField txtEmail = new JTextField(22);
    private final JTextField txtPhone = new JTextField(22);
    private final JTextField txtAddress = new JTextField(22);
    private final DefaultListModel<String> accountModel = new DefaultListModel<String>();
    private final JList<String> accountList = new JList<String>(accountModel);
    private final JButton btnSave = new JButton("Save Changes");
    private final JButton btnClear = new JButton("Clear Fields");
    private Seller seller;

    public SellerAccountConfig() {
        setLayout(new BorderLayout(14, 14));
        setBackground(new Color(222, 213, 191));
        setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel title = new JLabel("Seller Account Configuration");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        JLabel subtitle = new JLabel("Manage your shop information and seller details.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);
        add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 22, 20, 22));
        int row = 0;
        addField(form, row++, "Store Name", txtStoreName);
        addField(form, row++, "Seller / Owner Name", txtOwnerName);
        addField(form, row++, "Email Address", txtEmail);
        addField(form, row++, "Mobile Number", txtPhone);
        addField(form, row++, "Store Address", txtAddress);

        accountList.setVisibleRowCount(5);
        accountList.setFont(new Font("Arial", Font.PLAIN, 13));
        addField(form, row++, "Saved Account Details", new JScrollPane(accountList));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        style(btnClear, new Color(230, 234, 241), new Color(45, 55, 72));
        style(btnSave, new Color(114, 42, 53), Color.WHITE);
        buttons.add(btnClear);
        buttons.add(btnSave);

        add(new JScrollPane(form), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        btnSave.addActionListener(this);
        btnClear.addActionListener(this);
    }

    private void addField(JPanel panel, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 5, 7, 5);
        c.gridy = row; c.gridx = 0; c.anchor = GridBagConstraints.WEST;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        lbl.setForeground(new Color(114, 42, 53));
        panel.add(lbl, c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        if (field instanceof JScrollPane) c.ipady = 65;
        panel.add(field, c);
    }

    private void style(JButton button, Color bg, Color fg) {
        button.setBackground(bg); button.setForeground(fg);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 14, 9, 14));
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == btnSave) {
            try {
                String store = txtStoreName.getText().trim();
                String owner = txtOwnerName.getText().trim();
                String email = txtEmail.getText().trim();
                String phone = txtPhone.getText().trim();
                String address = txtAddress.getText().trim();
                if (seller == null) seller = new Seller("SELLER-001", store, owner, email, phone, address);
                else seller.updateProfile(store, owner, email, phone, address);
                accountModel.clear();
                accountModel.addElement("Seller ID: " + seller.getSellerId());
                accountModel.addElement("Store: " + seller.getStoreName());
                accountModel.addElement("Owner: " + seller.getOwnerName());
                accountModel.addElement("Email: " + seller.getEmail());
                accountModel.addElement("Mobile: " + seller.getPhone());
                accountModel.addElement("Address: " + seller.getAddress());
                JOptionPane.showMessageDialog(this, "Seller account saved successfully.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Information", JOptionPane.WARNING_MESSAGE);
            }
        } else if (event.getSource() == btnClear) {
            txtStoreName.setText(""); txtOwnerName.setText(""); txtEmail.setText("");
            txtPhone.setText(""); txtAddress.setText("");
        }
    }

    public Seller getSeller() { return seller; }
}
