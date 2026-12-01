import javax.swing.SwingUtilities;

//Application entry point for the seller-maincaller module.
public class MainCaller {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new SellerConfig().setVisible(true);
            }
        });
    }
}
