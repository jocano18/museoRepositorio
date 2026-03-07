package gui;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import repository.*;
import security.*;
import service.*;

public class MainGUI extends JFrame {
    private final ArtworkRepository artworkRepository;
    private final MuseumRepository museumRepository;
    private final UserRepository userRepository;
    private final LoanRepository loanRepository;
    private final RoomRepository roomRepository;
    
    private final ArtworkService artworkService;
    private final RestorationService restorationService;
    private final LoanService loanService;
    private final ValuationService valuationService;
    private final MuseumService museumService;
    private final RoomService roomService;
    private final AuthenticationService authenticationService;
    private final PermissionChecker permissionChecker;
    
    private User currentUser;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JLabel lblUserInfo;
    
    public MainGUI() {
        this.artworkRepository = new InMemoryArtworkRepository();
        this.museumRepository = new InMemoryMuseumRepository();
        this.userRepository = new InMemoryUserRepository();
        this.loanRepository = new InMemoryLoanRepository();
        this.roomRepository = new InMemoryRoomRepository();
        
        this.artworkService = new ArtworkServiceImpl(artworkRepository);
        this.restorationService = new RestorationServiceImpl(artworkRepository, loanRepository);
        this.loanService = new LoanServiceImpl(loanRepository, artworkRepository, museumRepository);
        this.valuationService = new ValuationServiceImpl(artworkRepository);
        this.museumService = new MuseumServiceImpl(museumRepository);
        this.roomService = new RoomServiceImpl(roomRepository, artworkRepository);
        this.authenticationService = new AuthenticationServiceImpl(userRepository);
        this.permissionChecker = new PermissionCheckerImpl(authenticationService);
        
        initializeDefaultData();
        setupFrame();
        setupMenuBar();
        showLoginPanel();
    }
    
    private void initializeDefaultData() {
        userRepository.save(new User("director", "director123", UserRole.DIRECTOR));
        userRepository.save(new User("restorer", "restorer123", UserRole.CHIEF_RESTORER));
        userRepository.save(new User("catalog", "catalog123", UserRole.CATALOG_MANAGER));
        userRepository.save(new User("visitor", "visitor123", UserRole.VISITOR));
        
        artworkService.addPainting("Picasso", "Modern", 50000.0, 
                LocalDate.of(1930, 5, 15), LocalDate.of(2020, 1, 10),
                "Cubism", "Oil on canvas");
        artworkService.addSculpture("Michelangelo", "Renaissance", 150000.0,
                LocalDate.of(1500, 8, 20), LocalDate.of(2019, 6, 5),
                "Renaissance", "Marble");
        artworkService.addPainting("Van Gogh", "Post-Impressionism", 80000.0,
                LocalDate.of(1889, 9, 1), LocalDate.of(2021, 3, 20),
                "Post-Impressionism", "Oil on canvas");
        artworkService.addSculpture("Rodin", "Modern", 75000.0,
                LocalDate.of(1902, 4, 15), LocalDate.of(2018, 11, 30),
                "Modern", "Bronze");
        artworkService.addOtherObject("Unknown", "Baroque", 25000.0,
                LocalDate.of(1700, 1, 1), LocalDate.of(2017, 8, 15));
        
        museumService.addMuseum("Louvre", "Paris, France");
        museumService.addMuseum("Metropolitan", "New York, USA");
        museumService.addMuseum("British Museum", "London, UK");
        
        roomService.addRoom("Renaissance Hall");
        roomService.addRoom("Modern Art Gallery");
        roomService.addRoom("Sculpture Court");
        
        String renaissanceHallId = roomRepository.findByName("Renaissance Hall").get().getId();
        String modernArtGalleryId = roomRepository.findByName("Modern Art Gallery").get().getId();
        String sculptureCourtId = roomRepository.findByName("Sculpture Court").get().getId();
        
        for (Artwork artwork : artworkRepository.findAll()) {
            if (artwork instanceof Painting) {
                roomService.addArtworkToRoom(modernArtGalleryId, artwork.getId());
            } else if (artwork instanceof Sculpture) {
                roomService.addArtworkToRoom(sculptureCourtId, artwork.getId());
            } else {
                roomService.addArtworkToRoom(renaissanceHallId, artwork.getId());
            }
        }
    }
    
    private void setupFrame() {
        setTitle("Museum Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(ColorConstants.LIGHT_BLUE);
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ColorConstants.LIGHT_BLUE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel lblTitle = new JLabel("Museo - Sistema de Gestión");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(ColorConstants.BLACK);
        
        lblUserInfo = new JLabel("No conectado");
        lblUserInfo.setFont(new Font("Arial", Font.PLAIN, 14));
        lblUserInfo.setForeground(ColorConstants.BLACK);
        
        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(lblUserInfo, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(ColorConstants.LIGHT_BLUE);
        
        JMenu menu = new JMenu("Archivo");
        menu.setForeground(ColorConstants.BLACK);
        
        JMenuItem logoutItem = new JMenuItem("Cerrar Sesión");
        logoutItem.setForeground(ColorConstants.BLACK);
        logoutItem.addActionListener(e -> logout());
        menu.add(logoutItem);
        
        JMenuItem exitItem = new JMenuItem("Salir");
        exitItem.setForeground(ColorConstants.BLACK);
        exitItem.addActionListener(e -> System.exit(0));
        menu.add(exitItem);
        
        menuBar.add(menu);
        setJMenuBar(menuBar);
    }
    
    private void showLoginPanel() {
        JPanel loginPanel = createPanel();
        
        JLabel lblLoginTitle = new JLabel("INICIO DE SESIÓN");
        lblLoginTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblLoginTitle.setForeground(ColorConstants.BLACK);
        lblLoginTitle.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(ColorConstants.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorConstants.PRIMARY_BLUE, 2),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel lblUsername = new JLabel("Usuario:");
        lblUsername.setForeground(ColorConstants.BLACK);
        lblUsername.setFont(new Font("Arial", Font.BOLD, 14));
        
        JTextField txtUsername = new JTextField(20);
        txtUsername.setFont(new Font("Arial", Font.PLAIN, 14));
        txtUsername.setForeground(ColorConstants.BLACK);
        txtUsername.setBackground(ColorConstants.WHITE);
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorConstants.PRIMARY_BLUE),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        
        JLabel lblPassword = new JLabel("Contraseña:");
        lblPassword.setForeground(ColorConstants.BLACK);
        lblPassword.setFont(new Font("Arial", Font.BOLD, 14));
        
        JPasswordField txtPassword = new JPasswordField(20);
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        txtPassword.setForeground(ColorConstants.BLACK);
        txtPassword.setBackground(ColorConstants.WHITE);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorConstants.PRIMARY_BLUE),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        
        JButton btnLogin = createBlueButton("Iniciar Sesión");
        btnLogin.addActionListener(e -> {
            try {
                currentUser = authenticationService.login(txtUsername.getText(), 
                        new String(txtPassword.getPassword()));
                lblUserInfo.setText("Usuario: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
                showMainMenu();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), 
                        "Error de autenticación", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        JLabel lblHint = new JLabel("Usuarios: director, restorer, catalog, visitor");
        lblHint.setForeground(ColorConstants.BLACK);
        lblHint.setFont(new Font("Arial", Font.ITALIC, 11));
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(lblLoginTitle, gbc);
        
        gbc.gridwidth = 1; gbc.gridy = 1; gbc.gridx = 0;
        formPanel.add(lblUsername, gbc);
        gbc.gridx = 1;
        formPanel.add(txtUsername, gbc);
        
        gbc.gridy = 2; gbc.gridx = 0;
        formPanel.add(lblPassword, gbc);
        gbc.gridx = 1;
        formPanel.add(txtPassword, gbc);
        
        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        formPanel.add(btnLogin, gbc);
        
        gbc.gridy = 4;
        formPanel.add(lblHint, gbc);
        
        loginPanel.add(Box.createVerticalGlue());
        loginPanel.add(formPanel);
        loginPanel.add(Box.createVerticalGlue());
        
        mainPanel.add(loginPanel, "LOGIN");
        cardLayout.show(mainPanel, "LOGIN");
    }
    
    private void showMainMenu() {
        mainPanel.removeAll();
        
        JPanel menuPanel = createPanel();
        menuPanel.setLayout(new BorderLayout(20, 20));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        
        JLabel lblWelcome = new JLabel("Bienvenido, " + currentUser.getUsername());
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 20));
        lblWelcome.setForeground(ColorConstants.BLACK);
        
        JPanel buttonsPanel = new JPanel(new GridLayout(0, 2, 15, 15));
        buttonsPanel.setBackground(ColorConstants.LIGHT_BLUE);
        
        // Role-based buttons
        if (currentUser.getRole() == UserRole.CATALOG_MANAGER || 
            currentUser.getRole() == UserRole.DIRECTOR) {
            buttonsPanel.add(createMenuButton("Gestión de Catálogo", e -> showCatalogPanel()));
        }
        
        if (currentUser.getRole() == UserRole.CHIEF_RESTORER || 
            currentUser.getRole() == UserRole.DIRECTOR) {
            buttonsPanel.add(createMenuButton("Gestión de Restauraciones", e -> showRestorationPanel()));
        }
        
        if (currentUser.getRole() == UserRole.DIRECTOR) {
            buttonsPanel.add(createMenuButton("Gestión de Préstamos", e -> showLoanPanel()));
            buttonsPanel.add(createMenuButton("Valoración Total", e -> showValuationPanel()));
            buttonsPanel.add(createMenuButton("Gestión de Museos", e -> showMuseumPanel()));
            buttonsPanel.add(createMenuButton("Obras Dadas de Baja", e -> showBajasPanel()));
        }
        
        buttonsPanel.add(createMenuButton("Ver Obras por Salas", e -> showVisitorViewPanel()));
        
        menuPanel.add(lblWelcome, BorderLayout.NORTH);
        menuPanel.add(buttonsPanel, BorderLayout.CENTER);
        
        mainPanel.add(menuPanel, "MENU");
        cardLayout.show(mainPanel, "MENU");
        
        revalidate();
        repaint();
    }
    
    private void showCatalogPanel() {
        JPanel panel = createPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblTitle = new JLabel("Gestión de Catálogo de Obras");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(ColorConstants.BLACK);
        
        String[] columns = {"ID", "Tipo", "Autor", "Período", "Valor", "Estado"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(tableModel);
        table.setBackground(ColorConstants.WHITE);
        table.setForeground(ColorConstants.BLACK);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setBackground(ColorConstants.BLACK);
        table.getTableHeader().setForeground(ColorConstants.WHITE);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(ColorConstants.PRIMARY_BLUE));
        
        // Load data
        loadArtworkTable(tableModel);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(ColorConstants.LIGHT_BLUE);
        
        JButton btnAddPainting = createBlueButton("Agregar Pintura");
        btnAddPainting.addActionListener(e -> showAddPaintingDialog(tableModel));
        
        JButton btnAddSculpture = createBlueButton("Agregar Escultura");
        btnAddSculpture.addActionListener(e -> showAddSculptureDialog(tableModel));
        
        JButton btnAddOther = createBlueButton("Agregar Otro Objeto");
        btnAddOther.addActionListener(e -> showAddOtherObjectDialog(tableModel));
        
        JButton btnDelete = createBlueButton("Eliminar");
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) tableModel.getValueAt(row, 0);
                String fullId = null;
                for (Artwork a : artworkService.getAllArtworks()) {
                    if (a.getId().startsWith(id)) {
                        fullId = a.getId();
                        break;
                    }
                }
                if (fullId != null) {
                    int confirm = JOptionPane.showConfirmDialog(this,
                        "¿Está seguro de eliminar esta obra?\nEsta acción no se puede deshacer.",
                        "Confirmar Eliminación",
                        JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        artworkService.deleteArtwork(fullId);
                        loadArtworkTable(tableModel);
                    }
                }
            }
        });
        
        JButton btnBaja = createBlueButton("Dar de Baja");
        btnBaja.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String idPrefix = (String) tableModel.getValueAt(row, 0);
                String fullId = null;
                for (Artwork a : artworkService.getAllArtworks()) {
                    if (a.getId().startsWith(idPrefix)) {
                        fullId = a.getId();
                        break;
                    }
                }
                
                if (fullId != null) {
                    Artwork artwork = artworkService.findArtworkById(fullId);
                    
                    if (artwork.getStatus() == ArtworkStatus.LOANED) {
                        JOptionPane.showMessageDialog(this, 
                            "No se puede dar de baja una obra prestada", 
                            "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    int confirm = JOptionPane.showConfirmDialog(this,
                        "¿Está seguro de dar de baja esta obra dañada?",
                        "Confirmar Baja",
                        JOptionPane.YES_NO_OPTION);
                    
                    if (confirm == JOptionPane.YES_OPTION) {
                        try {
                            artworkService.bajaArtwork(fullId);
                            loadArtworkTable(tableModel);
                            JOptionPane.showMessageDialog(this, "Obra dada de baja correctamente");
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(this, ex.getMessage(), 
                                "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
        });
        
        JButton btnBack = createBlueButton("Volver");
        btnBack.addActionListener(e -> showMainMenu());
        
        JPanel topButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topButtonPanel.setBackground(ColorConstants.LIGHT_BLUE);
        topButtonPanel.add(btnAddPainting);
        topButtonPanel.add(btnAddSculpture);
        topButtonPanel.add(btnAddOther);
        topButtonPanel.add(btnDelete);
        
        if (permissionChecker.canDirector()) {
            topButtonPanel.add(btnBaja);
        }
        
        JPanel bottomButtonPanel = new JPanel();
        bottomButtonPanel.setBackground(ColorConstants.LIGHT_BLUE);
        bottomButtonPanel.add(btnBack);
        
        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(topButtonPanel, BorderLayout.SOUTH);
        panel.add(bottomButtonPanel, BorderLayout.AFTER_LAST_LINE);
        
        mainPanel.add(panel, "CATALOG");
        cardLayout.show(mainPanel, "CATALOG");
    }
    
    private void loadArtworkTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Artwork artwork : artworkService.getAllArtworks()) {
            if (artwork.getStatus() == ArtworkStatus.DADA_DE_BAJA) {
                continue;
            }
            model.addRow(new Object[]{
                artwork.getId().substring(0, 8),
                artwork.getArtworkType(),
                artwork.getAuthor(),
                artwork.getPeriod(),
                "$" + artwork.getEconomicValue(),
                artwork.getStatus()
            });
        }
    }
    
    private void showAddPaintingDialog(DefaultTableModel tableModel) {
        JTextField txtAuthor = new JTextField();
        txtAuthor.setForeground(ColorConstants.BLACK);
        txtAuthor.setBackground(ColorConstants.WHITE);
        JTextField txtPeriod = new JTextField();
        txtPeriod.setForeground(ColorConstants.BLACK);
        txtPeriod.setBackground(ColorConstants.WHITE);
        JTextField txtValue = new JTextField();
        txtValue.setForeground(ColorConstants.BLACK);
        txtValue.setBackground(ColorConstants.WHITE);
        JTextField txtStyle = new JTextField();
        txtStyle.setForeground(ColorConstants.BLACK);
        txtStyle.setBackground(ColorConstants.WHITE);
        JTextField txtTechnique = new JTextField();
        txtTechnique.setForeground(ColorConstants.BLACK);
        txtTechnique.setBackground(ColorConstants.WHITE);
        
        Object[] message = {
            "Autor:", txtAuthor,
            "Período:", txtPeriod,
            "Valor Económico:", txtValue,
            "Estilo:", txtStyle,
            "Técnica:", txtTechnique
        };
        
        int option = JOptionPane.showConfirmDialog(this, message, 
                "Agregar Pintura", JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            try {
                artworkService.addPainting(txtAuthor.getText(), txtPeriod.getText(),
                        Double.parseDouble(txtValue.getText()), LocalDate.now(), LocalDate.now(),
                        txtStyle.getText(), txtTechnique.getText());
                loadArtworkTable(tableModel);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
    
    private void showAddSculptureDialog(DefaultTableModel tableModel) {
        JTextField txtAuthor = new JTextField();
        txtAuthor.setForeground(ColorConstants.BLACK);
        txtAuthor.setBackground(ColorConstants.WHITE);
        JTextField txtPeriod = new JTextField();
        txtPeriod.setForeground(ColorConstants.BLACK);
        txtPeriod.setBackground(ColorConstants.WHITE);
        JTextField txtValue = new JTextField();
        txtValue.setForeground(ColorConstants.BLACK);
        txtValue.setBackground(ColorConstants.WHITE);
        JTextField txtStyle = new JTextField();
        txtStyle.setForeground(ColorConstants.BLACK);
        txtStyle.setBackground(ColorConstants.WHITE);
        JTextField txtMaterial = new JTextField();
        txtMaterial.setForeground(ColorConstants.BLACK);
        txtMaterial.setBackground(ColorConstants.WHITE);
        
        Object[] message = {
            "Autor:", txtAuthor,
            "Período:", txtPeriod,
            "Valor Económico:", txtValue,
            "Estilo:", txtStyle,
            "Material:", txtMaterial
        };
        
        int option = JOptionPane.showConfirmDialog(this, message, 
                "Agregar Escultura", JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            try {
                artworkService.addSculpture(txtAuthor.getText(), txtPeriod.getText(),
                        Double.parseDouble(txtValue.getText()), LocalDate.now(), LocalDate.now(),
                        txtStyle.getText(), txtMaterial.getText());
                loadArtworkTable(tableModel);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
    
    private void showAddOtherObjectDialog(DefaultTableModel tableModel) {
        JTextField txtAuthor = new JTextField();
        txtAuthor.setForeground(ColorConstants.BLACK);
        txtAuthor.setBackground(ColorConstants.WHITE);
        JTextField txtPeriod = new JTextField();
        txtPeriod.setForeground(ColorConstants.BLACK);
        txtPeriod.setBackground(ColorConstants.WHITE);
        JTextField txtValue = new JTextField();
        txtValue.setForeground(ColorConstants.BLACK);
        txtValue.setBackground(ColorConstants.WHITE);
        
        Object[] message = {
            "Autor:", txtAuthor,
            "Período:", txtPeriod,
            "Valor Económico:", txtValue
        };
        
        int option = JOptionPane.showConfirmDialog(this, message, 
                "Agregar Otro Objeto", JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            try {
                artworkService.addOtherObject(txtAuthor.getText(), txtPeriod.getText(),
                        Double.parseDouble(txtValue.getText()), LocalDate.now(), LocalDate.now());
                loadArtworkTable(tableModel);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
    
    private void showRestorationPanel() {
        JPanel panel = createPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblTitle = new JLabel("Gestión de Restauraciones");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(ColorConstants.BLACK);
        
        String[] columns = {"ID", "Autor", "Estado", "Última Restauración"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(tableModel);
        table.setBackground(ColorConstants.WHITE);
        table.setForeground(ColorConstants.BLACK);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setBackground(ColorConstants.BLACK);
        table.getTableHeader().setForeground(ColorConstants.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(table);
        
        for (Artwork artwork : artworkService.getAllArtworks()) {
            if (artwork.getStatus() == ArtworkStatus.DADA_DE_BAJA) {
                continue;
            }
            String lastRestoration = "";
            if (!artwork.getRestorationHistory().isEmpty()) {
                Restoration last = artwork.getRestorationHistory()
                        .get(artwork.getRestorationHistory().size() - 1);
                lastRestoration = last.getEndDate() != null ? 
                        last.getEndDate().toString() : "En proceso";
            }
            tableModel.addRow(new Object[]{
                artwork.getId().substring(0, 8),
                artwork.getAuthor(),
                artwork.getStatus(),
                lastRestoration
            });
        }
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(ColorConstants.LIGHT_BLUE);
        
        JButton btnStartRestoration = createBlueButton("Iniciar Restauración");
        btnStartRestoration.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) tableModel.getValueAt(row, 0);
                String fullId = null;
                for (Artwork a : artworkService.getAllArtworks()) {
                    if (a.getId().startsWith(id)) {
                        fullId = a.getId();
                        break;
                    }
                }
                if (fullId != null) {
                    String type = JOptionPane.showInputDialog(this, 
                            "Tipo de restauración:", "Restauración");
                    if (type != null) {
                        try {
                            restorationService.startRestoration(fullId, type, true);
                            showRestorationPanel();
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(this, ex.getMessage());
                        }
                    }
                }
            }
        });
        
        JButton btnCompleteRestoration = createBlueButton("Completar Restauración");
        btnCompleteRestoration.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) tableModel.getValueAt(row, 0);
                String fullId = null;
                for (Artwork a : artworkService.getAllArtworks()) {
                    if (a.getId().startsWith(id)) {
                        fullId = a.getId();
                        break;
                    }
                }
                if (fullId != null) {
                    try {
                        restorationService.completeRestoration(fullId, LocalDate.now());
                        showRestorationPanel();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, ex.getMessage());
                    }
                }
            }
        });
        
        JButton btnHistory = createBlueButton("Ver Historial");
        btnHistory.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) tableModel.getValueAt(row, 0);
                String fullId = null;
                for (Artwork a : artworkService.getAllArtworks()) {
                    if (a.getId().startsWith(id)) {
                        fullId = a.getId();
                        break;
                    }
                }
                if (fullId != null) {
                    List<Restoration> history = restorationService.getRestorationHistory(fullId);
                    StringBuilder sb = new StringBuilder("Historial de Restauraciones:\n\n");
                    for (Restoration r : history) {
                        sb.append("Tipo: ").append(r.getTypeOfRestoration()).append("\n");
                        sb.append("Inicio: ").append(r.getStartDate()).append("\n");
                        sb.append("Fin: ").append(r.getEndDate() != null ? r.getEndDate() : "N/A").append("\n\n");
                    }
                    JOptionPane.showMessageDialog(this, sb.toString());
                }
            }
        });
        
        JButton btnAutoProcess = createBlueButton("Proceso Automático (5 años)");
        btnAutoProcess.addActionListener(e -> {
            restorationService.processAutomaticRestorations();
            showRestorationPanel();
        });
        
        // Botón para dar de baja obra dañada que no se puede reparar
        JButton btnBaja = createBlueButton("Dar de Baja");
        btnBaja.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) tableModel.getValueAt(row, 0);
                String fullId = null;
                for (Artwork a : artworkService.getAllArtworks()) {
                    if (a.getId().startsWith(id)) {
                        fullId = a.getId();
                        break;
                    }
                }
                if (fullId != null) {
                    Artwork artwork = artworkService.findArtworkById(fullId);
                    if (artwork.getStatus() == ArtworkStatus.LOANED) {
                        JOptionPane.showMessageDialog(this, 
                            "No se puede dar de baja una obra prestada", 
                            "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    int confirm = JOptionPane.showConfirmDialog(this,
                        "¿Está seguro de dar de baja esta obra dañada?\n" +
                        "Esta acción no se puede deshacer.",
                        "Confirmar Baja",
                        JOptionPane.YES_NO_OPTION);
                    
                    if (confirm == JOptionPane.YES_OPTION) {
                        try {
                            artworkService.bajaArtwork(fullId);
                            showRestorationPanel();
                            JOptionPane.showMessageDialog(this, "Obra dada de baja correctamente");
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(this, ex.getMessage(), 
                                "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
        });
        
        JButton btnBack = createBlueButton("Volver");
        btnBack.addActionListener(e -> showMainMenu());
        
        buttonPanel.add(btnStartRestoration);
        buttonPanel.add(btnCompleteRestoration);
        buttonPanel.add(btnHistory);
        buttonPanel.add(btnAutoProcess);
        buttonPanel.add(btnBaja);
        buttonPanel.add(btnBack);
        
        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        mainPanel.add(panel, "RESTORATION");
        cardLayout.show(mainPanel, "RESTORATION");
    }
    
    private void showLoanPanel() {
        JPanel panel = createPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblTitle = new JLabel("Gestión de Préstamos");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(ColorConstants.BLACK);
        
        String[] columns = {"ID", "Obra", "Museo", "Tarifa", "Período", "Estado"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(tableModel);
        table.setBackground(ColorConstants.WHITE);
        table.setForeground(ColorConstants.BLACK);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setBackground(ColorConstants.BLACK);
        table.getTableHeader().setForeground(ColorConstants.WHITE);
        
        for (Loan loan : loanService.getAllLoans()) {
            Artwork artwork = artworkService.findArtworkById(loan.getArtworkId());
            String artworkName = artwork != null ? artwork.getAuthor() : "Desconocido";
            tableModel.addRow(new Object[]{
                loan.getId().substring(0, 8),
                artworkName,
                loan.getTargetMuseum().getName(),
                "$" + loan.getFee(),
                loan.getLoanPeriodStart() + " a " + loan.getLoanPeriodEnd(),
                loan.getStatus()
            });
        }
        
        JScrollPane scrollPane = new JScrollPane(table);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(ColorConstants.LIGHT_BLUE);
        
        JButton btnNewLoan = createBlueButton("Nuevo Préstamo");
        btnNewLoan.addActionListener(e -> showNewLoanDialog(tableModel));
        
        JButton btnComplete = createBlueButton("Completar Préstamo");
        btnComplete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) tableModel.getValueAt(row, 0);
                for (Loan l : loanService.getAllLoans()) {
                    if (l.getId().startsWith(id)) {
                        loanService.completeLoan(l.getId());
                        break;
                    }
                }
                showLoanPanel();
            }
        });
        
        JButton btnBack = createBlueButton("Volver");
        btnBack.addActionListener(e -> showMainMenu());
        
        buttonPanel.add(btnNewLoan);
        buttonPanel.add(btnComplete);
        buttonPanel.add(btnBack);
        
        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        mainPanel.add(panel, "LOAN");
        cardLayout.show(mainPanel, "LOAN");
    }
    
    private void showNewLoanDialog(DefaultTableModel tableModel) {
        JComboBox<String> cmbArtwork = new JComboBox<>();
        cmbArtwork.setForeground(ColorConstants.BLACK);
        cmbArtwork.setBackground(ColorConstants.WHITE);
        for (Artwork a : artworkService.getAllArtworks()) {
            if (a.getStatus() == ArtworkStatus.DADA_DE_BAJA) {
                continue;
            }
            if (a.getStatus() == ArtworkStatus.LOANED) {
                continue;
            }
            cmbArtwork.addItem(a.getId().substring(0, 8) + " - " + a.getAuthor());
        }
        
        JComboBox<String> cmbMuseum = new JComboBox<>();
        cmbMuseum.setForeground(ColorConstants.BLACK);
        cmbMuseum.setBackground(ColorConstants.WHITE);
        for (Museum m : museumService.getAllMuseums()) {
            cmbMuseum.addItem(m.getName());
        }
        
        JTextField txtFee = new JTextField();
        txtFee.setForeground(ColorConstants.BLACK);
        txtFee.setBackground(ColorConstants.WHITE);
        
        Object[] message = {
            "Obra:", cmbArtwork,
            "Museo:", cmbMuseum,
            "Tarifa:", txtFee
        };
        
        int option = JOptionPane.showConfirmDialog(this, message, 
                "Nuevo Préstamo", JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            try {
                String selectedItem = (String) cmbArtwork.getSelectedItem();
                if (selectedItem == null) {
                    JOptionPane.showMessageDialog(this, "Debe seleccionar una obra");
                    return;
                }
                String artworkIdPrefix = selectedItem.split(" - ")[0];
                String artworkId = null;
                for (Artwork a : artworkService.getAllArtworks()) {
                    if (a.getId().startsWith(artworkIdPrefix)) {
                        artworkId = a.getId();
                        break;
                    }
                }
                Museum museum = museumService.getAllMuseums()
                        .get(cmbMuseum.getSelectedIndex());
                
                loanService.requestLoan(artworkId, museum.getId(), 
                        Double.parseDouble(txtFee.getText()),
                        LocalDate.now(), LocalDate.now().plusMonths(6));
                showLoanPanel();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
    
    private void showValuationPanel() {
        JPanel panel = createPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblTitle = new JLabel("Valoración Total del Museo");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(ColorConstants.BLACK);
        
        double total = valuationService.calculateTotalValuation();
        
        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(ColorConstants.WHITE);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorConstants.PRIMARY_BLUE, 2),
                BorderFactory.createEmptyBorder(40, 40, 40, 40)));
        
        JLabel lblTotal = new JLabel("Valor Total: $" + String.format("%,.2f", total));
        lblTotal.setFont(new Font("Arial", Font.BOLD, 32));
        lblTotal.setForeground(ColorConstants.BLACK);
        
        int totalArtworks = artworkService.getAllArtworks().size();
        JLabel lblCount = new JLabel("Total de Obras: " + totalArtworks);
        lblCount.setFont(new Font("Arial", Font.PLAIN, 18));
        lblCount.setForeground(ColorConstants.BLACK);
        
        infoPanel.setLayout(new GridLayout(2, 1, 20, 20));
        infoPanel.add(lblTotal);
        infoPanel.add(lblCount);
        
        JButton btnBack = createBlueButton("Volver");
        btnBack.addActionListener(e -> showMainMenu());
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(ColorConstants.LIGHT_BLUE);
        bottomPanel.add(btnBack);
        
        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(infoPanel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        mainPanel.add(panel, "VALUATION");
        cardLayout.show(mainPanel, "VALUATION");
    }
    
    private void showMuseumPanel() {
        JPanel panel = createPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblTitle = new JLabel("Gestión de Museos Colaboradores");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(ColorConstants.BLACK);
        
        String[] columns = {"ID", "Nombre", "Dirección"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(tableModel);
        table.setBackground(ColorConstants.WHITE);
        table.setForeground(ColorConstants.BLACK);
        table.getTableHeader().setBackground(ColorConstants.BLACK);
        table.getTableHeader().setForeground(ColorConstants.WHITE);
        
        for (Museum museum : museumService.getAllMuseums()) {
            tableModel.addRow(new Object[]{
                museum.getId().substring(0, 8),
                museum.getName(),
                museum.getAddress()
            });
        }
        
        JScrollPane scrollPane = new JScrollPane(table);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(ColorConstants.LIGHT_BLUE);
        
        JButton btnAdd = createBlueButton("Agregar Museo");
        btnAdd.addActionListener(e -> {
            JTextField txtName = new JTextField();
            txtName.setForeground(ColorConstants.BLACK);
            txtName.setBackground(ColorConstants.WHITE);
            JTextField txtAddress = new JTextField();
            txtAddress.setForeground(ColorConstants.BLACK);
            txtAddress.setBackground(ColorConstants.WHITE);
            
            Object[] message = {
                "Nombre:", txtName,
                "Dirección:", txtAddress
            };
            
            int option = JOptionPane.showConfirmDialog(this, message, 
                    "Agregar Museo", JOptionPane.OK_CANCEL_OPTION);
            
            if (option == JOptionPane.OK_OPTION) {
                museumService.addMuseum(txtName.getText(), txtAddress.getText());
                showMuseumPanel();
            }
        });
        
        JButton btnBack = createBlueButton("Volver");
        btnBack.addActionListener(e -> showMainMenu());
        
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnBack);
        
        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        mainPanel.add(panel, "MUSEUM");
        cardLayout.show(mainPanel, "MUSEUM");
    }
    
    private void showVisitorViewPanel() {
        JPanel panel = createPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblTitle = new JLabel("Obras por Salas");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(ColorConstants.BLACK);
        
        JPanel roomsPanel = new JPanel();
        roomsPanel.setLayout(new BoxLayout(roomsPanel, BoxLayout.Y_AXIS));
        roomsPanel.setBackground(ColorConstants.LIGHT_BLUE);
        
        for (Room room : roomRepository.findAll()) {
            JPanel roomPanel = new JPanel();
            roomPanel.setLayout(new BorderLayout(10, 10));
            roomPanel.setBackground(ColorConstants.WHITE);
            roomPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ColorConstants.PRIMARY_BLUE, 2),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)));
            
            JLabel lblRoomName = new JLabel(room.getName());
            lblRoomName.setFont(new Font("Arial", Font.BOLD, 16));
            lblRoomName.setForeground(ColorConstants.BLACK);
            
            JPanel artworksPanel = new JPanel();
            artworksPanel.setLayout(new BoxLayout(artworksPanel, BoxLayout.Y_AXIS));
            artworksPanel.setBackground(ColorConstants.WHITE);
            
            for (Artwork artwork : room.getArtworks()) {
                JLabel lblArtwork = new JLabel("• " + artwork.getArtworkType() + " - " + 
                        artwork.getAuthor() + " (" + artwork.getPeriod() + ") - $" + 
                        String.format("%,.0f", artwork.getEconomicValue()));
                lblArtwork.setFont(new Font("Arial", Font.PLAIN, 14));
                lblArtwork.setForeground(ColorConstants.BLACK);
                artworksPanel.add(lblArtwork);
            }
            
            roomPanel.add(lblRoomName, BorderLayout.NORTH);
            roomPanel.add(artworksPanel, BorderLayout.CENTER);
            roomsPanel.add(Box.createVerticalStrut(15));
            roomsPanel.add(roomPanel);
        }
        
        JScrollPane scrollPane = new JScrollPane(roomsPanel);
        
        JButton btnBack = createBlueButton("Volver");
        btnBack.addActionListener(e -> showMainMenu());
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(ColorConstants.LIGHT_BLUE);
        bottomPanel.add(btnBack);
        
        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        mainPanel.add(panel, "VISITOR");
        cardLayout.show(mainPanel, "VISITOR");
    }
    
    private void showBajasPanel() {
        JPanel panel = createPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblTitle = new JLabel("Obras Dadas de Baja");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(ColorConstants.BLACK);
        
        String[] columnNames = {"ID", "Autor", "Período", "Tipo", "Valor", "Estado"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(tableModel);
        table.setBackground(ColorConstants.WHITE);
        table.setForeground(ColorConstants.BLACK);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setBackground(ColorConstants.BLACK);
        table.getTableHeader().setForeground(ColorConstants.WHITE);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        List<Artwork> bajas = artworkService.getArtworksDadosDeBaja();
        for (Artwork artwork : bajas) {
            Object[] row = {
                artwork.getId().substring(0, 8),
                artwork.getAuthor(),
                artwork.getPeriod(),
                artwork.getArtworkType(),
                "$" + String.format("%,.0f", artwork.getEconomicValue()),
                artwork.getStatus()
            };
            tableModel.addRow(row);
        }
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(ColorConstants.BLACK, 2));
        
        JButton btnBack = createBlueButton("Volver");
        btnBack.addActionListener(e -> showMainMenu());
        
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(ColorConstants.LIGHT_BLUE);
        bottomPanel.add(btnBack);
        
        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        mainPanel.add(panel, "BAJAS");
        cardLayout.show(mainPanel, "BAJAS");
    }
    
    private void logout() {
        authenticationService.logout();
        currentUser = null;
        lblUserInfo.setText("No conectado");
        mainPanel.removeAll();
        showLoginPanel();
    }
    
    private JPanel createPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(ColorConstants.LIGHT_BLUE);
        return panel;
    }
    
    private JButton createBlueButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(ColorConstants.WHITE);
        button.setForeground(ColorConstants.BLACK);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorConstants.BLACK, 2),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)));
        button.setFocusPainted(false);
        return button;
    }
    
    private JButton createMenuButton(String text, java.awt.event.ActionListener listener) {
        JButton button = new JButton("<html><center>" + text + "</center></html>");
        button.setBackground(ColorConstants.WHITE);
        button.setForeground(ColorConstants.BLACK);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ColorConstants.BLACK, 2),
                BorderFactory.createEmptyBorder(15, 25, 15, 25)));
        button.setFocusPainted(false);
        button.addActionListener(listener);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new MainGUI().setVisible(true);
        });
    }
}
