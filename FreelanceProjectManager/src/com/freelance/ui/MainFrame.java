package com.freelance.ui;

import com.freelance.exception.DuplicateRecordException;
import com.freelance.exception.InvalidInputException;
import com.freelance.exception.RecordNotFoundException;
import com.freelance.model.*;
import com.freelance.service.FreelanceService;
import com.freelance.ui.ModernUI.*;
import com.freelance.util.InputValidator;
import java.awt.*;
import java.io.IOException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {
    private static final String VIEW_DASHBOARD = "DASHBOARD";
    private static final String VIEW_PROJECTS = "PROJECTS";
    private static final String VIEW_CLIENTS = "CLIENTS";
    private static final String VIEW_PROFILE = "PROFILE";

    private final FreelanceService service;
    private CardLayout cardLayout;
    private JPanel contentCards;
    private JLabel lblPageTitle;
    private JLabel lblPageSubtitle;

    private NavButton navDashboard;
    private NavButton navProjects;
    private NavButton navClients;
    private NavButton navProfile;
    private JLabel lblSidebarOwner;

    // KPI Labels
    private JLabel lblTotalProjects;
    private JLabel lblTotalClients;
    private JLabel lblEarned;
    private JLabel lblPending;

    // Revenue Breakdown Bars
    private JProgressBar barHourly;
    private JProgressBar barFixed;
    private JProgressBar barMilestone;
    private JLabel lblHourlyVal;
    private JLabel lblFixedVal;
    private JLabel lblMilestoneVal;
    private DefaultTableModel recentTableModel;

    // Projects Tab
    private JTable projectTable;
    private DefaultTableModel projectTableModel;
    private JTextField txtProjectSearch;

    // Clients Tab
    private JTable clientTable;
    private DefaultTableModel clientTableModel;
    private JTextField txtClientSearch;

    // Profile Tab
    private JTextField txtOwnerName;
    private JTextField txtOwnerEmail;
    private JTextField txtOwnerPhone;
    private JTextField txtOwnerSpecialty;

    public MainFrame() {
        this.service = new FreelanceService();
        setTitle("FreelanceHub - Project & Invoice Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1160, 720);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(960, 620));

        initComponents();
        refreshAll();
        switchView(VIEW_DASHBOARD, "Overview Dashboard", "Track projects, revenue, and pending invoices at a glance", navDashboard);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ModernUI.BG_CANVAS);
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel mainArea = new JPanel(new BorderLayout(0, 16));
        mainArea.setBackground(ModernUI.BG_CANVAS);
        mainArea.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Top Page Header
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);
        lblPageTitle = new JLabel("Overview Dashboard");
        lblPageTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblPageTitle.setForeground(ModernUI.TEXT_PRIMARY);
        lblPageSubtitle = new JLabel("Track projects, revenue, and pending invoices at a glance");
        lblPageSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblPageSubtitle.setForeground(ModernUI.TEXT_MUTED);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        titleBox.add(lblPageTitle);
        titleBox.add(lblPageSubtitle);
        topHeader.add(titleBox, BorderLayout.WEST);

        ModernButton btnQuickAdd = new ModernButton("+ New Project", ModernUI.PRIMARY, ModernUI.PRIMARY_HOVER, Color.WHITE);
        btnQuickAdd.addActionListener(e -> showProjectDialog(null));
        topHeader.add(btnQuickAdd, BorderLayout.EAST);

        mainArea.add(topHeader, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setOpaque(false);
        contentCards.add(buildDashboardView(), VIEW_DASHBOARD);
        contentCards.add(buildProjectsView(), VIEW_PROJECTS);
        contentCards.add(buildClientsView(), VIEW_CLIENTS);
        contentCards.add(buildProfileView(), VIEW_PROFILE);

        mainArea.add(contentCards, BorderLayout.CENTER);
        root.add(mainArea, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(ModernUI.BG_SIDEBAR);
        sidebar.setBorder(new EmptyBorder(22, 16, 20, 16));

        // Brand
        JPanel brandPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(new EmptyBorder(0, 6, 24, 6));
        JLabel brand = new JLabel("FreelanceHub");
        brand.setFont(new Font("SansSerif", Font.BOLD, 20));
        brand.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Project & Invoice Suite");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(new Color(148, 163, 184));
        brandPanel.add(brand);
        brandPanel.add(sub);
        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Nav Menu
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);

        navDashboard = new NavButton("  Dashboard");
        navProjects = new NavButton("  Projects & Invoices");
        navClients = new NavButton("  Clients");
        navProfile = new NavButton("  Freelancer Profile");

        navDashboard.addActionListener(e -> switchView(VIEW_DASHBOARD, "Overview Dashboard", "Track projects, revenue, and pending invoices at a glance", navDashboard));
        navProjects.addActionListener(e -> switchView(VIEW_PROJECTS, "Projects & Invoices", "Manage hourly, fixed-price, and milestone contracts", navProjects));
        navClients.addActionListener(e -> switchView(VIEW_CLIENTS, "Clients Directory", "Add, search, and update your client contacts", navClients));
        navProfile.addActionListener(e -> switchView(VIEW_PROFILE, "Freelancer Profile", "Update your profile details or reset sample records", navProfile));

        navList.add(navDashboard);
        navList.add(Box.createVerticalStrut(6));
        navList.add(navProjects);
        navList.add(Box.createVerticalStrut(6));
        navList.add(navClients);
        navList.add(Box.createVerticalStrut(6));
        navList.add(navProfile);
        sidebar.add(navList, BorderLayout.CENTER);

        // Footer user card
        RoundedPanel footer = new RoundedPanel(10, new Color(30, 41, 59), null);
        footer.setLayout(new GridLayout(2, 1, 0, 2));
        footer.setBorder(new EmptyBorder(10, 12, 10, 12));
        lblSidebarOwner = new JLabel("Alex Rivera");
        lblSidebarOwner.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblSidebarOwner.setForeground(Color.WHITE);
        JLabel autoSave = new JLabel("Auto-saved to local file");
        autoSave.setFont(new Font("SansSerif", Font.PLAIN, 11));
        autoSave.setForeground(new Color(148, 163, 184));
        footer.add(lblSidebarOwner);
        footer.add(autoSave);
        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private void switchView(String viewName, String title, String subtitle, NavButton activeBtn) {
        lblPageTitle.setText(title);
        lblPageSubtitle.setText(subtitle);
        navDashboard.setActive(activeBtn == navDashboard);
        navProjects.setActive(activeBtn == navProjects);
        navClients.setActive(activeBtn == navClients);
        navProfile.setActive(activeBtn == navProfile);
        cardLayout.show(contentCards, viewName);
    }

    // ---------- Dashboard View ----------
    private JPanel buildDashboardView() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);

        lblTotalProjects = new JLabel("0");
        lblTotalClients = new JLabel("0");
        lblEarned = new JLabel("$0.00");
        lblPending = new JLabel("$0.00");

        kpiGrid.add(createKpiCard("TOTAL PROJECTS", lblTotalProjects, ModernUI.PRIMARY));
        kpiGrid.add(createKpiCard("ACTIVE CLIENTS", lblTotalClients, new Color(124, 58, 237)));
        kpiGrid.add(createKpiCard("PAID REVENUE", lblEarned, ModernUI.SUCCESS));
        kpiGrid.add(createKpiCard("PENDING INVOICES", lblPending, ModernUI.WARNING));
        panel.add(kpiGrid, BorderLayout.NORTH);

        // Middle: Revenue by Type + Recent Projects
        JPanel midGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        midGrid.setOpaque(false);

        // Left card: Revenue Breakdown
        RoundedPanel breakdownCard = new RoundedPanel(12, Color.WHITE, ModernUI.BORDER_LIGHT);
        breakdownCard.setLayout(new BorderLayout(0, 14));
        breakdownCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        JLabel bdTitle = new JLabel("Billing Breakdown by Contract Type");
        bdTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        bdTitle.setForeground(ModernUI.TEXT_PRIMARY);
        breakdownCard.add(bdTitle, BorderLayout.NORTH);

        JPanel barsPanel = new JPanel(new GridLayout(3, 1, 0, 14));
        barsPanel.setOpaque(false);
        barHourly = new JProgressBar(0, 100);
        barFixed = new JProgressBar(0, 100);
        barMilestone = new JProgressBar(0, 100);
        lblHourlyVal = new JLabel("$0.00");
        lblFixedVal = new JLabel("$0.00");
        lblMilestoneVal = new JLabel("$0.00");

        barsPanel.add(createBreakdownRow("Hourly Contracts", lblHourlyVal, barHourly, ModernUI.PRIMARY));
        barsPanel.add(createBreakdownRow("Fixed-Price Contracts", lblFixedVal, barFixed, new Color(124, 58, 237)));
        barsPanel.add(createBreakdownRow("Milestone Contracts", lblMilestoneVal, barMilestone, ModernUI.SUCCESS));
        breakdownCard.add(barsPanel, BorderLayout.CENTER);

        // Right card: Recent Projects Snapshot
        RoundedPanel recentCard = new RoundedPanel(12, Color.WHITE, ModernUI.BORDER_LIGHT);
        recentCard.setLayout(new BorderLayout(0, 12));
        recentCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        JLabel recTitle = new JLabel("Recent Projects Snapshot");
        recTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        recTitle.setForeground(ModernUI.TEXT_PRIMARY);
        recentCard.add(recTitle, BorderLayout.NORTH);

        recentTableModel = new DefaultTableModel(new String[]{"Title", "Amount", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable recentTable = new JTable(recentTableModel);
        ModernUI.styleTable(recentTable);
        recentTable.getColumnModel().getColumn(2).setCellRenderer(new StatusBadgeRenderer());
        JScrollPane recScroll = new JScrollPane(recentTable);
        recScroll.setBorder(BorderFactory.createEmptyBorder());
        recentCard.add(recScroll, BorderLayout.CENTER);

        midGrid.add(breakdownCard);
        midGrid.add(recentCard);
        panel.add(midGrid, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createKpiCard(String caption, JLabel valueLabel, Color accent) {
        RoundedPanel card = new RoundedPanel(12, Color.WHITE, ModernUI.BORDER_LIGHT);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel cap = new JLabel(caption);
        cap.setFont(new Font("SansSerif", Font.BOLD, 11));
        cap.setForeground(ModernUI.TEXT_MUTED);
        top.add(cap, BorderLayout.WEST);

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillOval(0, 2, 10, 10);
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(12, 14));
        dot.setOpaque(false);
        top.add(dot, BorderLayout.EAST);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(ModernUI.TEXT_PRIMARY);

        card.add(top, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createBreakdownRow(String label, JLabel valueLbl, JProgressBar bar, Color color) {
        JPanel row = new JPanel(new BorderLayout(0, 6));
        row.setOpaque(false);
        JPanel labels = new JPanel(new BorderLayout());
        labels.setOpaque(false);
        JLabel left = new JLabel(label);
        left.setFont(new Font("SansSerif", Font.PLAIN, 13));
        left.setForeground(ModernUI.TEXT_PRIMARY);
        valueLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        valueLbl.setForeground(ModernUI.TEXT_PRIMARY);
        labels.add(left, BorderLayout.WEST);
        labels.add(valueLbl, BorderLayout.EAST);

        bar.setForeground(color);
        bar.setBackground(new Color(241, 245, 249));
        bar.setPreferredSize(new Dimension(0, 10));
        bar.setBorderPainted(false);

        row.add(labels, BorderLayout.NORTH);
        row.add(bar, BorderLayout.CENTER);
        return row;
    }

    // ---------- Projects View ----------
    private JPanel buildProjectsView() {
        RoundedPanel card = new RoundedPanel(12, Color.WHITE, ModernUI.BORDER_LIGHT);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);
        JPanel searchLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchLeft.setOpaque(false);
        txtProjectSearch = new JTextField(24);
        txtProjectSearch.setPreferredSize(new Dimension(240, 34));
        ModernButton btnSearch = new ModernButton("Search", ModernUI.PRIMARY, ModernUI.PRIMARY_HOVER, Color.WHITE);
        ModernButton btnReset = new ModernButton("Show All", ModernUI.SECONDARY, ModernUI.SECONDARY_HOVER, ModernUI.TEXT_PRIMARY);
        searchLeft.add(txtProjectSearch);
        searchLeft.add(btnSearch);
        searchLeft.add(btnReset);
        topBar.add(searchLeft, BorderLayout.WEST);
        card.add(topBar, BorderLayout.NORTH);

        btnSearch.addActionListener(e -> loadProjectsTable(service.searchRecords(txtProjectSearch.getText())));
        btnReset.addActionListener(e -> {
            txtProjectSearch.setText("");
            loadProjectsTable(service.getAllRecords());
        });

        String[] cols = {"ID", "Project Title", "Client ID", "Type", "Billing Details", "Amount", "Status"};
        projectTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        projectTable = new JTable(projectTableModel);
        ModernUI.styleTable(projectTable);
        projectTable.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());
        JScrollPane scroll = new JScrollPane(projectTable);
        scroll.setBorder(BorderFactory.createLineBorder(ModernUI.BORDER_LIGHT));
        card.add(scroll, BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnBar.setOpaque(false);
        ModernButton btnAdd = new ModernButton("Add Project", ModernUI.PRIMARY, ModernUI.PRIMARY_HOVER, Color.WHITE);
        ModernButton btnEdit = new ModernButton("Edit", ModernUI.SECONDARY, ModernUI.SECONDARY_HOVER, ModernUI.TEXT_PRIMARY);
        ModernButton btnStatus = new ModernButton("Cycle Status", ModernUI.WARNING, ModernUI.WARNING_HOVER, Color.WHITE);
        ModernButton btnInvoice = new ModernButton("View / Export Invoice", ModernUI.SUCCESS, ModernUI.SUCCESS_HOVER, Color.WHITE);
        ModernButton btnDelete = new ModernButton("Delete", ModernUI.DANGER, ModernUI.DANGER_HOVER, Color.WHITE);

        btnBar.add(btnAdd);
        btnBar.add(btnEdit);
        btnBar.add(btnStatus);
        btnBar.add(btnInvoice);
        btnBar.add(btnDelete);
        card.add(btnBar, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> showProjectDialog(null));
        btnEdit.addActionListener(e -> editSelectedProject());
        btnStatus.addActionListener(e -> cycleSelectedProjectStatus());
        btnInvoice.addActionListener(e -> viewAndExportInvoice());
        btnDelete.addActionListener(e -> deleteSelectedProject());

        return card;
    }

    // ---------- Clients View ----------
    private JPanel buildClientsView() {
        RoundedPanel card = new RoundedPanel(12, Color.WHITE, ModernUI.BORDER_LIGHT);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel searchLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchLeft.setOpaque(false);
        txtClientSearch = new JTextField(24);
        txtClientSearch.setPreferredSize(new Dimension(240, 34));
        ModernButton btnSearch = new ModernButton("Search", ModernUI.PRIMARY, ModernUI.PRIMARY_HOVER, Color.WHITE);
        ModernButton btnReset = new ModernButton("Show All", ModernUI.SECONDARY, ModernUI.SECONDARY_HOVER, ModernUI.TEXT_PRIMARY);
        searchLeft.add(txtClientSearch);
        searchLeft.add(btnSearch);
        searchLeft.add(btnReset);
        card.add(searchLeft, BorderLayout.NORTH);

        btnSearch.addActionListener(e -> loadClientsTable(service.searchClients(txtClientSearch.getText())));
        btnReset.addActionListener(e -> {
            txtClientSearch.setText("");
            loadClientsTable(service.getAllClients());
        });

        String[] cols = {"Client ID", "Name", "Company", "Email", "Phone", "Projects"};
        clientTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        clientTable = new JTable(clientTableModel);
        ModernUI.styleTable(clientTable);
        JScrollPane scroll = new JScrollPane(clientTable);
        scroll.setBorder(BorderFactory.createLineBorder(ModernUI.BORDER_LIGHT));
        card.add(scroll, BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnBar.setOpaque(false);
        ModernButton btnAdd = new ModernButton("Add Client", ModernUI.PRIMARY, ModernUI.PRIMARY_HOVER, Color.WHITE);
        ModernButton btnEdit = new ModernButton("Edit", ModernUI.SECONDARY, ModernUI.SECONDARY_HOVER, ModernUI.TEXT_PRIMARY);
        ModernButton btnDelete = new ModernButton("Delete", ModernUI.DANGER, ModernUI.DANGER_HOVER, Color.WHITE);

        btnBar.add(btnAdd);
        btnBar.add(btnEdit);
        btnBar.add(btnDelete);
        card.add(btnBar, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> showClientDialog(null));
        btnEdit.addActionListener(e -> editSelectedClient());
        btnDelete.addActionListener(e -> deleteSelectedClient());

        return card;
    }

    // ---------- Profile View ----------
    private JPanel buildProfileView() {
        RoundedPanel card = new RoundedPanel(12, Color.WHITE, ModernUI.BORDER_LIGHT);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtOwnerName = new JTextField(26);
        txtOwnerEmail = new JTextField(26);
        txtOwnerPhone = new JTextField(26);
        txtOwnerSpecialty = new JTextField(26);

        addFormRow(form, gbc, 0, "Freelancer Name:", txtOwnerName);
        addFormRow(form, gbc, 1, "Email:", txtOwnerEmail);
        addFormRow(form, gbc, 2, "Phone:", txtOwnerPhone);
        addFormRow(form, gbc, 3, "Specialty:", txtOwnerSpecialty);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actions.setOpaque(false);
        ModernButton btnSaveProfile = new ModernButton("Save Profile", ModernUI.PRIMARY, ModernUI.PRIMARY_HOVER, Color.WHITE);
        ModernButton btnResetSample = new ModernButton("Reset Sample Data", ModernUI.SECONDARY, ModernUI.SECONDARY_HOVER, ModernUI.TEXT_PRIMARY);
        actions.add(btnSaveProfile);
        actions.add(btnResetSample);

        gbc.gridx = 1;
        gbc.gridy = 4;
        form.add(actions, gbc);

        btnSaveProfile.addActionListener(e -> {
            try {
                Freelancer current = service.getOwner();
                String id = current != null ? current.getId() : "F01";
                Freelancer updated = new Freelancer(
                        id,
                        txtOwnerName.getText(),
                        txtOwnerEmail.getText(),
                        txtOwnerPhone.getText(),
                        txtOwnerSpecialty.getText()
                );
                service.updateOwner(updated);
                lblSidebarOwner.setText(updated.getName());
                JOptionPane.showMessageDialog(this, "Profile updated and saved!");
            } catch (InvalidInputException ex) {
                showError(ex.getMessage());
            }
        });

        btnResetSample.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Reset all clients and projects to default sample records?",
                    "Confirm Reset", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                service.resetSampleData();
                refreshAll();
                JOptionPane.showMessageDialog(this, "Sample data restored.");
            }
        });

        card.add(form, BorderLayout.NORTH);
        return card;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(ModernUI.TEXT_PRIMARY);
        panel.add(lbl, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    // ---------- Refresh Helpers ----------
    private void refreshAll() {
        List<Project> allProjects = service.getAllRecords();
        loadProjectsTable(allProjects);
        loadClientsTable(service.getAllClients());
        updateKpisAndBreakdown(allProjects);
        loadOwnerProfile();
    }

    private void loadProjectsTable(List<Project> list) {
        projectTableModel.setRowCount(0);
        for (Project p : list) {
            projectTableModel.addRow(new Object[]{
                    p.getProjectId(),
                    p.getTitle(),
                    p.getClientId(),
                    p.getProjectType(),
                    p.getBillingDetails(),
                    String.format("$%.2f", p.calculateInvoiceAmount()),
                    p.getStatus()
            });
        }
    }

    private void loadClientsTable(List<Client> list) {
        clientTableModel.setRowCount(0);
        for (Client c : list) {
            clientTableModel.addRow(new Object[]{
                    c.getId(),
                    c.getName(),
                    c.getCompanyName(),
                    c.getEmail(),
                    c.getPhone(),
                    service.countProjectsForClient(c.getId())
            });
        }
    }

    private void updateKpisAndBreakdown(List<Project> list) {
        lblTotalProjects.setText(String.valueOf(list.size()));
        lblTotalClients.setText(String.valueOf(service.getAllClients().size()));
        lblEarned.setText(String.format("$%.2f", service.getTotalEarned()));
        lblPending.setText(String.format("$%.2f", service.getTotalPending()));

        double h = 0, f = 0, m = 0;
        recentTableModel.setRowCount(0);
        for (Project p : list) {
            double amt = p.calculateInvoiceAmount();
            if (p instanceof HourlyProject) {
                h += amt;
            } else if (p instanceof FixedPriceProject) {
                f += amt;
            } else if (p instanceof MilestoneProject) {
                m += amt;
            }
            recentTableModel.addRow(new Object[]{p.getTitle(), String.format("$%.2f", amt), p.getStatus()});
        }

        double total = Math.max(1.0, h + f + m);
        barHourly.setValue((int) Math.round((h / total) * 100));
        barFixed.setValue((int) Math.round((f / total) * 100));
        barMilestone.setValue((int) Math.round((m / total) * 100));
        lblHourlyVal.setText(String.format("$%.2f", h));
        lblFixedVal.setText(String.format("$%.2f", f));
        lblMilestoneVal.setText(String.format("$%.2f", m));
    }

    private void loadOwnerProfile() {
        Freelancer owner = service.getOwner();
        if (owner != null) {
            txtOwnerName.setText(owner.getName());
            txtOwnerEmail.setText(owner.getEmail());
            txtOwnerPhone.setText(owner.getPhone());
            txtOwnerSpecialty.setText(owner.getSpecialty());
            lblSidebarOwner.setText(owner.getName());
        }
    }

    // ---------- Project Actions ----------
    private void showProjectDialog(Project existing) {
        List<Client> allClients = service.getAllClients();
        if (allClients.isEmpty()) {
            showError("Please add at least one Client before creating a project.");
            return;
        }

        boolean isEdit = existing != null;
        JTextField txtId = new JTextField(isEdit ? existing.getProjectId() : "P" + (200 + service.getAllRecords().size() + 1));
        txtId.setEditable(!isEdit);
        JTextField txtTitle = new JTextField(isEdit ? existing.getTitle() : "");

        JComboBox<Client> cmbClient = new JComboBox<>(allClients.toArray(new Client[0]));
        if (isEdit) {
            for (int i = 0; i < allClients.size(); i++) {
                if (allClients.get(i).getId().equalsIgnoreCase(existing.getClientId())) {
                    cmbClient.setSelectedIndex(i);
                    break;
                }
            }
        }

        String[] types = {"Hourly", "Fixed-Price", "Milestone"};
        JComboBox<String> cmbType = new JComboBox<>(types);
        if (isEdit) {
            cmbType.setSelectedItem(existing.getProjectType());
            cmbType.setEnabled(false);
        }

        String[] statuses = {Project.STATUS_IN_PROGRESS, Project.STATUS_COMPLETED, Project.STATUS_PAID};
        JComboBox<String> cmbStatus = new JComboBox<>(statuses);
        if (isEdit) {
            cmbStatus.setSelectedItem(existing.getStatus());
        }

        JLabel lblField1 = new JLabel("Hourly Rate ($):");
        JLabel lblField2 = new JLabel("Hours Worked:");
        JLabel lblField3 = new JLabel("Rate / Milestone ($):");
        JTextField txtField1 = new JTextField();
        JTextField txtField2 = new JTextField();
        JTextField txtField3 = new JTextField("0");

        Runnable updateLabels = () -> {
            String t = (String) cmbType.getSelectedItem();
            if ("Hourly".equals(t)) {
                lblField1.setText("Hourly Rate ($):");
                lblField2.setText("Hours Worked:");
                lblField3.setVisible(false);
                txtField3.setVisible(false);
            } else if ("Fixed-Price".equals(t)) {
                lblField1.setText("Fixed Fee ($):");
                lblField2.setText("Discount ($):");
                lblField3.setVisible(false);
                txtField3.setVisible(false);
            } else {
                lblField1.setText("Total Milestones:");
                lblField2.setText("Completed Milestones:");
                lblField3.setText("Rate per Milestone ($):");
                lblField3.setVisible(true);
                txtField3.setVisible(true);
            }
        };

        if (isEdit) {
            if (existing instanceof HourlyProject) {
                HourlyProject hp = (HourlyProject) existing;
                txtField1.setText(String.valueOf(hp.getHourlyRate()));
                txtField2.setText(String.valueOf(hp.getHoursWorked()));
            } else if (existing instanceof FixedPriceProject) {
                FixedPriceProject fp = (FixedPriceProject) existing;
                txtField1.setText(String.valueOf(fp.getFixedFee()));
                txtField2.setText(String.valueOf(fp.getDiscount()));
            } else if (existing instanceof MilestoneProject) {
                MilestoneProject mp = (MilestoneProject) existing;
                txtField1.setText(String.valueOf(mp.getTotalMilestones()));
                txtField2.setText(String.valueOf(mp.getCompletedMilestones()));
                txtField3.setText(String.valueOf(mp.getRatePerMilestone()));
            }
        }
        updateLabels.run();
        cmbType.addActionListener(e -> updateLabels.run());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Project ID:")); form.add(txtId);
        form.add(new JLabel("Title:")); form.add(txtTitle);
        form.add(new JLabel("Client:")); form.add(cmbClient);
        form.add(new JLabel("Project Type:")); form.add(cmbType);
        form.add(new JLabel("Status:")); form.add(cmbStatus);
        form.add(lblField1); form.add(txtField1);
        form.add(lblField2); form.add(txtField2);
        form.add(lblField3); form.add(txtField3);

        int res = JOptionPane.showConfirmDialog(this, form,
                isEdit ? "Edit Project" : "Add New Project",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                Client selectedClient = (Client) cmbClient.getSelectedItem();
                String id = txtId.getText();
                String title = txtTitle.getText();
                String status = (String) cmbStatus.getSelectedItem();
                String type = (String) cmbType.getSelectedItem();

                Project project;
                if ("Hourly".equals(type)) {
                    double rate = InputValidator.parsePositiveDouble(txtField1.getText(), "Hourly Rate");
                    double hours = InputValidator.parseNonNegativeDouble(txtField2.getText(), "Hours Worked");
                    project = new HourlyProject(id, title, selectedClient.getId(), status, rate, hours);
                } else if ("Fixed-Price".equals(type)) {
                    double fee = InputValidator.parsePositiveDouble(txtField1.getText(), "Fixed Fee");
                    double disc = InputValidator.parseNonNegativeDouble(txtField2.getText(), "Discount");
                    project = new FixedPriceProject(id, title, selectedClient.getId(), status, fee, disc);
                } else {
                    int totalM = InputValidator.parsePositiveInt(txtField1.getText(), "Total Milestones");
                    int compM = InputValidator.parseNonNegativeInt(txtField2.getText(), "Completed Milestones");
                    double mRate = InputValidator.parsePositiveDouble(txtField3.getText(), "Rate per Milestone");
                    project = new MilestoneProject(id, title, selectedClient.getId(), status, totalM, compM, mRate);
                }

                if (isEdit) {
                    service.updateRecord(project);
                } else {
                    service.addRecord(project);
                }
                refreshAll();
            } catch (InvalidInputException | DuplicateRecordException | RecordNotFoundException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void editSelectedProject() {
        int row = projectTable.getSelectedRow();
        if (row < 0) {
            showError("Select a project row to edit.");
            return;
        }
        String id = (String) projectTableModel.getValueAt(row, 0);
        try {
            showProjectDialog(service.findProjectById(id));
        } catch (RecordNotFoundException ex) {
            showError(ex.getMessage());
        }
    }

    private void cycleSelectedProjectStatus() {
        int row = projectTable.getSelectedRow();
        if (row < 0) {
            showError("Select a project row to update status.");
            return;
        }
        String id = (String) projectTableModel.getValueAt(row, 0);
        try {
            service.cycleProjectStatus(id);
            refreshAll();
        } catch (RecordNotFoundException ex) {
            showError(ex.getMessage());
        }
    }

    private void viewAndExportInvoice() {
        int row = projectTable.getSelectedRow();
        if (row < 0) {
            showError("Select a project row to view/export its invoice.");
            return;
        }
        String id = (String) projectTableModel.getValueAt(row, 0);
        try {
            Project p = service.findProjectById(id);
            JTextArea area = new JTextArea(p.generateInvoiceText());
            area.setFont(new Font("Monospaced", Font.PLAIN, 13));
            area.setEditable(false);

            Object[] options = {"Export to .txt", "Close"};
            int choice = JOptionPane.showOptionDialog(this, new JScrollPane(area),
                    "Invoice Preview - " + p.getProjectId(),
                    JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, options, options[0]);

            if (choice == JOptionPane.YES_OPTION) {
                String path = service.exportInvoiceToTextFile(p);
                JOptionPane.showMessageDialog(this, "Invoice exported to: " + path);
            }
        } catch (RecordNotFoundException | IOException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelectedProject() {
        int row = projectTable.getSelectedRow();
        if (row < 0) {
            showError("Select a project row to delete.");
            return;
        }
        String id = (String) projectTableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete project " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deleteRecord(id);
                refreshAll();
            } catch (RecordNotFoundException ex) {
                showError(ex.getMessage());
            }
        }
    }

    // ---------- Client Actions ----------
    private void showClientDialog(Client existing) {
        boolean isEdit = existing != null;
        JTextField txtId = new JTextField(isEdit ? existing.getId() : "C" + (100 + service.getAllClients().size() + 1));
        txtId.setEditable(!isEdit);
        JTextField txtName = new JTextField(isEdit ? existing.getName() : "");
        JTextField txtCompany = new JTextField(isEdit ? existing.getCompanyName() : "");
        JTextField txtEmail = new JTextField(isEdit ? existing.getEmail() : "");
        JTextField txtPhone = new JTextField(isEdit ? existing.getPhone() : "");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Client ID:")); form.add(txtId);
        form.add(new JLabel("Full Name:")); form.add(txtName);
        form.add(new JLabel("Company Name:")); form.add(txtCompany);
        form.add(new JLabel("Email:")); form.add(txtEmail);
        form.add(new JLabel("Phone:")); form.add(txtPhone);

        int res = JOptionPane.showConfirmDialog(this, form,
                isEdit ? "Edit Client" : "Add New Client",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            try {
                Client c = new Client(
                        txtId.getText(),
                        txtName.getText(),
                        txtCompany.getText(),
                        txtEmail.getText(),
                        txtPhone.getText()
                );
                if (isEdit) {
                    service.updateClient(c);
                } else {
                    service.addClient(c);
                }
                refreshAll();
            } catch (InvalidInputException | DuplicateRecordException | RecordNotFoundException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void editSelectedClient() {
        int row = clientTable.getSelectedRow();
        if (row < 0) {
            showError("Select a client row to edit.");
            return;
        }
        String id = (String) clientTableModel.getValueAt(row, 0);
        try {
            showClientDialog(service.findClientById(id));
        } catch (RecordNotFoundException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelectedClient() {
        int row = clientTable.getSelectedRow();
        if (row < 0) {
            showError("Select a client row to delete.");
            return;
        }
        String id = (String) clientTableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete client " + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deleteClient(id);
                refreshAll();
            } catch (RecordNotFoundException | InvalidInputException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation / Error", JOptionPane.ERROR_MESSAGE);
    }
}
