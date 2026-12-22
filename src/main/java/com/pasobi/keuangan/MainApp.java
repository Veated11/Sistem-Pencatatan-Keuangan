package com.pasobi.keuangan;

import com.pasobi.keuangan.service.AuthService;
import com.pasobi.keuangan.service.KeuanganService;
import com.pasobi.keuangan.service.UserAccountService;
import com.pasobi.keuangan.ui.LoginFrame;
import com.pasobi.keuangan.util.ThemeColors;
import java.awt.Color;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class MainApp {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored2) {
            }
        }

        UIManager.put("Panel.background", ThemeColors.BG_MAIN);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageFont", ThemeColors.FONT_BODY);
        UIManager.put("OptionPane.buttonFont", ThemeColors.FONT_BODY_BOLD);
        UIManager.put("TabbedPane.contentOpaque", Boolean.FALSE);

        ConfigurableApplicationContext context = new SpringApplicationBuilder(MainApp.class)
                .headless(false)
                .run(args);

        KeuanganService keuanganService = context.getBean(KeuanganService.class);
        AuthService authService = context.getBean(AuthService.class);
        UserAccountService userAccountService = context.getBean(UserAccountService.class);

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(keuanganService, authService, userAccountService);
            loginFrame.setVisible(true);
        });
    }
}
