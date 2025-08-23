import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * Configurador y Builder de Aplicación Android Kiosco
 * Permite cambiar URL, nombre de app y generar APK automáticamente
 * 
 * @author Android Kiosco Team
 * @version 1.0
 */
public class AndroidKioskConfigurator extends JFrame {
    
    // Componentes de la interfaz
    private JTextField homeUrlField;
    private JTextField appNameField;
    private JTextArea logArea;
    private JButton saveButton;
    private JButton buildButton;
    private JButton cleanButton;
    
    // Configuración del proyecto
    private String projectPath = "";
    private ProjectConfig currentConfig;
    
    // Executor para operaciones en background
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    
    /**
     * Constructor principal
     */
    public AndroidKioskConfigurator() {
        setTitle("Android Kiosk APK Generator v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setResizable(true);
        
        // Configurar ícono de la aplicación
        try {
            ImageIcon icon = new ImageIcon("app/src/main/res/mipmap-hdpi/ic_launcher.png");
            setIconImage(icon.getImage());
        } catch (Exception e) {
            // Si no se puede cargar el ícono, continuar sin él
        }
        
        // Inicializar configuración
        currentConfig = new ProjectConfig();
        
        // Configurar interfaz
        setupUI();
        
        // Detectar automáticamente el proyecto actual
        detectCurrentProject();
        
        loadSavedConfig();
        
        // Hacer visible
        setVisible(true);
    }
    
    /**
     * Configurar la interfaz de usuario
     */
    private void setupUI() {
        // Panel principal con BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Panel superior para título
        JPanel titlePanel = createTitlePanel();
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        // Panel central para configuración
        JPanel configPanel = createConfigPanel();
        mainPanel.add(configPanel, BorderLayout.CENTER);
        
        // Panel inferior para logs
        JPanel logPanel = createLogPanel();
        mainPanel.add(logPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }
    
    /**
     * Crear panel del título
     */
    private JPanel createTitlePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        // Título principal
        JLabel titleLabel = new JLabel("Android Kiosk APK Generator");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(0, 120, 204));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Subtítulo
        JLabel subtitleLabel = new JLabel("v1.0 - Generador Automático de APKs");
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 16));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        panel.add(Box.createVerticalStrut(10));
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(subtitleLabel);
        panel.add(Box.createVerticalStrut(10));
        
        return panel;
    }
    
    /**
     * Crear panel de configuración
     */
    private JPanel createConfigPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Panel de configuración de la app
        JPanel appConfigPanel = createAppConfigPanel();
        panel.add(appConfigPanel, BorderLayout.CENTER);
        
        // Panel de botones
        JPanel buttonPanel = createButtonPanel();
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    

    
    /**
     * Crear panel de configuración de la aplicación
     */
    private JPanel createAppConfigPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 120, 204), 2),
            "Configuración de la Aplicación",
            0, 0,
            new Font("Arial", Font.BOLD, 14),
            new Color(0, 120, 204)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // URL de Home
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel urlLabel = new JLabel("URL de Home:");
        urlLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(urlLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        homeUrlField = new JTextField(40);
        homeUrlField.setFont(new Font("Arial", Font.PLAIN, 14));
        homeUrlField.setBorder(BorderFactory.createCompoundBorder(
            homeUrlField.getBorder(),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        panel.add(homeUrlField, gbc);
        
        // Nombre de la App
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        JLabel nameLabel = new JLabel("Nombre de la App:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(nameLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        appNameField = new JTextField(40);
        appNameField.setFont(new Font("Arial", Font.PLAIN, 14));
        appNameField.setBorder(BorderFactory.createCompoundBorder(
            appNameField.getBorder(),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        panel.add(appNameField, gbc);
        
        return panel;
    }
    
    /**
     * Crear panel de botones
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        saveButton = new JButton("Guardar Configuración");
        saveButton.setBackground(new Color(0, 120, 204));
        saveButton.setForeground(Color.BLACK);
        saveButton.setFocusPainted(false);
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        saveButton.addActionListener(e -> saveConfiguration());
        
        buildButton = new JButton("Construir APK");
        buildButton.setBackground(new Color(40, 167, 69));
        buildButton.setForeground(Color.BLACK);
        buildButton.setFocusPainted(false);
        buildButton.setFont(new Font("Arial", Font.BOLD, 14));
        buildButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        buildButton.addActionListener(e -> buildAPK());
        
        cleanButton = new JButton("Limpiar Build");
        cleanButton.setBackground(new Color(108, 117, 125));
        cleanButton.setForeground(Color.BLACK);
        cleanButton.setFocusPainted(false);
        cleanButton.setFont(new Font("Arial", Font.BOLD, 14));
        cleanButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        cleanButton.addActionListener(e -> cleanBuild());
        
        panel.add(saveButton);
        panel.add(buildButton);
        panel.add(cleanButton);
        
        return panel;
    }
    
    /**
     * Crear panel de logs
     */
    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(108, 117, 125), 2),
            "Logs de Build",
            0, 0,
            new Font("Arial", Font.BOLD, 14),
            new Color(108, 117, 125)
        ));
        panel.setPreferredSize(new Dimension(800, 200));
        
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBackground(new Color(248, 249, 250));
        logArea.setForeground(new Color(33, 37, 41));
        
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Detectar automáticamente el proyecto en el directorio actual
     */
    private void detectCurrentProject() {
        try {
            // Obtener directorio de trabajo actual
            String currentDir = System.getProperty("user.dir");
            
            // Verificar si es un proyecto Android válido
            if (isValidAndroidProject(currentDir)) {
                projectPath = currentDir;
                loadProjectConfig();
                logMessage("🎯 Proyecto detectado automáticamente en directorio actual");
            } else {
                logMessage("ℹ️ No se detectó proyecto Android en el directorio actual");
            }
        } catch (Exception e) {
            logMessage("⚠️ Error detectando proyecto: " + e.getMessage());
        }
    }
    
    /**
     * Verificar si un directorio es un proyecto Android válido
     */
    private boolean isValidAndroidProject(String dirPath) {
        try {
            // Verificar archivos esenciales de un proyecto Android
            String[] requiredFiles = {
                dirPath + "/app/build.gradle.kts",
                dirPath + "/gradlew.bat",
                dirPath + "/settings.gradle.kts"
            };
            
            for (String filePath : requiredFiles) {
                if (!Files.exists(Paths.get(filePath))) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    

    
    /**
     * Cargar configuración del proyecto seleccionado
     */
    private void loadProjectConfig() {
        if (projectPath == null || projectPath.isEmpty()) {
            return;
        }
        
        try {
            // Buscar archivos de configuración
            String buildGradlePath = projectPath + "/app/build.gradle.kts";
            String stringsPath = projectPath + "/app/src/main/res/values/strings.xml";
            String kioskViewModelPath = projectPath + "/app/src/main/java/com/example/webviewkiosk/KioskViewModel.kt";
            
            currentConfig.setPaths(projectPath, buildGradlePath, stringsPath, kioskViewModelPath);
            
            // Cargar valores actuales
            loadCurrentValues();
            
            logMessage("✅ Proyecto cargado correctamente");
            
        } catch (Exception e) {
            logMessage("❌ Error cargando proyecto: " + e.getMessage());
        }
    }
    
    /**
     * Cargar valores actuales de los archivos
     */
    private void loadCurrentValues() {
        try {
            // Cargar strings.xml
            String stringsPath = currentConfig.getStringsXmlPath();
            if (Files.exists(Paths.get(stringsPath))) {
                String content = new String(Files.readAllBytes(Paths.get(stringsPath)));
                
                // Extraer app_name
                Pattern pattern = Pattern.compile("<string name=\"app_name\">(.*?)</string>");
                Matcher matcher = pattern.matcher(content);
                if (matcher.find()) {
                    appNameField.setText(matcher.group(1));
                }
            }
            
            // Cargar build.gradle.kts (solo para verificar que existe)
            String buildPath = currentConfig.getBuildGradlePath();
            if (!Files.exists(Paths.get(buildPath))) {
                logMessage("⚠️ No se encontró build.gradle.kts");
            }
            
            // Cargar KioskViewModel.kt
            String viewModelPath = currentConfig.getKioskViewModelPath();
            if (Files.exists(Paths.get(viewModelPath))) {
                String content = new String(Files.readAllBytes(Paths.get(viewModelPath)));
                
                // Extraer HOME_URL
                Pattern pattern = Pattern.compile("const val HOME_URL = \"(.*?)\"");
                Matcher matcher = pattern.matcher(content);
                if (matcher.find()) {
                    homeUrlField.setText(matcher.group(1));
                }
            }
            
        } catch (Exception e) {
            logMessage("❌ Error cargando valores actuales: " + e.getMessage());
        }
    }
    
    /**
     * Guardar configuración en los archivos del proyecto
     */
    private void saveConfiguration() {
        if (projectPath == null || projectPath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero selecciona un proyecto", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Validar campos
        if (homeUrlField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La URL de Home es obligatoria", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (appNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre de la aplicación es obligatorio", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            // Crear backup
            createBackup();
            
                    // Actualizar archivos
        updateStringsXml();
        updateKioskViewModel();
        
        logMessage("✅ Configuración guardada correctamente");
            JOptionPane.showMessageDialog(this, "Configuración guardada correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            logMessage("❌ Error guardando configuración: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Error guardando configuración: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Crear backup de los archivos originales
     */
    private void createBackup() {
        try {
            String backupDir = projectPath + "/backup_config";
            Files.createDirectories(Paths.get(backupDir));
            
            String[] filesToBackup = {
                currentConfig.getStringsXmlPath(),
                currentConfig.getKioskViewModelPath(),
                currentConfig.getBuildGradlePath()
            };
            
            for (String filePath : filesToBackup) {
                if (Files.exists(Paths.get(filePath))) {
                    String filename = Paths.get(filePath).getFileName().toString();
                    String backupPath = backupDir + "/" + filename + ".backup";
                    Files.copy(Paths.get(filePath), Paths.get(backupPath), StandardCopyOption.REPLACE_EXISTING);
                }
            }
            
            logMessage("💾 Backup creado en carpeta 'backup_config'");
            
        } catch (Exception e) {
            logMessage("⚠️ Error creando backup: " + e.getMessage());
        }
    }
    
    /**
     * Actualizar strings.xml con el nuevo nombre de la aplicación
     */
    private void updateStringsXml() throws IOException {
        String stringsPath = currentConfig.getStringsXmlPath();
        if (!Files.exists(Paths.get(stringsPath))) {
            return;
        }
        
        String content = new String(Files.readAllBytes(Paths.get(stringsPath)));
        
        // Reemplazar app_name
        Pattern pattern = Pattern.compile("<string name=\"app_name\">.*?</string>", Pattern.DOTALL);
        String newString = "<string name=\"app_name\">" + appNameField.getText() + "</string>";
        content = pattern.matcher(content).replaceAll(newString);
        
        Files.write(Paths.get(stringsPath), content.getBytes());
        logMessage("📱 Nombre de app actualizado: " + appNameField.getText());
    }
    
    /**
     * Actualizar KioskViewModel.kt con la nueva URL
     */
    private void updateKioskViewModel() throws IOException {
        String viewModelPath = currentConfig.getKioskViewModelPath();
        if (!Files.exists(Paths.get(viewModelPath))) {
            return;
        }
        
        String content = new String(Files.readAllBytes(Paths.get(viewModelPath)));
        
        // Reemplazar HOME_URL
        Pattern pattern = Pattern.compile("const val HOME_URL = \".*?\"");
        String newString = "const val HOME_URL = \"" + homeUrlField.getText() + "\"";
        content = pattern.matcher(content).replaceAll(newString);
        
        Files.write(Paths.get(viewModelPath), content.getBytes());
        logMessage("🌐 URL de Home actualizada: " + homeUrlField.getText());
    }
    

    
    /**
     * Construir APK usando Gradle
     */
    private void buildAPK() {
        if (projectPath == null || projectPath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero selecciona un proyecto", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Ejecutar build en background
        executor.submit(() -> {
            try {
                logMessage("🔨 Iniciando build del APK...");
                
                // Verificar si existe gradlew
                String gradlewPath = projectPath + (System.getProperty("os.name").toLowerCase().contains("windows") ? "/gradlew.bat" : "/gradlew");
                if (!Files.exists(Paths.get(gradlewPath))) {
                    logMessage("❌ No se encontró gradlew en el proyecto");
                    return;
                }
                
                // Ejecutar clean
                logMessage("🧹 Ejecutando clean...");
                ProcessBuilder cleanBuilder = new ProcessBuilder(gradlewPath, "clean");
                cleanBuilder.directory(new File(projectPath));
                Process cleanProcess = cleanBuilder.start();
                
                // Leer output del clean
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(cleanProcess.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        logMessage("🧹 " + line);
                    }
                }
                
                int cleanExitCode = cleanProcess.waitFor();
                if (cleanExitCode == 0) {
                    logMessage("✅ Clean completado");
                } else {
                    logMessage("⚠️ Clean con warnings");
                }
                
                // Ejecutar assembleRelease
                logMessage("🔨 Construyendo APK Release...");
                ProcessBuilder buildBuilder = new ProcessBuilder(gradlewPath, "assembleRelease");
                buildBuilder.directory(new File(projectPath));
                Process buildProcess = buildBuilder.start();
                
                // Leer output del build
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(buildProcess.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        logMessage("🔨 " + line);
                    }
                }
                
                int buildExitCode = buildProcess.waitFor();
                if (buildExitCode == 0) {
                    logMessage("✅ APK construido exitosamente!");
                    
                    // Buscar el APK generado
                    String apkPath = projectPath + "/app/build/outputs/apk/release";
                    if (Files.exists(Paths.get(apkPath))) {
                        File apkDir = new File(apkPath);
                        File[] apkFiles = apkDir.listFiles((dir, name) -> name.endsWith(".apk"));
                        
                        if (apkFiles != null && apkFiles.length > 0) {
                            File apkFile = apkFiles[0];
                            logMessage("📱 APK generado: " + apkFile.getAbsolutePath());
                            
                                                         // Crear carpeta APKs si no existe
                             String apksDir = projectPath + "/APKs";
                             Files.createDirectories(Paths.get(apksDir));
                             
                             // Copiar APK a la carpeta APKs
                             String projectApk = apksDir + "/" + appNameField.getText() + ".apk";
                             Files.copy(apkFile.toPath(), Paths.get(projectApk), StandardCopyOption.REPLACE_EXISTING);
                             logMessage("📁 APK copiado a: " + projectApk);
                            
                            SwingUtilities.invokeLater(() -> {
                                JOptionPane.showMessageDialog(AndroidKioskConfigurator.this, 
                                    "APK construido exitosamente!\nUbicación: " + projectApk, 
                                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
                            });
                        } else {
                            logMessage("❌ No se encontró el APK generado");
                        }
                    } else {
                        logMessage("❌ Directorio de salida no encontrado");
                    }
                } else {
                    logMessage("❌ Error en el build");
                }
                
            } catch (Exception e) {
                logMessage("❌ Error durante el build: " + e.getMessage());
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(AndroidKioskConfigurator.this, 
                        "Error durante el build: " + e.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        });
    }
    
    /**
     * Limpiar build del proyecto
     */
    private void cleanBuild() {
        if (projectPath == null || projectPath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero selecciona un proyecto", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        executor.submit(() -> {
            try {
                logMessage("🧹 Limpiando build...");
                
                String gradlewPath = projectPath + (System.getProperty("os.name").toLowerCase().contains("windows") ? "/gradlew.bat" : "/gradlew");
                if (!Files.exists(Paths.get(gradlewPath))) {
                    logMessage("❌ No se encontró gradlew en el proyecto");
                    return;
                }
                
                ProcessBuilder cleanBuilder = new ProcessBuilder(gradlewPath, "clean");
                cleanBuilder.directory(new File(projectPath));
                Process cleanProcess = cleanBuilder.start();
                
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(cleanProcess.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        logMessage("🧹 " + line);
                    }
                }
                
                int exitCode = cleanProcess.waitFor();
                if (exitCode == 0) {
                    logMessage("✅ Build limpiado exitosamente");
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(AndroidKioskConfigurator.this, 
                            "Build limpiado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    });
                } else {
                    logMessage("⚠️ Clean con warnings");
                }
                
            } catch (Exception e) {
                logMessage("❌ Error limpiando build: " + e.getMessage());
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(AndroidKioskConfigurator.this, 
                        "Error limpiando build: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        });
    }
    
    /**
     * Agregar mensaje al log
     */
    private void logMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = java.time.LocalTime.now().toString().substring(0, 8);
            String logEntry = "[" + timestamp + "] " + sanitizeSymbols(message) + "\n";
            logArea.append(logEntry);
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    /**
     * Reemplaza emojis/símbolos no soportados por equivalentes ASCII
     */
    private String sanitizeSymbols(String s) {
        if (s == null) return "";
        String out = s;
        // eliminar variation selector
        out = out.replace("\uFE0F", "");
        // mapeos comunes usados en la UI/log
        out = out.replace("✅", "[OK]");
        out = out.replace("❌", "[ERROR]");
        out = out.replace("⚠️", "[WARN]");
        out = out.replace("ℹ️", "[INFO]");
        out = out.replace("🔨", "[BUILD]");
        out = out.replace("🧹", "[CLEAN]");
        out = out.replace("💾", "[BACKUP]");
        out = out.replace("📋", "[LOG]");
        out = out.replace("📱", "[APK]");
        out = out.replace("🎯", "[PROYECTO]");
        out = out.replace("📁", "[FILE]");
        out = out.replace("🔧", "");
        out = out.replace("⚙️", "");
        out = out.replace("👑", "");
        return out;
    }
    
    /**
     * Cargar configuración guardada
     */
    private void loadSavedConfig() {
        try {
            File configFile = new File("kiosk_configurator.json");
            if (configFile.exists()) {
                // Aquí podrías implementar carga de configuración JSON si lo deseas
                logMessage("💾 Configuración cargada");
            }
        } catch (Exception e) {
            logMessage("⚠️ Error cargando configuración: " + e.getMessage());
        }
    }
    
    /**
     * Guardar configuración
     */
    private void saveConfig() {
        try {
            // Aquí podrías implementar guardado de configuración JSON si lo deseas
            logMessage("💾 Configuración guardada");
        } catch (Exception e) {
            logMessage("⚠️ Error guardando configuración: " + e.getMessage());
        }
    }
    
    /**
     * Clase para manejar la configuración del proyecto
     */
    private static class ProjectConfig {
        private String projectPath;
        private String buildGradlePath;
        private String stringsXmlPath;
        private String kioskViewModelPath;
        
        public void setPaths(String projectPath, String buildGradlePath, String stringsXmlPath, String kioskViewModelPath) {
            this.projectPath = projectPath;
            this.buildGradlePath = buildGradlePath;
            this.stringsXmlPath = stringsXmlPath;
            this.kioskViewModelPath = kioskViewModelPath;
        }
        
        public String getProjectPath() { return projectPath; }
        public String getBuildGradlePath() { return buildGradlePath; }
        public String getStringsXmlPath() { return stringsXmlPath; }
        public String getKioskViewModelPath() { return kioskViewModelPath; }
    }
    
    /**
     * Método principal
     */
    public static void main(String[] args) {
        // Configurar look and feel del sistema
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Usar look and feel por defecto si falla
        }
        
        // Ejecutar en EDT
        SwingUtilities.invokeLater(() -> {
            new AndroidKioskConfigurator();
        });
    }
}
